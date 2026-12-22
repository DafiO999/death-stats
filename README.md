<h1 align="center">Death Stats</h1>

<p align="center">
  See what you did since your last death, right on the death screen.
</p>

<p align="center">
  <a href="https://github.com/DafiO999/death-stats/actions/workflows/build.yml"><img alt="Build" src="https://github.com/DafiO999/death-stats/actions/workflows/build.yml/badge.svg"></a>
  <img alt="Minecraft 1.21.1 and 26.4" src="https://img.shields.io/badge/Minecraft-1.21.1%20%7C%2026.4-62B47A">
  <img alt="Fabric and NeoForge" src="https://img.shields.io/badge/loader-Fabric%20%7C%20NeoForge-E68C37">
  <a href="LICENSE"><img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-blue"></a>
</p>

<p align="center">
  <img src="images/screenshots/death-screen.jpg" alt="The death screen, with the time survived in large text, and mob kills, distance, blocks mined, damage dealt and taken, and blocks placed below it" width="100%">
</p>

When you die, the death screen sums up the life that just ended, with vanilla icons and text.

## What it shows

The time you survived stands out in large text under your score. Up to six more statistics go below it, in this order. The ones that are zero are left out:

mob kills, distance, blocks mined, damage dealt, damage taken, player kills, blocks placed, items crafted, fish caught, animals bred, villager trades, items enchanted, chests opened and jumps.

To make room, the title moves up and the buttons sit side by side. If there is nothing to show, the death screen stays as Minecraft made it.

- **Every world and server is separate.** Your current life is remembered when you leave and continues when you come back.
- **It works on any server.** Only you need the mod: the numbers come from Minecraft's own statistics.
- **Added the mod to an old world?** Your first death there says *Partly Recorded*, because the mod didn't see how that life began. From the next life on, everything is counted.

## Download

Every push to `main` builds the jars: open the latest [build](https://github.com/DafiO999/death-stats/actions/workflows/build.yml) and download `jars`. Pick the file for your Minecraft version and loader, and put it in your `mods` folder.

| Minecraft | Loader | File | Java |
|---|---|---|---|
| 26.4 | Fabric | `death-stats-fabric-26.4-<version>.jar` | 25 |
| 26.4 | NeoForge | `death-stats-neoforge-26.4-<version>.jar` | 25 |
| 1.21.1 | Fabric | `death-stats-fabric-1.21.1-<version>.jar` | 21 |
| 1.21.1 | NeoForge | `death-stats-neoforge-1.21.1-<version>.jar` | 21 |

On Fabric, also install [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) for your Minecraft version. NeoForge needs nothing else.

## Building from source

You need Java 21 and 25. The Gradle wrapper is included.

```bash
./gradlew build
```

It runs the unit tests and puts all four jars in `build/release/`. To try the mod on Linux, start a client on its own hidden display (needs Xvfb):

```bash
./tools/hidden-client
```

That runs Fabric 26.4. Name another target with `--fabric 1.21.1`, `--neoforge 26.4` or `--neoforge 1.21.1`.

### Project layout

- `core/` splits statistics into lives and lays out the panel, without any Minecraft classes. Its unit tests run without the game.
- `common/` holds the code and resources every version uses.
- `versions/` holds the drawing code for each Minecraft version.
- `loaders/` holds the Fabric and NeoForge metadata.
- `fabric-*/` and `neoforge-*/` are the Gradle targets that put these together, one for each jar.

## Contributing

Bug reports, translations and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before you start, and report security problems as described in [SECURITY.md](SECURITY.md).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## AI disclosure

The mod is developed with the help of AI tools. Every screenshot on this page was taken in the game.

## License

[MIT](LICENSE). Made by BuildWithoutReason.
