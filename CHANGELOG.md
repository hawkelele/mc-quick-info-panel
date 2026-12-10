# Changelog

## [1.4.0]

- Added support for Minecraft 26.4.
- Added waypoints (Minecraft 1.21.6 and newer), shown on the vanilla locator bar. Waypoints from the other dimension can also be shown at their Overworld/Nether converted position.
- Added a Waypoints tab to the settings screen to add, rename, move, recolor, hide and remove waypoints, sort them by creation, name or distance, and import them from a JSON file (pick one or drop it on the screen).
- Added a waypoints button to the pause menu and an optional key binding to add a waypoint where you stand.
- Added `/qip waypoints` commands to list, add, edit and remove waypoints.
- Added an optional last death marker: a skull on the locator bar that shows where you last died, until you reach it. Off by default, turn it on in the waypoint settings.
- Servers can share waypoints with every player through `config/quickinfopanel/server_waypoints.json`, and LAN hosts and guests can share their own waypoints with each other.
- Added a safe edit mode that keeps waypoints read-only until you press their edit button; click a waypoint's coordinates to copy them.
- Added a setting to turn all waypoint features off.
- The settings screen is now split into tabs, with a Panels tab to show or hide each panel element.
- The panel now moves up when it would overlap the game's HUD.
- On NeoForge, the panel is now drawn behind the chat instead of over it.
- On Minecraft 26.4, the arrows under locator bar markers are no longer hidden behind the hotbar.

Fixed since 1.4.0-beta.1:

- Fixed a crash at startup on newer NeoForge versions, caused by waypoint sharing.

## [1.4.0-beta.1]

Beta: waypoints are new and may still change before 1.4.0.

- Added waypoints (Minecraft 1.21.6 and newer), shown on the vanilla locator bar. Waypoints from the other dimension can also be shown at their Overworld/Nether converted position.
- Added a Waypoints tab to the settings screen to add, rename, move, recolor, hide and remove waypoints, sort them by creation, name or distance, and import them from a JSON file (pick one or drop it on the screen).
- Added a waypoints button to the pause menu and an optional key binding to add a waypoint where you stand.
- Added `/qip waypoints` commands to list, add, edit and remove waypoints.
- Servers can share waypoints with every player through `config/quickinfopanel/server_waypoints.json`, and LAN hosts and guests can share their own waypoints with each other.
- Added a safe edit mode that keeps waypoints read-only until you press their edit button; click a waypoint's coordinates to copy them.
- The settings screen is now split into tabs, with a Panels tab to show or hide each panel element.
- The panel now moves up when it would overlap the game's HUD.

## [1.3.1]

- Added `/qip toggle axis` to show or hide the facing axis on the compass.
- Biomes without a translated name (e.g. new or modded biomes) now show a name built from their id, like "Sulfur Caves", instead of the raw translation key.
- Added names for the Sulfur Caves and Dappled Forest biomes.
- Fixed the key bindings on Minecraft 26.3: their default keys (B, N and comma) were mapped to the wrong keys, and two of them showed no label in the Controls screen. If you already played 26.3 with the mod, reset the three Quick Info Panel keys in the Controls screen.

## [1.3.0]

- Added an option to show compass axis inside the compass. Disabled by default.

## [1.2.10+fabric-26.1.2] - 2026-04-18

### Bugfixes
- The mod now hides the panel when any kind of server or game message is received, instead of overlapping with them.

## [1.2.9+fabric-26.1.2] - 2026-03-28

### Changed
- Updated to Minecraft 26.1.2.

## [1.2.6+fabric-26.1] - 2026-03-28

### Changed
- Removed the Y coordinate from the opposite-dimension panel, since it matches the current dimension's value.

### Fixed
- Inverted the visibility setting for the secondary panel.

## [1.0.1+fabric-1.21.11] - 2026-02-19

### Added
- Added a new section to the secondary panel showing weather and biome information.

### Changed
- Migrated to the official Minecraft mappings for future compatibility with unobfuscated versions of the game.
- Removed broken position settings that conflicted with the new biome/weather panel and vanilla F3 reduced-info view.

### Fixed
- Handled the new reduced debug info screen from vanilla Minecraft so the panel still renders when an item is pinned.

## [0.12.1+fabric-1.21.10] - 2025-12-05

### Added
- Added a toggle for opposite-dimension info directly in the ModMenu page.
- Added Italian translation.

### Changed
- Updated to Minecraft 1.21.10.
