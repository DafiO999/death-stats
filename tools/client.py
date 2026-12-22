#!/usr/bin/env python3
"""Starts a real Minecraft client, as a launcher does, with the release jar in its mods folder.

Run it through tools/hidden-client. Minecraft and the loaders are downloaded once, from their official servers, into
~/.cache/death-stats. Every loader and Minecraft version has its own game folder in run/.
"""
import concurrent.futures
import hashlib
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import urllib.parse
import urllib.request
import xml.etree.ElementTree
import zipfile

PROJECT = pathlib.Path(__file__).resolve().parent.parent
HOME = pathlib.Path(os.environ.get('XDG_CACHE_HOME', pathlib.Path.home() / '.cache')) / 'death-stats'
LIBRARIES = HOME / 'libraries'
FORGE = 'https://maven.minecraftforge.net/'
NEOFORGE = 'https://maven.neoforged.net/releases/'
OPTIONS = {'tutorialStep': 'none', 'narrator': '0', 'onboardAccessibility': 'false', 'pauseOnLostFocus': 'false',
           'skipMultiplayerWarning': 'true', 'joinedFirstServer': 'true', 'maxFps': '30', 'renderDistance': '4'}


def fetch(url, path, sha1=None):
    if not path.exists() or sha1 and hashlib.sha1(path.read_bytes()).hexdigest() != sha1:
        path.parent.mkdir(parents=True, exist_ok=True)
        unfinished = path.with_name(f'{path.name}.{os.getpid()}.part')
        # Forge's server turns Python's own client name away.
        request = urllib.request.Request(url, headers={'User-Agent': 'launcher/1.0'})
        with urllib.request.urlopen(request, timeout=60) as source, open(unfinished, 'wb') as target:
            shutil.copyfileobj(source, target)
        if sha1 and hashlib.sha1(unfinished.read_bytes()).hexdigest() != sha1:
            unfinished.unlink()
            raise SystemExit(f'{url} does not match its checksum')
        unfinished.replace(path)
    return path


def fetch_all(downloads):
    with concurrent.futures.ThreadPoolExecutor(16) as pool:
        for _ in pool.map(lambda download: fetch(*download), downloads):
            pass


def maven_versions(repository, artifact, kept):
    """Every version of a Maven artifact, oldest first."""
    path = HOME / 'maven' / (artifact.replace('/', '.') + '.xml')
    if not (path.exists() and kept(path.read_text())):
        path.unlink(missing_ok=True)
        fetch(f'{repository}{artifact}/maven-metadata.xml', path)
    versions = [version.text for version in xml.etree.ElementTree.parse(path).iter('version')]
    return sorted(versions, key=lambda version: [int(number) for number in re.findall(r'\d+', version)])


def newest(repository, artifact, pattern):
    pattern = re.compile(pattern)
    found = [version for version in maven_versions(repository, artifact, lambda text: re.search(f'>{pattern.pattern}<', text))
             if pattern.fullmatch(version)]
    if not found:
        raise SystemExit(f'No {artifact} for this Minecraft version')
    return found[-1]


def maven_path(name):
    name, _, extension = name.partition('@')
    group, artifact, version, *classifier = name.split(':')
    return f"{group.replace('.', '/')}/{artifact}/{version}/{'-'.join([artifact, version, *classifier])}.{extension or 'jar'}"


def allowed(rules):
    result = not rules
    for rule in rules or []:
        if 'features' not in rule and rule.get('os', {}).get('name', 'linux') == 'linux' and 'arch' not in rule.get('os', {}):
            result = rule['action'] == 'allow'
    return result


def find_java(version):
    folders = [pathlib.Path('/usr/lib/jvm'), pathlib.Path.home() / '.gradle/jdks',
               pathlib.Path.home() / '.local/share/PrismLauncher/java']
    for release in sorted(release for folder in folders for release in folder.glob('*/release')):
        found = re.search(r'JAVA_VERSION="(?:1\.)?(\d+)', release.read_text())
        java = release.parent / 'bin/java'
        if found and int(found[1]) == version and java.exists():
            return java
    raise SystemExit(f'Minecraft needs Java {version}. Install it in /usr/lib/jvm or ~/.gradle/jdks.')


def install_minecraft(minecraft):
    path = HOME / f'versions/{minecraft}/{minecraft}.json'
    if not path.exists():
        manifest = HOME / 'version_manifest.json'
        manifest.unlink(missing_ok=True)
        fetch('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json', manifest)
        found = [version for version in json.loads(manifest.read_text())['versions'] if version['id'] == minecraft]
        if not found:
            raise SystemExit(f'There is no Minecraft {minecraft}')
        fetch(found[0]['url'], path, found[0]['sha1'])
    profile = json.loads(path.read_text())
    client = profile['downloads']['client']
    fetch(client['url'], path.with_suffix('.jar'), client['sha1'])
    index = profile['assetIndex']
    objects = json.loads(fetch(index['url'], HOME / f"assets/indexes/{index['id']}.json", index['sha1']).read_text())['objects']
    hashes = {asset['hash'] for asset in objects.values()}
    fetch_all((f'https://resources.download.minecraft.net/{name[:2]}/{name}', HOME / f'assets/objects/{name[:2]}/{name}')
              for name in hashes)
    return profile


def install_loader(loader, minecraft, java):
    """@return the profile that the loader adds to Minecraft's, and the version of the loader"""
    if loader == 'fabric':
        version = re.search(r'(?m)^fabric_loader_version=(.+)$', (PROJECT / 'gradle.properties').read_text())[1]
        url = f'https://meta.fabricmc.net/v2/versions/loader/{minecraft}/{version}/profile/json'
        return json.loads(fetch(url, HOME / f'versions/fabric-{version}-{minecraft}.json').read_text()), version
    if loader == 'forge':
        repository, artifact = FORGE, 'net/minecraftforge/forge'
        version = newest(repository, artifact, re.escape(minecraft) + r'-[\d.]+')
    else:
        repository, artifact = NEOFORGE, 'net/neoforged/neoforge'
        # NeoForge leaves out the 1 of 1.21, and writes a missing last number as 0.
        numbers = (minecraft.removeprefix('1.') + '.0.0').split('.')
        prefix = '.'.join(numbers[:2 if minecraft.startswith('1.') else 3])
        version = newest(repository, artifact, re.escape(prefix) + r'\.\d+(-beta)?')
    name = f'{artifact.split("/")[-1]}-{version}'
    installer = fetch(f'{repository}{artifact}/{version}/{name}-installer.jar', HOME / f'installers/{name}.jar')
    with zipfile.ZipFile(installer) as archive:
        profile = json.loads(archive.read('version.json'))
    done = HOME / f'installers/{name}.installed'
    if not done.exists():
        (HOME / 'launcher_profiles.json').write_text('{"profiles": {}}')
        with open(done.with_suffix('.log'), 'w') as log:
            subprocess.run([java, '-jar', installer, '--installClient', HOME], cwd=HOME / 'installers', check=True,
                           stdout=log, stderr=log)
        done.touch()
    return profile, version


def fabric_api(minecraft):
    """Fabric's own server has no complete jars for old versions, so this uses the download page players use."""
    query = urllib.parse.urlencode({'game_versions': f'["{minecraft}"]', 'loaders': '["fabric"]'})
    listing = fetch(f'https://api.modrinth.com/v2/project/fabric-api/version?{query}', HOME / f'mods/fabric-api-{minecraft}.json')
    file = json.loads(listing.read_text())[0]['files'][0]
    return fetch(file['url'], HOME / f"mods/{file['filename']}", file['hashes']['sha1'])


def libraries(profiles, natives):
    """Downloads the libraries and returns their paths. Where two profiles have the same one, the loader's wins."""
    paths, downloads = {}, {}
    for profile in profiles:
        own = {}
        for library in profile['libraries']:
            if not allowed(library.get('rules')):
                continue
            parts = library['name'].split('@')[0].split(':')
            files = library.get('downloads', {})
            path = files.get('artifact', {}).get('path') or maven_path(library['name'])
            url = files['artifact'].get('url') if 'artifact' in files else library.get('url', 'https://libraries.minecraft.net/') + path
            if 'artifact' in files or 'downloads' not in library:
                own.setdefault((parts[0], parts[1], *parts[3:]), {})[LIBRARIES / path] = None
                if url:
                    downloads[LIBRARIES / path] = url
            native = files.get('classifiers', {}).get(library.get('natives', {}).get('linux'))
            if native:
                archive = fetch(native['url'], LIBRARIES / native['path'], native['sha1'])
                with zipfile.ZipFile(archive) as content:
                    content.extractall(natives, [name for name in content.namelist() if name.endswith('.so')])
        for key, value in own.items():
            paths.setdefault(key, value)
    fetch_all((url, path) for path, url in downloads.items())
    return [path for group in paths.values() for path in group]


def release_jar(loader, minecraft):
    numbers = lambda version: [int(number) for number in version.split('.')]
    for jar in (PROJECT / 'build/release').glob(f'death-stats-{loader}-*.jar'):
        first, last = re.fullmatch(rf'death-stats-{loader}-([\d.]+)(?:-([\d.]+))?-[\d.]+\.jar', jar.name).groups()
        if numbers(first) <= numbers(minecraft) <= numbers(last or first):
            return jar
    raise SystemExit(f'No release jar is for Minecraft {minecraft} on {loader}')


def main():
    loader, minecraft, *world = sys.argv[1:]
    # Keep clients inside the project's private display.
    if not os.environ.get('DEATH_STATS_XVFB_PID') or os.environ.get('WAYLAND_DISPLAY'):
        raise SystemExit('Launch Minecraft with ./tools/hidden-client to use a private Xvfb display.')
    jar = release_jar(loader, minecraft)
    vanilla = install_minecraft(minecraft)
    java = find_java(vanilla.get('javaVersion', {}).get('majorVersion', 8))
    added, loader_version = install_loader(loader, minecraft, java)

    game = PROJECT / f'run/{loader}-{minecraft}'
    mods = game / 'mods'
    mods.mkdir(parents=True, exist_ok=True)
    for old in [*mods.glob('death-stats-*.jar'), *mods.glob('fabric-api-*.jar')]:
        old.unlink()
    shutil.copy(jar, mods)
    if loader == 'fabric':
        api = fabric_api(minecraft)
        shutil.copy(api, mods)
    if not (game / 'options.txt').exists():
        (game / 'options.txt').write_text(''.join(f'{key}:{value}\n' for key, value in OPTIONS.items()))

    # Kept apart for every client, because replacing these files crashes a client that is using them.
    natives = game / 'natives'
    natives.mkdir(exist_ok=True)
    classpath = libraries([added, vanilla], natives)
    # Newer Forge starts Minecraft from the jar its installer patched, and says so by leaving the vanilla one out.
    vanilla_jar = HOME / f'versions/{minecraft}/{minecraft}.jar'
    classpath.append(vanilla_jar)
    values = {
        'natives_directory': natives, 'launcher_name': 'death-stats', 'launcher_version': '1', 'library_directory': LIBRARIES,
        'classpath_separator': ':', 'classpath': ':'.join(map(str, classpath)), 'version_name': minecraft,
        # A fixed name keeps the same player, and so the same saved life, between runs.
        'auth_player_name': 'Dev', 'auth_uuid': '380df991f603344ca090369bad2a924a', 'auth_access_token': '0',
        'auth_session': '0', 'auth_xuid': '0', 'clientid': '0', 'user_type': 'legacy', 'user_properties': '{}',
        'game_directory': game, 'assets_root': HOME / 'assets', 'assets_index_name': vanilla['assetIndex']['id'],
        'version_type': 'release'}

    def arguments(kind):
        for profile in (vanilla, added):
            for argument in profile.get('arguments', {}).get(kind, []):
                if isinstance(argument, dict):
                    if not allowed(argument['rules']):
                        continue
                    argument = argument['value']
                yield from [argument] if isinstance(argument, str) else argument

    command = [java, '-Xmx1536M', *arguments('jvm'), added['mainClass'], *arguments('game'), '--width', '1280', '--height', '720']
    if world:
        command += ['--quickPlaySingleplayer', world[0]]
    command = [re.sub(r'\$\{(\w+)}', lambda name: str(values[name[1]]), str(argument)) for argument in command]
    print(f'Minecraft {minecraft}, {loader} {loader_version}, {jar.name}', flush=True)
    sys.exit(subprocess.run(command, cwd=game).returncode)


if __name__ == '__main__':
    main()
