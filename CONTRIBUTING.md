# Contributing to Death Stats

Thanks for helping. Bug reports, fixes, translations, new statistics and other features are all welcome.

These rules apply to everyone who works on the mod, its core developers included. [Rules for core developers](#rules-for-core-developers) adds the few extra rules that only make sense for the people who run the project.

- **Core developers:** the maintainer, Daniil ([DafiO999](https://github.com/DafiO999)), and the AI coding agents working in the maintainer's sessions.
- **Contributors:** everyone else.

## Before you start

- **Bugs:** search the [issues](https://github.com/DafiO999/death-stats/issues) first, then open a bug report with the template.
- **Small changes** such as typo fixes, translations and clear bug fixes can go straight to a pull request.
- **New statistics, features and large changes:** open an issue first and wait for a core developer to agree on the approach. A large pull request that nobody discussed may be closed, however good the code is.
- **Security problems:** don't open a public issue. See [SECURITY.md](SECURITY.md).

Everyone taking part follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## Ground rules

### Players keep their lives

- The mod saves the current life of each player for every world and server in the `deathstats` folder. Lives saved by an earlier release must still load.
- The numbers come from Minecraft's own statistics, so they work on servers without the mod. Show only what the server already tells the player.
- A life the mod didn't see from the start is counted from the moment it first saw it. Never fill in the missing part with a guess.

### Every Minecraft version builds

- The mod ships 12 jars, one for each loader of each entry in `gradle/releases.json`:
  - Minecraft 26.1 to 26.4.1 on Fabric, Forge and NeoForge
  - Minecraft 1.21 to 1.21.11 on Fabric, Forge and NeoForge
  - Minecraft 1.20.1, 1.18.2 and 1.16.5, each on Fabric and Forge
- `core/` splits statistics into lives and lays out the panel. It doesn't use Minecraft classes, so its unit tests run without the game.
- `common/` holds the code and resources every version uses, `versions/<minecraft>/` the code that differs between Minecraft versions, and `loaders/<loader>/` each loader's entry point and metadata. Put a version difference in `versions/`, and keep it small.
- A jar for several Minecraft versions holds one build for each group of versions that share their drawing code, and picks the right one when the game starts. To support a new version, add it to `gradle/releases.json`, and add a folder in `versions/` only if the newest build doesn't work there.
- `core/` and `common/` also run on Java 8, which Minecraft 1.16.5 uses, so they can't use records or other newer Java features.
- Don't release a version without building it and dying in it in the game.

### Code

- Follow the style of the code around you: compact, clear names, small focused classes.
- Comments explain why, not what. Document any public method or constant whose meaning isn't obvious from its name.
- The mod requires only its mod loader and, on Fabric, Fabric API. Discuss any new dependency in an issue first.
- The mod runs only on the client. It never needs the server to have it.
- The panel is drawn every frame. Prepare its text and icons once, when the life ends.

### Text players see

- Write interface text in plain language for players. Show technical details only where the player asks for them.
- Every string goes in `en_us.json`, and every language file has exactly the same keys. If you can't translate a new string, use the English text in the other files and say so in the pull request.
- Changelog entries and release notes describe what changes for players, not how the code changed.

### Art and images

- The interface looks like vanilla Minecraft: its font, colors, item icons, sprites and buttons. The mod's own screens are made of the same parts.
- Images belong in the repository, in the folder for their use: README screenshots in `images/screenshots/` and CurseForge artwork, including the mod icon, in `images/curseforge/`.
- Every screenshot is taken in the game. Cropping and resizing are fine; generated, painted-over or composited images are not.
- Save screenshots as JPEG and keep each one to a few hundred KB.

### What goes in the repository

Commit only source and the files other developers need: code, resources, build files, CI, tests, scripts, images, `README.md`, `CHANGELOG.md` and `LICENSE`.

Keep these out: IDE settings, `run/` folders, logs, worlds, built jars, videos, personal notes and local documentation. Never commit passwords, tokens or other secrets.

### AI tools

The mod is developed with the help of AI tools, and you may use them too.

- You are the author of what you submit. Read, understand and test every line before you open a pull request, and be ready to explain any of it in review.
- AI-assisted changes meet the same standard as any other change: the same checks, the same review.
- Commit under your own name. Don't add AI tools as co-authors and don't add "Generated with" lines to commits or pull requests.
- Don't use AI-generated images. See [Art and images](#art-and-images).

## Branches

- `main` is always releasable: it builds, its checks pass and its jars work. Nobody pushes to `main` directly; every change arrives through a pull request.
- Start each change on its own branch from the latest `main`. Contributors branch in their fork, core developers in this repository.
- Name branches in short kebab-case that says what they change, for example `fix-hardcore-panel`, `add-fish-caught` or `translate-de-de`.
- To update a branch, rebase it onto `main` instead of merging `main` into it.
- Delete the branch once it is merged.

## Commits

- Write the subject in the imperative mood, start it with a capital letter, leave out the final period and keep it under about 72 characters. Say what changes, ideally for the player:
  - `Keep the panel clear of the title in small windows`
  - `Add Minecraft 26.4 support`
- Add a body when the reason isn't obvious. Explain why, wrapped at 72 characters.
- Make one logical change per commit. Every commit builds.
- Don't mix reformatting or unrelated cleanup into a change.
- Release commits are titled `Release X.Y.Z: <short summary>` and are made only by core developers.

## Pull requests

- **Title:** written like a commit subject. It becomes the commit message when the pull request is squashed.
- **Description:**
  - what changes for players, and why
  - how you tested it: Minecraft versions and loaders, and what the death screen showed
  - screenshots taken in the game for anything visible
  - the issue it closes, for example `Fixes #12`
- Keep each pull request to one topic. Open it as a draft if you want early feedback.
- Update `README.md` in the same pull request when your change adds or changes something it describes, such as a statistic, a supported version or compatibility with another mod. New screenshots follow the [Art and images](#art-and-images) rules.
- Don't change `mod_version` or add a release section to `CHANGELOG.md`; core developers do both when releasing. The player-facing summary in your description is what goes into the changelog.
- CI must pass: the unit tests and all 12 jars.
- Answer review comments by pushing new commits. Don't force-push while a review is in progress unless a reviewer asks you to rebase.
- Pull requests are squash-merged, which keeps the history of `main` linear.

## Testing

You need Java 25. Run this before you open a pull request:

```bash
./gradlew build
```

It runs the unit tests and builds all 12 jars into `build/release/`.

Then try the change in the game. This starts Minecraft with the release jar on a private display, on Fabric 26.4.1 or on the version and loader you name:

```bash
./tools/hidden-client
```

```bash
./tools/hidden-client --forge 1.20.1
```

For anything you can see, check at least one 1.21.x version, one 26.x version and one older version. Die, respawn and die again, and rejoin while dead: each death screen shows only the life that just ended.

## Versions

Versions follow `MAJOR.MINOR.PATCH`:

- **PATCH:** fixes and small improvements.
- **MINOR:** new statistics, features and Minecraft versions.
- **MAJOR:** a change that loses saved lives. Avoid it.

## Rules for core developers

Core developers follow every rule above, including pull requests and CI for their own changes. In addition:

- **The maintainer decides** which contributions are accepted. Merging pull requests, creating tags and releases, uploading to CurseForge and changing repository settings are the maintainer's actions: the maintainer does them, or an AI agent does them at the maintainer's request. The maintainer may merge their own pull requests without a second review once CI passes.
- **Review:** every contributor pull request is reviewed by a core developer before it is merged. Reviews are about the change, not the person, and explain what needs to change and why.
- **Releases:**
  1. Open a release pull request that sets `mod_version` in `gradle.properties`, adds the new version at the top of `CHANGELOG.md` and updates the README where needed. Title it `Release X.Y.Z: <short summary>`.
  2. After CI passes, squash-merge it.
  3. When the maintainer declares the version complete, tag the merge commit `vX.Y.Z`. CI builds the 12 jars, publishes them on GitHub Releases and uploads them to CurseForge, each with this version's changelog section. It checks the tag, the changelog and the CurseForge tags before publishing anything.
- **Local material:** release upload notes, the CurseForge description and other working notes stay in the ignored `docs/` folder and are never committed.

### AI agents

AI agents are core developers and follow all of the above. Because they act on the maintainer's behalf, they also:

- commit, push and open pull requests only when the maintainer asks
- merge pull requests, upload files or change repository settings only when the maintainer asks for that action
- publish a version on GitHub Releases and CurseForge once the maintainer says it is complete and released. If a version looks finished and the maintainer hasn't said so, they ask whether to publish it and never publish on their own
- never force-push to `main` or rewrite published history
- commit with the maintainer's own git identity, with no co-author trailers or other AI attribution
- launch Minecraft only on a private display with silent audio, as described in [AGENTS.md](AGENTS.md)

## License

By contributing, you agree that your contribution is released under the [MIT License](LICENSE), and you confirm that you have the right to submit it. Don't copy code or assets from Minecraft or from other mods unless their license allows it and the source is credited.
