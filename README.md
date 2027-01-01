<h1 align="center">Death Stats</h1>

<p align="center">
  See what you did since your last death, right on the death screen.
</p>

<p align="center">
  <a href="https://github.com/DafiO999/death-stats/actions/workflows/build.yml"><img alt="Build" src="https://github.com/DafiO999/death-stats/actions/workflows/build.yml/badge.svg"></a>
  <img alt="Minecraft 1.16.5, 1.18.2, 1.20.1, 1.21 to 1.21.11 and 26.1 to 26.4.1" src="https://img.shields.io/badge/Minecraft-1.16.5%20%7C%201.18.2%20%7C%201.20.1%20%7C%201.21--1.21.11%20%7C%2026.1--26.4.1-62B47A">
  <img alt="Fabric, Forge and NeoForge" src="https://img.shields.io/badge/loader-Fabric%20%7C%20Forge%20%7C%20NeoForge-E68C37">
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>

<p align="center">
  <img src="images/screenshots/death-screen.jpg" alt="The death screen, with the time survived in large text, and mob kills, distance, blocks mined, damage dealt and taken, and blocks placed below it" width="100%">
</p>

When you die, the death screen sums up the life that just ended, with vanilla icons and text.

## What it shows

The time you survived stands out in large text under your score. Up to six more statistics go below it, in this order. The ones that are zero are left out:

mob kills, distance, blocks mined, damage dealt, damage taken, player kills, blocks placed, items crafted, fish caught, animals bred, villager trades, items enchanted, chests opened and jumps.

A gold star marks each statistic that beats every earlier life in that world or server, and your longest life so far says so under its time.

<p align="center">
  <img src="images/screenshots/records.jpg" alt="The death screen after the longest life yet, with gold stars next to mob kills, distance and damage taken" width="100%">
</p>

To make room, the title moves up and the buttons sit side by side. If there is nothing to show, the death screen stays as Minecraft made it.

- **Every world and server is separate.** Your current life is remembered when you leave and continues when you come back.
- **It works on any server.** Only you need the mod: the numbers come from Minecraft's own statistics.
- **Added the mod to an old world?** If you have died there before, your current life is counted from the moment you added the mod. From the next life on, everything is counted.
- **Records start with the mod.** Only lives it has counted are compared, so your first one has nothing to beat.

## Make it yours

Press **Edit** in the corner of the death screen, or open the mod's settings from the list of mods. On Fabric, that list needs [Mod Menu](https://modrinth.com/mod/modmenu). You see the death screen as it will look:

<p align="center">
  <img src="images/screenshots/editor.jpg" alt="The death screen in the editor: every part has a frame, Damage Taken has been moved to the top left on its own, and the buttons Statistics, Options, Reset and Done are at the bottom" width="100%">
</p>

- **Drag** the title, cause of death, score, time survived, statistics or buttons anywhere. They snap to the middle, the edges and their usual place, and the arrow keys move the selected one by a pixel.
- **Drag with the right mouse button** to move one statistic on its own. Drop it onto the others to put it back, in any order.
- **Statistics** chooses what is shown and in which order. All of Minecraft's general statistics are there, such as Sneak Time and Times Slept in a Bed.
- **Options** sets how many rows of statistics there are, hides the parts you don't need, shows statistics that are zero, stops marking records, and switches the mod or the Edit button off.

What you moved stays on the screen in every window size and GUI scale. The settings are in `config/deathstats.json`.

## Other mods

- **Statistics from other mods** appear in the list by themselves, and are shown unless you switch them off. The mod only has to add them the way Minecraft does, so that they are also on its Statistics screen.
- **Buttons that other mods add** to the death screen stay beside or below Minecraft's own.

## Download

Get the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/death-stats) or [GitHub Releases](https://github.com/DafiO999/death-stats/releases). Pick the file for your Minecraft version and loader, and put it in your `mods` folder.

| Minecraft | Loader | File | Java |
|---|---|---|---|
| 26.1 to 26.4.1 | Fabric | `death-stats-fabric-26.1-26.4.1-<version>.jar` | 25 |
| 26.1 to 26.4.1 | Forge | `death-stats-forge-26.1-26.4.1-<version>.jar` | 25 |
| 26.1 to 26.4.1 | NeoForge | `death-stats-neoforge-26.1-26.4.1-<version>.jar` | 25 |
| 1.21 to 1.21.11 | Fabric | `death-stats-fabric-1.21-1.21.11-<version>.jar` | 21 |
| 1.21 to 1.21.11 | Forge | `death-stats-forge-1.21-1.21.11-<version>.jar` | 21 |
| 1.21 to 1.21.11 | NeoForge | `death-stats-neoforge-1.21-1.21.11-<version>.jar` | 21 |
| 1.20.1 | Fabric | `death-stats-fabric-1.20.1-<version>.jar` | 17 |
| 1.20.1 | Forge | `death-stats-forge-1.20.1-<version>.jar` | 17 |
| 1.18.2 | Fabric | `death-stats-fabric-1.18.2-<version>.jar` | 17 |
| 1.18.2 | Forge | `death-stats-forge-1.18.2-<version>.jar` | 17 |
| 1.16.5 | Fabric | `death-stats-fabric-1.16.5-<version>.jar` | 8 |
| 1.16.5 | Forge | `death-stats-forge-1.16.5-<version>.jar` | 8 |

On Fabric, also install [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) for your Minecraft version. Forge and NeoForge need nothing else.

## Building from source

You need Java 25. The Gradle wrapper is included.

```bash
./gradlew build
```

It runs the unit tests and puts all 12 jars in `build/release/`. To try the mod on Linux, start a client on its own hidden display (needs Xvfb):

```bash
./tools/hidden-client
```

That runs Minecraft 26.4.1 on Fabric with the release jar for it. Name any other supported version with `--fabric`, `--forge` or `--neoforge`, for example `--forge 1.20.1`. The first start of a version downloads the game and its loader. Versions before 26.1 also need the Java version from the table above.

### Project layout

- `core/` splits statistics into lives and lays out the panel, without any Minecraft classes. Its unit tests run without the game.
- `common/` holds the code and resources every version uses.
- `versions/` holds the code that differs between Minecraft versions, in a folder for each version it is compiled with.
- `loaders/` holds the entry points and metadata for Fabric, Forge and NeoForge.
- `gradle/releases.json` lists the release jars: which Minecraft versions and loaders each is for, and which folders of `versions/` go into it.

## Contributing

Bug reports, translations and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before you start, and report security problems as described in [SECURITY.md](SECURITY.md).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## AI disclosure

The mod is developed with the help of AI tools. Every screenshot on this page was taken in the game.

## License

[MIT](LICENSE). Made by BuildWithoutReason.
