# Quick Info Panel

[![Modrinth](https://img.shields.io/badge/Modrinth-Quick%20Info%20Panel-1bd96a?logo=modrinth)](https://modrinth.com/mod/tB3khS0m)
[![CurseForge](https://img.shields.io/badge/CurseForge-Quick%20Info%20Panel-f16436?logo=curseforge)](https://www.curseforge.com/projects/1752669)
[![Release](https://img.shields.io/github/v/release/hawkelele/mc-quick-info-panel)](https://github.com/hawkelele/mc-quick-info-panel/releases)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

A small Minecraft mod that shows your coordinates, the direction you're facing and the time of day right above the
hotbar.

A second row shows the biome, the weather and your matching Nether coordinates, or the Overworld ones when you're in the
Nether. On Minecraft 1.21.6 and newer, you can also save waypoints and see them on the locator bar.

<img alt="The Quick Info Panel above the hotbar" src="assets/img.png" width="100%"/>

## Installation

Download the jar for your Minecraft version and loader, and put it in your `mods` folder. You can get it from
[Modrinth](https://modrinth.com/mod/tB3khS0m), [CurseForge](https://www.curseforge.com/projects/1752669) or
[GitHub](https://github.com/hawkelele/mc-quick-info-panel/releases).

- **Minecraft:** 1.20.4 to 26.4
- **Fabric:** needs [Fabric API](https://modrinth.com/mod/fabric-api). [Mod Menu](https://modrinth.com/mod/modmenu) is
  optional, and lets you open the settings.
- **NeoForge:** needs nothing else. There's no build for Minecraft 1.20.5.

Servers don't need the mod, unless you want to [share waypoints](#sharing) with everyone who joins.

## Controls

| Key     | What it does                   |
|---------|--------------------------------|
| `B`     | Show or hide the whole panel   |
| `N`     | Show or hide the second row    |
| Not set | Add a waypoint where you stand |

You can change these in Minecraft's Key Binds screen, under Quick Info Panel.

To move the panel or choose what it shows, open the mod's settings from Mod Menu on Fabric, or from the Mods list on
NeoForge. A few settings also have commands:

- `/qip toggle main` or `/qip toggle secondary` shows or hides a row
- `/qip toggle axis` shows which axis you're facing, like `N (Z-)`
- `/qip set position top-left` moves the panel

## Waypoints

Waypoints show up as colored banners on the locator bar, up to 16 at a time. They're saved locally on your machine,
and they are separate for each world and server.

To manage them, open the Waypoints tab in the settings or use the button in the pause menu. You can also import them by
dropping a `.json` file onto the settings screen.

Overworld waypoints also show in the Nether at their converted position, and the other way around. You can also turn on
a marker for your last death: a skull that stays on the locator bar until you get back to it.

If you don't want any of this, turn off **Enable waypoints** in the settings.

### Commands

| Command                                          | What it does                                                        |
|--------------------------------------------------|---------------------------------------------------------------------|
| `/qip waypoints`                                 | List your waypoints and the ones shared with you                    |
| `/qip waypoints add [name] [x y z \| x z]`       | Add a waypoint, where you're standing if you leave out the position |
| `/qip waypoints edit <waypoint> <field> [value]` | Change its `name`, `coordinates` or `color`, or `show` or `hide` it |
| `/qip waypoints remove <waypoint>`               | Delete a waypoint                                                   |

### Sharing

On a LAN world, players can share their waypoints with each other. To share yours, turn on **Share my waypoints on LAN**
in the waypoint settings.

Servers with the mod installed can share waypoints with every player who has it too, by listing them in
`config/quickinfopanel/server_waypoints.json`. I'll try and provide a simple documentation and/or converter tool in the
future to make sharing from a server a little bit simpler.

## Contributing

Bug reports, translations and code are all welcome. For bugs, or anything bigger than a small fix, please open an
[issue](https://github.com/hawkelele/mc-quick-info-panel/issues) first so we can talk about it.

To send a change:

1. Fork the repository and create a branch from `main`.
2. Write your commit messages as [Conventional Commits](https://www.conventionalcommits.org/), like `feat: ...` or `fix:
   ...`.
3. If players will notice the change, add it under `## [Unreleased]` in [`CHANGELOG.md`](CHANGELOG.md).
4. Open a pull request to `main`, and say which Minecraft versions and loaders you tested.

Please leave `mod.version` and the changelog's version numbers alone. I update those when I make a release.

### Translating

Copy [`en_us.json`](src/main/resources/assets/quickinfopanel/lang/en_us.json), rename it to your [language
code](https://minecraft.wiki/w/Language) (like `de_de.json`), and translate the values. You don't have to translate
everything, since anything missing shows in English.

## Development

You'll need JDK 25. Gradle downloads the older JDKs that some Minecraft versions use.

All versions and loaders are built from the same code with [Stonecutter](https://stonecutter.kikugie.dev/). Each
combination has its own project, like `26.4-fabric`. They're listed in [`settings.gradle.kts`](settings.gradle.kts), and
their dependencies are in [`stonecutter.properties.toml`](stonecutter.properties.toml). Code that only applies to some
versions is marked with comments like `//? if >=1.21 {`.

```bash
./gradlew build                                   # build everything
./gradlew :26.4-fabric:runClient                  # start the game with the mod
./gradlew :26.4-fabric:test                       # run the tests
./gradlew "Set active project to 1.21-fabric"     # switch your IDE to another version
./gradlew "Reset active project"                  # switch back before committing
```

## AI usage disclaimer

> [!WARNING]
> No generative AI was used to create Quick Info Panel's assets, and AI was not used to develop its core features. AI
> was used recently
> as an assistant for builds and CI, documentation, some features and refactoring.
>
> Every change is thoroughly reviewed by me.

## License

[MIT](LICENSE)
