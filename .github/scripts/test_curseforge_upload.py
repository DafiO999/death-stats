"""Tests for curseforge_upload.py: the full release matrix against a stand-in CurseForge. No token or network needed.

Run from the repository root: python3 -m unittest discover -s .github/scripts -p 'test_*.py'
"""
import io
import json
import os
import re
import shutil
import tempfile
import unittest
import zipfile
from email.parser import BytesParser
from email.policy import HTTP
from pathlib import Path
from unittest import mock

import curseforge_upload as cf

REPO = Path(__file__).resolve().parents[2]
VERSION = "1.3.0"
PROJECT = "1234567"
CHANGELOG = f"# {VERSION} — New statistics\n\n- New statistics.\n\n# 1.2.0 — Older version\n\n- Older notes.\n"

# One jar per entry of Minecraft versions and loader.
V1_21 = ["1.21"] + [f"1.21.{patch}" for patch in range(1, 12)]
V26 = ["26.1", "26.1.1", "26.1.2", "26.2", "26.3", "26.4", "26.4.1"]
RELEASES = [{"versions": ["1.16.5"], "loaders": ["fabric", "forge"]},
            {"versions": ["1.18.2"], "loaders": ["fabric", "forge"]},
            {"versions": ["1.20.1"], "loaders": ["fabric", "forge"]},
            {"versions": V1_21, "loaders": ["fabric", "forge", "neoforge"]},
            {"versions": V26, "loaders": ["fabric", "forge", "neoforge"]}]
MINECRAFT = {"1.16.5": ["1.16.5"], "1.18.2": ["1.18.2"], "1.20.1": ["1.20.1"], "1.21-1.21.11": V1_21, "26.1-26.4.1": V26}
CELLS = [("1.16.5", "fabric"), ("1.16.5", "forge"), ("1.18.2", "fabric"), ("1.18.2", "forge"),
         ("1.20.1", "fabric"), ("1.20.1", "forge"),
         ("1.21-1.21.11", "fabric"), ("1.21-1.21.11", "forge"), ("1.21-1.21.11", "neoforge"),
         ("26.1-26.4.1", "fabric"), ("26.1-26.4.1", "forge"), ("26.1-26.4.1", "neoforge")]
LOADER_NAMES = {"fabric": "Fabric", "forge": "Forge", "neoforge": "NeoForge"}


def jar_file_name(minecraft, loader, version=VERSION):
    return f"death-stats-{loader}-{minecraft}-{version}.jar"


def descriptors(minecraft, loader, version=VERSION, declared_minecraft=None):
    """The mod descriptor a real jar of this cell carries, as {path: text}."""
    first, _, last = minecraft.partition("-")
    if loader == "fabric":
        declared = declared_minecraft or (f">={first} <={last}" if last else first)
        api = "fabric" if minecraft == "1.16.5" else "fabric-api"
        return {"fabric.mod.json": json.dumps({
            "schemaVersion": 1, "id": "deathstats", "version": version,
            "depends": {"fabricloader": ">=0.20.1", "minecraft": declared, "java": ">=21", api: "*"}})}
    declared = declared_minecraft or (f"[{first},{last}]" if last else f"[{first}]")
    path, required = {"forge": ("META-INF/mods.toml", "mandatory=true"),
                      "neoforge": ("META-INF/neoforge.mods.toml", 'type="required"')}[loader]
    return {path: f'''modLoader="javafml"
loaderVersion="[4,)"
license="MIT"

[[mods]]
modId="deathstats"
version="{version}"

[[dependencies.deathstats]]
modId="minecraft"
{required}
versionRange="{declared}"
'''}


def write_jar(path, files):
    with zipfile.ZipFile(path, "w") as archive:
        archive.writestr("dev/buildwithoutreason/deathstats/DeathStats.class", path.name)
        for name, text in files.items():
            archive.writestr(name, text)


class FakeCurseForge:
    """Answers like CurseForge's upload API and records every upload."""

    TYPES = [{"id": 6, "slug": "minecraft-1-21"}, {"id": 10, "slug": "minecraft-26-4"}, {"id": 50, "slug": "bukkit"},
             {"id": 68441, "slug": "modloader"}, {"id": 75208, "slug": "environment"}]

    def __init__(self, token, missing=(), fail_on_upload=None):
        self.token = token
        self.uploads = []
        self.fail_on_upload = fail_on_upload
        versions = [(minecraft, 10 if minecraft.startswith("26") else 6)
                    for release in RELEASES for minecraft in release["versions"]]
        versions += [("1.21.1", 50)]  # the same name under another game version type
        versions += [(name, 68441) for name in ("Forge", "Fabric", "NeoForge", "Quilt")]
        versions += [(name, 75208) for name in ("Client", "Server")]
        self.versions = [{"id": 1000 + index, "gameVersionTypeID": type_id, "name": name}
                         for index, (name, type_id) in enumerate(versions) if name not in missing]
        self.names = {v["id"]: v["name"] for v in self.versions}

    def call(self, path, data=None, content_type=None):
        if path == "/game/versions":
            return self.versions
        if path == "/game/version-types":
            return self.TYPES
        assert path == f"/projects/{PROJECT}/upload-file", path
        if self.fail_on_upload is not None and len(self.uploads) == self.fail_on_upload:
            raise cf.ReleaseError(f"CurseForge answered 500 for {path}: down")
        message = BytesParser(policy=HTTP).parsebytes(
            f"Content-Type: {content_type}\r\n\r\n".encode() + data)
        parts = {part.get_param("name", header="content-disposition"): part for part in message.iter_parts()}
        file_part = parts["file"]
        self.uploads.append({"metadata": json.loads(parts["metadata"].get_content()),
                             "filename": file_part.get_filename(),
                             "bytes": file_part.get_payload(decode=True)})
        return {"id": 9000 + len(self.uploads)}


class ReleaseTest(unittest.TestCase):
    def setUp(self):
        self.root = Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.root)
        (self.root / "gradle.properties").write_text(f"mod_version={VERSION}\n")
        self.write_releases(RELEASES)
        (self.root / "CHANGELOG.md").write_text(CHANGELOG)
        self.jars = self.root / "build" / "release"
        self.jars.mkdir(parents=True)
        for minecraft, loader in CELLS:
            write_jar(self.jars / jar_file_name(minecraft, loader), descriptors(minecraft, loader))
        self.fake = None
        os.environ["CURSEFORGE_TOKEN"] = "test-token"
        self.addCleanup(os.environ.pop, "CURSEFORGE_TOKEN", None)

    def write_releases(self, releases):
        path = self.root / "gradle" / "releases.json"
        path.parent.mkdir(exist_ok=True)
        path.write_text(json.dumps(releases))

    def run_script(self, *args, **fake_options):
        lines = []

        def connect(token):
            self.fake = FakeCurseForge(token, **fake_options)
            return self.fake

        cf.run(list(args), root=self.root, connect=connect, out=lines.append)
        return "\n".join(lines)

    def assert_fails(self, message, *args, **fake_options):
        with self.assertRaises(cf.ReleaseError) as caught:
            self.run_script(*args, **fake_options)
        self.assertIn(message, str(caught.exception))
        if self.fake:
            self.assertEqual(self.fake.uploads, [], "nothing may be uploaded after a failed check")
        return str(caught.exception)


class MatrixTest(ReleaseTest):
    def test_one_target_per_cell_in_release_order(self):
        self.assertEqual([(t.minecraft, t.loader) for t in cf.release_targets(self.root)], CELLS)

    def test_verify_accepts_the_full_matrix(self):
        output = self.run_script("--verify")
        self.assertIn("12 jars, one per release target.", output)
        self.assertIsNone(self.fake, "--verify must not contact CurseForge")

    def test_dry_run_shows_every_jar_with_its_name_and_tags(self):
        output = self.run_script("--tag", f"v{VERSION}", "--dry-run")
        for minecraft, loader in CELLS:
            name = f"Death Stats {VERSION} for {LOADER_NAMES[loader]} {minecraft}"
            line = next(line for line in output.splitlines() if line.startswith(jar_file_name(minecraft, loader)))
            self.assertIn(f'"{name}"', line)
            self.assertIn(f"{', '.join(MINECRAFT[minecraft])}, {LOADER_NAMES[loader]}, Client", line)
            self.assertNotIn("Server", line)
            self.assertEqual("requires fabric-api" in line, loader == "fabric")
        self.assertIn("- New statistics.", output)
        self.assertNotIn("Older notes", output)
        self.assertIsNone(self.fake, "--dry-run must not contact CurseForge")

    def test_check_resolves_every_tag_and_uploads_nothing(self):
        output = self.run_script("--tag", f"v{VERSION}", "--check", "--notes-out", str(self.root / "notes.md"))
        self.assertIn("All CurseForge tags found.", output)
        self.assertEqual(self.fake.uploads, [])
        self.assertEqual((self.root / "notes.md").read_text(), "- New statistics.\n")

    def test_upload_publishes_each_jar_once_with_its_own_metadata(self):
        self.run_script("--tag", f"v{VERSION}", "--project", PROJECT)
        uploads = {upload["filename"]: upload for upload in self.fake.uploads}
        self.assertEqual(len(self.fake.uploads), 12)
        self.assertEqual(set(uploads), {jar_file_name(mc, loader) for mc, loader in CELLS})
        bukkit_1_21_1 = next(v["id"] for v in self.fake.versions if v["gameVersionTypeID"] == 50)
        for minecraft, loader in CELLS:
            with self.subTest(minecraft=minecraft, loader=loader):
                upload = uploads[jar_file_name(minecraft, loader)]
                metadata = upload["metadata"]
                self.assertEqual(upload["bytes"], (self.jars / upload["filename"]).read_bytes())
                self.assertEqual(metadata["displayName"],
                                 f"Death Stats {VERSION} for {LOADER_NAMES[loader]} {minecraft}")
                self.assertEqual(sorted(self.fake.names[i] for i in metadata["gameVersions"]),
                                 sorted([*MINECRAFT[minecraft], LOADER_NAMES[loader], "Client"]))
                self.assertNotIn(bukkit_1_21_1, metadata["gameVersions"])
                self.assertEqual(metadata["releaseType"], "release")
                self.assertEqual(metadata["changelog"], "- New statistics.\n")
                self.assertEqual(metadata["changelogType"], "markdown")
                if loader == "fabric":
                    self.assertEqual(metadata["relations"],
                                     {"projects": [{"slug": "fabric-api", "type": "requiredDependency"}]})
                else:
                    self.assertNotIn("relations", metadata)


class FailureTest(ReleaseTest):
    def test_missing_jar(self):
        (self.jars / jar_file_name("1.21-1.21.11", "neoforge")).unlink()
        self.assert_fails("Missing death-stats-neoforge-1.21-1.21.11-1.3.0.jar", "--tag", f"v{VERSION}",
                          "--project", PROJECT)

    def test_unexpected_jar(self):
        write_jar(self.jars / "death-stats-1.21.x-1.3.0.jar", descriptors("1.21-1.21.11", "fabric"))
        self.assert_fails("Unexpected death-stats-1.21.x-1.3.0.jar", "--verify")

    def test_jar_for_another_minecraft_version(self):
        write_jar(self.jars / jar_file_name("26.1-26.4.1", "fabric"), descriptors("26.1-26.4.1", "fabric", declared_minecraft=">=26.1"))
        self.assert_fails("declares Minecraft >=26.1, not >=26.1 <=26.4.1", "--verify")

    def test_neoforge_jar_for_another_minecraft_version(self):
        write_jar(self.jars / jar_file_name("26.1-26.4.1", "neoforge"),
                  descriptors("26.1-26.4.1", "neoforge", declared_minecraft="[26.1,26.5]"))
        self.assert_fails("declares Minecraft [26.1,26.5], not [26.1,26.4.1]", "--verify")

    def test_forge_jar_for_another_minecraft_version(self):
        write_jar(self.jars / jar_file_name("1.18.2", "forge"),
                  descriptors("1.18.2", "forge", declared_minecraft="[1.18.2,1.19)"))
        self.assert_fails("declares Minecraft [1.18.2,1.19), not [1.18.2]", "--verify")

    def test_versions_out_of_order(self):
        self.write_releases([{"versions": ["1.21.10", "1.21.9"], "loaders": ["fabric"]}])
        self.assert_fails("oldest first", "--verify")

    def test_jar_with_another_mod_version(self):
        write_jar(self.jars / jar_file_name("1.21-1.21.11", "fabric"), descriptors("1.21-1.21.11", "fabric", version="1.2.0"))
        self.assert_fails("mod version is 1.2.0, not 1.3.0", "--verify")

    def test_jar_built_for_another_loader(self):
        write_jar(self.jars / jar_file_name("1.21-1.21.11", "neoforge"), descriptors("1.21-1.21.11", "fabric"))
        self.assert_fails("expected only META-INF/neoforge.mods.toml for NeoForge, found fabric.mod.json", "--verify")

    def test_multi_loader_jar(self):
        files = descriptors("26.1-26.4.1", "fabric") | descriptors("26.1-26.4.1", "neoforge")
        write_jar(self.jars / jar_file_name("26.1-26.4.1", "fabric"), files)
        self.assert_fails("expected only fabric.mod.json for Fabric", "--verify")

    def test_damaged_jar(self):
        (self.jars / jar_file_name("1.21-1.21.11", "fabric")).write_bytes(b"not a zip")
        self.assert_fails("death-stats-fabric-1.21-1.21.11-1.3.0.jar: not a valid jar", "--verify")

    def test_target_with_an_unknown_loader(self):
        self.write_releases([*RELEASES, {"versions": ["26.5"], "loaders": ["quilt"]}])
        self.assert_fails("quilt is not a known loader", "--verify")

    def test_target_without_a_jar(self):
        self.write_releases([*RELEASES, {"versions": ["26.5"], "loaders": ["fabric"]}])
        self.assert_fails("Missing death-stats-fabric-26.5-1.3.0.jar", "--verify")

    def test_required_mod_without_curseforge_project(self):
        files = descriptors("1.21-1.21.11", "fabric")
        metadata = json.loads(files["fabric.mod.json"])
        metadata["depends"]["modmenu"] = "*"
        write_jar(self.jars / jar_file_name("1.21-1.21.11", "fabric"), {"fabric.mod.json": json.dumps(metadata)})
        self.assert_fails("requires modmenu, which has no CurseForge project", "--verify")

    def test_tag_that_is_not_mod_version(self):
        self.assert_fails("Tag v1.3.1 does not match mod_version 1.3.0", "--tag", "v1.3.1", "--project", PROJECT)

    def test_missing_changelog_section(self):
        (self.root / "CHANGELOG.md").write_text("# 1.2.0\n\n- Older notes.\n")
        self.assert_fails("CHANGELOG.md has no section '# 1.3.0'", "--tag", f"v{VERSION}", "--project", PROJECT)

    def test_unknown_curseforge_tags_stop_every_upload(self):
        message = self.assert_fails("CurseForge tags that can't be used", "--tag", f"v{VERSION}", "--project",
                                    PROJECT, missing=("26.4", "NeoForge"))
        self.assertIn("26.4 (minecraft): no such tag", message)
        self.assertIn("NeoForge (loader): no such tag", message)

    def test_missing_token(self):
        os.environ.pop("CURSEFORGE_TOKEN")
        self.assert_fails("CURSEFORGE_TOKEN is not set", "--tag", f"v{VERSION}", "--check")

    def test_missing_project(self):
        self.assert_fails("--project is required to upload", "--tag", f"v{VERSION}")

    def test_failed_upload_names_the_jars_left(self):
        with self.assertRaises(cf.ReleaseError) as caught:
            self.run_script("--tag", f"v{VERSION}", "--project", PROJECT, fail_on_upload=2)
        self.assertEqual(len(self.fake.uploads), 2)
        left = str(caught.exception).split("Not uploaded: ")[1].split(", ")
        self.assertEqual(len(left), 10)
        self.assertNotIn(self.fake.uploads[-1]["filename"], left)


class RepositoryTest(unittest.TestCase):
    def test_repository_has_the_release_matrix(self):
        self.assertEqual([(t.minecraft, t.loader) for t in cf.release_targets(REPO)], CELLS,
                         "update CELLS here when a version or loader is added or dropped")
        self.assertEqual({t.minecraft: list(t.versions) for t in cf.release_targets(REPO)}, MINECRAFT)

    def test_every_build_is_for_a_version_it_covers(self):
        for release in json.loads((REPO / "gradle" / "releases.json").read_text()):
            self.assertEqual(next(iter(release["builds"])), release["versions"][0])
            for since, compiled in release["builds"].items():
                self.assertIn(since, release["versions"])
                self.assertTrue((REPO / "versions" / compiled).is_dir(), compiled)

    def test_workflow_pins_actions_and_keeps_the_token_in_the_publish_job(self):
        workflow = (REPO / ".github" / "workflows" / "build.yml").read_text()
        for action in re.findall(r"uses:\s*(\S+)", workflow):
            self.assertRegex(action, r"@[0-9a-f]{40}$", f"{action} is not pinned to a commit")
        build, publish = workflow.split("\n  publish:\n")
        self.assertNotIn("secrets.", build)
        self.assertIn("contents: read", build)
        self.assertIn("environment: release", publish)
        self.assertIn("contents: write", publish)
        self.assertLess(publish.index("--check"), publish.index("gh release create"))
        self.assertLess(publish.index("gh release create"), publish.index("--project"))


if __name__ == "__main__":
    unittest.main()
