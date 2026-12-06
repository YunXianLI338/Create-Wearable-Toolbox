# Changelog

[中文](CHANGELOG.md)

> **Item duplication warning: versions 0.1.8–0.1.10 can duplicate a toolbox when binding or taking items from a toolbox held in the inventory through the radial menu. Update to 0.1.11 as soon as possible.**

## 0.1.11 — 2026-12-06

### Added

- Added a dedicated Curios "toolbox" slot for the toolbox.
- Added an "Enable Toolbox Slot" config option, enabled by default.

### Fixed

- Fixed the first attempt to take items from a toolbox held in the inventory failing and a duplicate toolbox appearing on the next attempt.
- When the main inventory is full, the held toolbox is placed in an empty hotbar slot; it only refuses to bind when the hotbar is also full.
- **Item duplication warning: versions 0.1.8–0.1.10 can duplicate a toolbox when binding or taking items from a toolbox held in the inventory through the radial menu. Update to 0.1.11 as soon as possible.**

## 0.1.10 — 2026-11-23

### Fixed

- Fixed bound hotbar slots not showing the brass border when a toolbox was opened from the inventory.
- Fixed "deposit to toolbox" doing nothing for some players on servers.
- Fixed the dedicated server reading a client config, which spammed the log and caused server lag.

## 0.1.9 — 2026-11-13

### Added

- When multiple toolboxes are equipped, the first visible curio-slot toolbox is rendered; if all are hidden, the chest-slot toolbox is used.

## 0.1.8 — 2026-11-05

### Fixed

- Fixed having to click a toolbox and then click again after choosing it from the V-key toolbox selection screen.
- Fixed items put back into a toolbox being automatically refilled into the hotbar after closing the screen.
- Fixed "deposit to all toolboxes" only handling the first worn toolbox.
- Fixed deleted color submodels still falling back to the brown model.
- Fixed model caches not refreshing after a resource reload, which required restarting the client.

## 0.1.7 — 2026-11-03

### Added

- Multiple toolboxes can be worn in the chest slot and Curios body slots; the radial menu now asks which toolbox to use before binding.
- Added an "open toolboxes from inventory" option, off by default; when enabled, toolboxes in the inventory can also be opened with the shortcut, with a selection step when there are several.

## 0.1.6 — 2026-11-01

### Added

- Added a "Toolbox Priority" setting with Equal, Wearable First, and Placed First options.
- Tooltips now read the actual key bindings instead of hardcoded key names.

## 0.1.5 — 2026-10-31

### Added

- Plays the same opening sound as a placed toolbox when the wearable toolbox V-key interface opens.
- Plays the same closing sound as a placed toolbox when the wearable toolbox V-key interface closes.

### Fixed

- Fixed being unable to take items from another compartment in the radial menu while holding an item.

## 0.1.4 — 2026-10-30

### Fixed

- Fixed being unable to clear a compartment filter and its hotbar binding by clicking an empty filter slot.

## 0.1.3-hotfix — 2026-10-29

### Fixed

- Fixed the toolbox on an armor stand not rotating with the stand.
- Fixed a dedicated-server startup failure caused by loading the client-only configuration screen class.

## 0.1.2 — 2026-10-27

### Added

- While the wearable toolbox interface is open, the player's arms extend forward as if operating the interface and the head tilts down, with a subtle sway.
- Other players can now see the wearer's arm pose, head tilt, and open-lid model while the toolbox interface is open.
- Added client-side options to disable the arm extension and head tilt animations independently.
- Added a configuration screen to the Mods menu.

### Fixed

- Fixed a trailing space in the mod metadata's `mod_id` that caused a crash on startup due to an invalid modId.

## 0.1.1 — 2026-10-26

### Added

- Added compatibility with Curios' hidden-slot toggle so the worn model is hidden together with the curio.

## 0.1.0 — Initial release

### Added

- Toolboxes can be equipped in the vanilla chest slot or, with Curios installed, in the body curio slot.
- The interface mirrors the placed toolbox's eight compartments and supports filters, quick move, stack sorting, and bulk deposit.
- Holding `Alt` opens the radial menu, where compartments can be bound to hotbar slots and automatically refilled or reclaimed.
- Bound hotbar slots display the same brass-colored border as the placed toolbox.
- The worn model uses a texture matching the toolbox color and switches to the open-lid model when the interface or radial menu is open.
- The worn toolbox takes priority when equipped, and `Shift`-clicking a toolbox in the inventory equips it quickly.
- Toolboxes can be placed in an armor stand's chest slot and render correctly on the stand.
- Curios is an optional dependency, and the chest-slot gameplay works without it.
