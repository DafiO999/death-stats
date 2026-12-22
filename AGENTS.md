# Project rules

You are a core developer of this mod. Follow every rule in `CONTRIBUTING.md`, including its section for AI agents.

- Releases are four jars, one for each Gradle target: `fabric-1.21.1`, `neoforge-1.21.1`, `fabric-26.4` and `neoforge-26.4`. `gradle.properties` lists the loader and Fabric API versions.
- The mod is client-only and looks like vanilla: Minecraft's own icons, font and colors, and no custom menus.
- The author is BuildWithoutReason and the license is MIT, as in the maintainer's other mods. Ask before any new dependency or dependency upgrade.

# Project docs

Before any development work, read `docs/README.md` and the files it lists, if the folder exists. It is local and ignored by git. Put new documentation, release notes and other information about the mod or its development there. Commit only source and files other developers need. Images always go in the repository, in the matching folder under `images/`.

# Minecraft client

Launch Minecraft clients through `./tools/hidden-client`. Keep graphical tests, screenshots, and input on that client's private Xvfb display. Use its DISPLAY and XAUTHORITY for any X11 tools. Other projects may have clients running at the same time: only touch the ones whose working folder is in this repository.

Tested from the repository root with Minecraft 26.4, Fabric Loader 0.20.1, Death Stats 0.1.0, and Gradle dependencies cached locally:

```sh
JAVA_HOME=/usr/lib/jvm/java-25-openjdk ./tools/hidden-client --offline
```

`--fabric 1.21.1`, `--neoforge 26.4` and `--neoforge 1.21.1` before the other options run the other targets the same way; all were tested with Death Stats 0.1.0. Add `"-Pworld=<name>"` to open an existing world directly. Each target keeps its worlds in its own ignored `run/` folder.
