# Quick Info Panel mod for Minecraft

[![Modrinth](https://img.shields.io/badge/Modrinth-Quick%20Info%20Panel-1bd96a?logo=modrinth)](https://modrinth.com/mod/tB3khS0m)
[![CurseForge](https://img.shields.io/badge/CurseForge-Quick%20Info%20Panel-f16436?logo=curseforge)](https://www.curseforge.com/projects/1752669)
[![Release](https://img.shields.io/github/v/release/hawkelele/mc-quick-info-panel)](https://github.com/hawkelele/mc-quick-info-panel/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

A simple client-only mod for Minecraft that adds a little heads-up display with info about
**the direction you're facing**, **your current coordinates** and **the current time of the day**.
It also displays the current biome, weather, and the corresponding coordinates in the Nether while you're in the Overworld,
and vice versa while you're in the Nether. From Minecraft 1.21.6 it can also show your waypoints on the locator bar.

<img alt="The Quick Info Panel above the hotbar" src="assets/img.png" width="100%"/>

## Installation

Download the jar for your Minecraft version and loader from [Modrinth](https://modrinth.com/mod/tB3khS0m),
[CurseForge](https://www.curseforge.com/projects/1752669) or the
[Releases page](https://github.com/hawkelele/mc-quick-info-panel/releases), and drop it in your `mods` folder.

- **Loaders**: Fabric (needs [Fabric API](https://modrinth.com/mod/fabric-api), [ModMenu](https://modrinth.com/mod/modmenu)
  optional) and NeoForge
- **Minecraft**: 1.20.4 to 26.3 (no NeoForge build for 1.20.5)
- Client only, not needed on servers

## Usage

| Key | Action                                                                  |
|-----|-------------------------------------------------------------------------|
| `B` | Toggle the mod on or off                                                |
| `N` | Toggle the converted coordinates and biome/weather info                |
| `,` | Toggle the layout debug view                                            |
| –   | Add a waypoint where you stand (unbound)                                |

> All keybindings can be configured in the game's own Key Binds settings page under the Quick Info Panel section.

`/qip toggle <main|secondary|axis|debug>` and `/qip set position <preset>` change the same settings from the chat.
Everything else is in the mod's settings screen (ModMenu on Fabric, the Mods list on NeoForge).

## Waypoints

Waypoints need Minecraft 1.21.6 or newer. They're stored on your computer, one list per world or server, so they work anywhere.

- **Locator bar**: up to 16 colored banners. Overworld waypoints also show in the Nether, and vice versa.
- **Editing**: the Waypoints tab in the settings, also opened from the pause menu.
- **Importing**: use the Import button, or drop a `.json` file on the settings screen.

| Command                                          | Action                                                     |
|--------------------------------------------------|------------------------------------------------------------|
| `/qip waypoints`                                 | List your waypoints and the shared ones                    |
| `/qip waypoints add [name] [x y z \| x z]`       | Add a waypoint, where you stand by default                 |
| `/qip waypoints edit <waypoint> <field> [value]` | Change `name`, `coordinates`, `color`, or `show`/`hide` it |
| `/qip waypoints remove <waypoint>`               | Delete a waypoint                                          |

## Contributing

Bug reports, translations and code are welcome. Changes land on `main` only through reviewed pull requests:

1. For bugs, or anything bigger than a small fix, open an [issue](https://github.com/hawkelele/mc-quick-info-panel/issues)
   first.
2. Fork the repository, branch from `main`, and use [Conventional Commits](https://www.conventionalcommits.org/)
   (`feat: ...`, `fix: ...`).
3. Note player-facing changes under `## [Unreleased]` in [`CHANGELOG.md`](CHANGELOG.md).
4. Open a pull request against `main`, saying which Minecraft versions and loaders you tested.

Versions and releases are handled by the maintainer: pull requests that change `mod.version` or name a changelog
version will be asked to drop those changes before merging.

### Translating

Copy [`en_us.json`](src/main/resources/assets/quickinfopanel/lang/en_us.json) to a file named after your
[language code](https://minecraft.wiki/w/Language) (e.g. `de_de.json`), translate the values, and open a pull request.
Missing keys fall back to English, so partial translations are fine.

## Development

You need **JDK 25**; Gradle downloads the older JDKs some versions need. The build uses
[Stonecutter](https://stonecutter.kikugie.dev/) to build every Minecraft version and loader from one branch: each
combination is a node like `26.3-fabric`, listed in [`settings.gradle.kts`](settings.gradle.kts), with its dependencies
in [`stonecutter.properties.toml`](stonecutter.properties.toml). Version-specific code sits behind comments like
`//? if >=1.21 {` in the shared sources.

```bash
./gradlew build                                   # build every node
./gradlew :26.3-fabric:runClient                  # play a node
./gradlew :26.3-fabric:test                       # run the tests
./gradlew "Set active project to 1.21-fabric"     # work on another version in the IDE
./gradlew "Reset active project"                  # switch back before committing
```

## License

Quick Info Panel is released under the [MIT License](LICENSE).

## AI usage disclaimer

> [!WARNING]
> No generative AI was used to create Quick Info Panel's assets, and AI was not used to develop its core features. AI was used
> as an assistant only for:
>
> - setting up the GitHub workflows that build and release the mod
> - migrating the build to Stonecutter, to support several Minecraft versions
> - expanding this README with the installation, contributing and development sections
> - some minor features, refactoring and changes
> - some brainstorming and PoCs on future features
>
> Every change is thoroughly reviewed by a human.
