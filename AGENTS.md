# Project rules

You are a core developer of this mod. Follow every rule in `CONTRIBUTING.md`, including its section for AI agents.

- Releases are 12 jars, one for each loader of each entry in `gradle/releases.json`: `26.1-26.4.1` and `1.21-1.21.11` for Fabric, Forge and NeoForge, and `1.20.1`, `1.18.2` and `1.16.5` for Fabric and Forge. The build and the CurseForge upload both read that file. `gradle.properties` lists the loader versions the mod is compiled with.
- The mod is client-only and looks like vanilla: Minecraft's own icons, font, colors and buttons. Its settings screens are made of the same parts.
- The author is BuildWithoutReason and the license is MIT, as in the maintainer's other mods. Ask before any new dependency or dependency upgrade.

# Project docs

Before any development work, read `docs/README.md` and the files it lists, if the folder exists. It is local and ignored by git. Put new documentation, release notes and other information about the mod or its development there. Commit only source and files other developers need. Images always go in the repository, in the matching folder under `images/`.

# Minecraft client

Launch Minecraft clients through `./tools/hidden-client`. Keep graphical tests, screenshots, and input on that client's private Xvfb display. Use its DISPLAY and XAUTHORITY for any X11 tools. Other projects may have clients running at the same time: only touch the ones whose working folder is in this repository.

Tested from the repository root with Minecraft 26.4.1, Fabric Loader 0.20.1, Death Stats 0.1.0, and Gradle dependencies cached locally:

```sh
JAVA_HOME=/usr/lib/jvm/java-25-openjdk ./tools/hidden-client --offline
```

It builds the release jars, then starts the real game with the jar for that version, as a player would run it. It prints the private display it uses.

`--fabric`, `--forge` or `--neoforge` with a Minecraft version, before the other options, runs any other supported version, for example `--forge 1.20.1`. The first start of a version downloads the game and its loader into `~/.cache/death-stats`, even with `--offline`, which is only for Gradle. Add `--world <name>` after the version to open an existing world directly, from Minecraft 1.20 on. Each version and loader keeps its worlds in its own ignored folder, for example `run/forge-1.20.1/`.
