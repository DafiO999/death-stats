#!/usr/bin/env python3
"""Checks the release jars in build/release/ and uploads them to CurseForge.

gradle/releases.json, which the build reads too, says which jars there are: one for each entry and each of its loaders.
Each jar becomes its own CurseForge file with a display name, its Minecraft versions, its loader, Client, the mods it
requires, and this version's section of CHANGELOG.md as its changelog. Before anything is uploaded, every jar is opened to
confirm it declares the mod version, Minecraft versions and loader it is published for, and nothing else.

Usage:
  curseforge_upload.py --verify                        check that the folder holds exactly the right jars; no tag needed
  curseforge_upload.py --tag vX.Y.Z --dry-run          also show what would be uploaded; no token or network needed
  curseforge_upload.py --tag vX.Y.Z --check            also resolve every tag on CurseForge; uploads nothing
  curseforge_upload.py --tag vX.Y.Z --project <id>     upload
Options:
  --jars <folder>      the release jars (default build/release)
  --notes-out <file>   write this version's changelog section to <file> (used for the GitHub release text)
The API token is read from the CURSEFORGE_TOKEN environment variable.
"""
import argparse
import json
import os
import re
import sys
import tomllib
import urllib.error
import urllib.request
import uuid
import zipfile
from dataclasses import dataclass, field
from pathlib import Path

API = "https://minecraft.curseforge.com/api"
USER_AGENT = "death-stats-release"
ROOT = Path(__file__).resolve().parents[2]
# The mod runs only on the client.
ENVIRONMENT_TAGS = ["Client"]

MOD_ID = "deathstats"
MOD_NAME = "Death Stats"
FILE_PREFIX = "death-stats"


class ReleaseError(Exception):
    """A problem that must stop the release before anything (else) is published."""


@dataclass(frozen=True)
class Loader:
    name: str  # shown in display names, and the CurseForge tag
    descriptor: str


LOADERS = {
    "fabric": Loader("Fabric", "fabric.mod.json"),
    "forge": Loader("Forge", "META-INF/mods.toml"),
    "neoforge": Loader("NeoForge", "META-INF/neoforge.mods.toml"),
}
DESCRIPTORS = {"fabric.mod.json", "META-INF/mods.toml", "META-INF/neoforge.mods.toml"}

# Required dependencies that come with the platform and need no CurseForge relation.
PLATFORM_DEPENDENCIES = {"minecraft", "java", "forge", "neoforge", "fabricloader"}
# Other mods a jar may require, by mod id, with the CurseForge project to mark as a required dependency.
# Fabric API was called just "fabric" up to Minecraft 1.16.5.
DEPENDENCY_PROJECTS = {"fabric-api": "fabric-api", "fabric": "fabric-api"}


@dataclass(frozen=True)
class Target:
    loader: str
    versions: tuple  # every Minecraft version the jar is for, oldest first

    @property
    def minecraft(self):
        """For example 1.20.1, or 1.21-1.21.11 for a jar that covers several versions."""
        return self.versions[0] if len(self.versions) == 1 else f"{self.versions[0]}-{self.versions[-1]}"

    @property
    def declared_minecraft(self):
        """The Minecraft versions as the mod descriptor of this loader writes them."""
        first, last = self.versions[0], self.versions[-1]
        if self.loader == "fabric":
            return first if first == last else f">={first} <={last}"
        return f"[{first}]" if first == last else f"[{first},{last}]"


@dataclass
class Upload:
    target: Target
    jar: Path
    display_name: str
    tags: list  # (name, kind) pairs; kind is minecraft, loader or environment
    required_projects: list = field(default_factory=list)


def read_properties(path):
    properties = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            key, value = line.split("=", 1)
            properties[key.strip()] = value.strip()
    return properties


def version_key(version):
    return [int(part) if part.isdigit() else part for part in re.split(r"[.\-]", version)]


def release_targets(root):
    """One target per entry and loader in gradle/releases.json, ordered by Minecraft version and loader."""
    targets = []
    for release in json.loads((root / "gradle" / "releases.json").read_text(encoding="utf-8")):
        versions = release["versions"]
        if not versions or versions != sorted(versions, key=version_key):
            raise ReleaseError(f"releases.json: {versions} must name Minecraft versions, oldest first.")
        for loader in release["loaders"]:
            if loader not in LOADERS:
                raise ReleaseError(f"releases.json: {loader} is not a known loader.")
            targets.append(Target(loader, tuple(versions)))
    if not targets:
        raise ReleaseError("releases.json has no releases.")
    return sorted(targets, key=lambda t: (version_key(t.versions[0]), t.loader))


def jar_name(version, target):
    return f"{FILE_PREFIX}-{target.loader}-{target.minecraft}-{version}.jar"


def display_name(version, target):
    return f"{MOD_NAME} {version} for {LOADERS[target.loader].name} {target.minecraft}"


def release_type(version):
    lower = version.lower()
    return "alpha" if "alpha" in lower else "beta" if "beta" in lower or "rc" in lower else "release"


def changelog_section(root, version):
    """The text under '# X.Y.Z' (optionally followed by ' — title') up to the next version heading."""
    heading = re.compile(rf"# {re.escape(version)}(\s+[—–-]\s+.*)?")
    section, inside = [], False
    for line in (root / "CHANGELOG.md").read_text(encoding="utf-8").splitlines():
        if line.startswith("# "):
            if inside:
                break
            inside = heading.fullmatch(line.strip()) is not None
            continue
        if inside:
            section.append(line)
    text = "\n".join(section).strip()
    if not text:
        raise ReleaseError(f"CHANGELOG.md has no section '# {version}'.")
    return text + "\n"


def inspect_jar(jar, target, version):
    """Confirms the jar is for this target only and returns the CurseForge projects it requires."""
    def require(condition, message):
        if not condition:
            raise ReleaseError(f"{jar.name}: {message}")

    try:
        archive = zipfile.ZipFile(jar)
    except zipfile.BadZipFile:
        raise ReleaseError(f"{jar.name}: not a valid jar")
    with archive:
        require(archive.testzip() is None, "damaged archive")
        present = DESCRIPTORS & set(archive.namelist())
        expected = LOADERS[target.loader].descriptor
        require(present == {expected}, f"expected only {expected} for {LOADERS[target.loader].name}, "
                                       f"found {', '.join(sorted(present)) or 'no mod descriptor'}")
        text = archive.read(expected).decode("utf-8")

    if expected == "fabric.mod.json":
        metadata = json.loads(text)
        require(metadata.get("id") == MOD_ID, f"mod id is {metadata.get('id')}, not {MOD_ID}")
        require(metadata.get("version") == version, f"mod version is {metadata.get('version')}, not {version}")
        depends = metadata.get("depends", {})
        require(depends.get("minecraft") == target.declared_minecraft,
                f"declares Minecraft {depends.get('minecraft')}, not {target.declared_minecraft}")
        required = set(depends)
    else:
        config = tomllib.loads(text)
        mods = [mod for mod in config.get("mods", []) if mod.get("modId") == MOD_ID]
        require(len(mods) == 1, f"{expected} does not describe the mod {MOD_ID} exactly once")
        require(mods[0].get("version") == version, f"mod version is {mods[0].get('version')}, not {version}")
        dependencies = {entry["modId"]: entry for entry in config.get("dependencies", {}).get(MOD_ID, [])}
        minecraft_range = dependencies.get("minecraft", {}).get("versionRange")
        require(minecraft_range == target.declared_minecraft,
                f"declares Minecraft {minecraft_range}, not {target.declared_minecraft}")
        required = {mod for mod, entry in dependencies.items()
                    if entry.get("type", "required") == "required" and entry.get("mandatory", True)}

    unknown = sorted(required - PLATFORM_DEPENDENCIES - set(DEPENDENCY_PROJECTS))
    require(not unknown, f"requires {', '.join(unknown)}, which has no CurseForge project in DEPENDENCY_PROJECTS")
    return sorted(DEPENDENCY_PROJECTS[mod] for mod in required if mod in DEPENDENCY_PROJECTS)


def plan_uploads(root, jars_dir, version):
    """One upload per release target. The jar folder must hold exactly these jars, each checked against its target."""
    uploads, problems = [], []
    for target in release_targets(root):
        jar = jars_dir / jar_name(version, target)
        if not jar.is_file():
            problems.append(f"Missing {jar.name}. Run ./gradlew build first.")
            continue
        try:
            projects = inspect_jar(jar, target, version)
        except ReleaseError as error:
            problems.append(str(error))
            continue
        tags = [(minecraft, "minecraft") for minecraft in target.versions]
        tags += [(LOADERS[target.loader].name, "loader")]
        tags += [(name, "environment") for name in ENVIRONMENT_TAGS]
        uploads.append(Upload(target, jar, display_name(version, target), tags, projects))
    expected = {jar_name(version, target) for target in release_targets(root)}
    for extra in sorted(path.name for path in jars_dir.glob("*.jar") if path.name not in expected):
        problems.append(f"Unexpected {extra}: no entry in releases.json makes it.")
    if problems:
        raise ReleaseError("\n".join(problems))
    return uploads


class CurseForge:
    def __init__(self, token):
        self.token = token

    def call(self, path, data=None, content_type=None):
        headers = {"X-Api-Token": self.token, "User-Agent": USER_AGENT}
        if content_type:
            headers["Content-Type"] = content_type
        req = urllib.request.Request(API + path, data=data, headers=headers, method="POST" if data else "GET")
        try:
            with urllib.request.urlopen(req, timeout=120) as response:
                return json.load(response)
        except urllib.error.HTTPError as error:
            raise ReleaseError(f"CurseForge answered {error.code} for {path}: "
                               f"{error.read().decode(errors='replace')[:500]}")
        except urllib.error.URLError as error:
            raise ReleaseError(f"Could not reach CurseForge for {path}: {error.reason}")


def tag_kind_matches(kind, type_slug):
    if kind == "minecraft":
        return type_slug.startswith("minecraft-")
    return type_slug == {"loader": "modloader", "environment": "environment"}[kind]


def resolve_tags(curseforge, uploads):
    """Maps every (name, kind) tag the uploads use to one CurseForge game version id, or fails listing every problem."""
    versions = curseforge.call("/game/versions")
    type_slugs = {entry["id"]: entry.get("slug", "") for entry in curseforge.call("/game/version-types")}
    ids, problems = {}, []
    for name, kind in sorted({tag for upload in uploads for tag in upload.tags}):
        candidates = [v for v in versions if v["name"] == name]
        if len(candidates) > 1:
            candidates = [v for v in candidates if tag_kind_matches(kind, type_slugs.get(v["gameVersionTypeID"], ""))]
        if len(candidates) == 1:
            ids[(name, kind)] = candidates[0]["id"]
        else:
            problems.append(f"{name} ({kind}): " + ("no such tag" if not candidates else "more than one tag"))
    if problems:
        raise ReleaseError("CurseForge tags that can't be used:\n  " + "\n  ".join(problems))
    return ids


def multipart(fields, file_field, file_path):
    boundary = uuid.uuid4().hex
    body = bytearray()
    for name, value in fields.items():
        body += f"--{boundary}\r\nContent-Disposition: form-data; name=\"{name}\"\r\n\r\n".encode()
        body += value.encode() + b"\r\n"
    body += (f"--{boundary}\r\nContent-Disposition: form-data; name=\"{file_field}\"; filename=\"{file_path.name}\"\r\n"
             "Content-Type: application/java-archive\r\n\r\n").encode()
    body += file_path.read_bytes() + b"\r\n" + f"--{boundary}--\r\n".encode()
    return bytes(body), f"multipart/form-data; boundary={boundary}"


def upload_metadata(upload, tag_ids, notes, version):
    metadata = {"changelog": notes, "changelogType": "markdown", "displayName": upload.display_name,
                "gameVersions": [tag_ids[tag] for tag in upload.tags], "releaseType": release_type(version)}
    if upload.required_projects:
        metadata["relations"] = {"projects": [{"slug": slug, "type": "requiredDependency"}
                                              for slug in upload.required_projects]}
    return metadata


def run(argv, root=ROOT, connect=CurseForge, out=print):
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--tag", help="the release tag, vX.Y.Z")
    parser.add_argument("--project", help="CurseForge project id")
    parser.add_argument("--jars", default=str(root / "build" / "release"), help="folder with the release jars")
    parser.add_argument("--notes-out", help="write this version's changelog section to this file")
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--verify", action="store_true")
    mode.add_argument("--dry-run", action="store_true")
    mode.add_argument("--check", action="store_true")
    args = parser.parse_args(argv)

    version = read_properties(root / "gradle.properties")["mod_version"]
    if not args.verify:
        if not args.tag:
            parser.error("--tag is required unless --verify is given")
        if args.tag != f"v{version}":
            raise ReleaseError(f"Tag {args.tag} does not match mod_version {version} in gradle.properties.")

    uploads = plan_uploads(root, Path(args.jars), version)
    for upload in uploads:
        requires = f", requires {', '.join(upload.required_projects)}" if upload.required_projects else ""
        out(f"{upload.jar.name}: \"{upload.display_name}\", {release_type(version)}, "
            f"{', '.join(name for name, _ in upload.tags)}{requires}")
    out(f"{len(uploads)} jars, one per release target.")
    if args.verify:
        return

    notes = changelog_section(root, version)
    if args.notes_out:
        Path(args.notes_out).write_text(notes, encoding="utf-8")
    if args.dry_run:
        out(f"\nChangelog:\n{notes}")
        return

    token = os.environ.get("CURSEFORGE_TOKEN", "")
    if not token:
        raise ReleaseError("CURSEFORGE_TOKEN is not set.")
    if not args.check and not args.project:
        raise ReleaseError("--project is required to upload. Set the CURSEFORGE_PROJECT_ID repository variable.")
    curseforge = connect(token)
    tag_ids = resolve_tags(curseforge, uploads)
    out("All CurseForge tags found.")
    if args.check:
        return

    for index, upload in enumerate(uploads):
        metadata = upload_metadata(upload, tag_ids, notes, version)
        body, content_type = multipart({"metadata": json.dumps(metadata)}, "file", upload.jar)
        try:
            result = curseforge.call(f"/projects/{args.project}/upload-file", body, content_type)
        except ReleaseError as error:
            left = ", ".join(u.jar.name for u in uploads[index:])
            raise ReleaseError(f"{error}\nNot uploaded: {left}")
        out(f"Uploaded {upload.jar.name} as file {result.get('id')}")


def main():
    try:
        run(sys.argv[1:])
    except ReleaseError as error:
        sys.exit(str(error))


if __name__ == "__main__":
    main()
