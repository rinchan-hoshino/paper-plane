# Changelog

All notable changes to Paper Plane are documented in this file.

## [2.0.5] - 2026-12-23

### Added
- Added rare chest loot drops for single-use Paper Planes (`paper_plane:paper_plane` and `paper_plane:back_paper_plane`, 1–2 per hit, reusable Ender planes strictly excluded) across vanilla exploration chests (village houses, dungeons, mineshafts, ruined portals, pillager outposts, stronghold corridors/libraries, shipwrecks, buried treasure, woodland mansions, igloos, desert pyramids, and jungle temples) via standard Global Loot Modifiers (Forge/NeoForge) and zero-recursion `LootTableMixin` (Fabric).
- Added hot-reloadable `enableChestLoot` configuration toggle (default `true`) that dynamically respects `enableTpa` and `enableBack` while preserving original per-plane drop ratios.
- Added hot-reloadable `enableRecipes` configuration toggle (default `true`) via `ShapedRecipeMixin` to allow loot-only servers to disable all 4 Paper Plane crafting recipes without restarting.
- Exposed both `enableChestLoot` and `enableRecipes` in `PaperPlaneConfigScreen` across all 3 Minecraft profiles (`1.20.1`, `1.21.1`, `26.1.2`) with full `en_us`, `zh_cn`, `zh_tw`, and `ja_jp` localizations.
- Expanded unit tests, 2,000-seed chest loot property tests, and real Minecraft `1.21.1` NeoForge packaged-JAR E2E GameTests covering chest loot config linkage and hot-reloaded recipe gating.

## [2.0.4] - 2026-11-21

### Changed
- Refined all 4 16x16 paper plane item sprites (`paper_plane`, `ender_paper_plane`, `back_paper_plane`, `ender_back_paper_plane`) with crisp origami fold shading, a visible finger-grip keel, and unified silhouette masks.

## [2.0.3] - 2026-11-21

### Fixed
- Fixed missing pack.mcmeta (ResourcePackInfo startup warning) on Minecraft 1.20.1 Forge.

## [2.0.2] - 2026-11-20

### Fixed
- Fixed `TeleportPlayerScreen.updateFilter()` failing to reset `scrollBar.setValue(0)` when the search filter changes, preventing a frozen scrollbar after scrolling down and narrowing/clearing the filter.
- Validated across the 6-target build matrix, property-based invariant tests, packaged-JAR architecture contracts, `e2eClientTest`, and real Minecraft 1.21.1 NeoForge `runE2eGameTestServer`.

## [2.0.1] - 2026-11-20

### Fixed
- Fixed a crash (`UnsupportedOperationException: attempt to set max value of panel scrollbar`) when opening `TeleportPlayerScreen` by letting FTB Library's `PanelScrollBar` calculate its scroll range automatically from `PlayerListPanel`.

## [2.0.0] - 2026-11-20

### Added
- Rebuilt `TeleportPlayerScreen` using native FTB Library scrollable `Panel` + `PanelScrollBar`, fixing list overflow on servers with more than 7 online players.
- Added player skin head avatars (`FaceIcon`) beside each player entry in the teleport picker.
- Added a live case-insensitive search box at the top of the teleport picker with Enter-to-send when narrowed to a single target.
- Added concise usage tooltips for all 4 paper plane items.
- Added subtle right-click sound feedback (`BOOK_PAGE_TURN` for all planes, layered with `AMETHYST_BLOCK_CHIME` for Ender planes).
- Replaced NightConfig with a zero-dependency commented `config/paper_plane.toml` supporting automatic hot-reload without restarting.
- Added native in-game Config Screen (`PaperPlaneConfigScreen`) integrated with Mod Menu (Fabric), Forge, and NeoForge.
- Added Traditional Chinese (`zh_tw`) and Japanese (`ja_jp`) localizations alongside updated `en_us` and `zh_cn`.
- Replaced project icon with a new 64x64 pixel-art badge (`512x512` `icon.png`).
- Added `26.1.2` item model definitions (`assets/paper_plane/items/*.json`), `FEATURE_MAP.md`, CI workflow, and `scripts/build-matrix.py`.

### Changed
- Converged supported build matrix to 6 mainstream targets: `1.20.1` (Fabric/Forge), `1.21.1` (Fabric/NeoForge), and `26.1.2` (Fabric/NeoForge).
- Consolidated fragmented `shared/` directories into `shared/core`, `shared/modern`, `shared/resources`, `shared/resources-modern`, `shared/test`, and compile-only `shared/modmenu-stub`.

### Removed
- Removed the Soggy Paper Plane (`paper_plane:soggy_paper_plane`) item, water-wetting `ItemEntityMixin`, models, and textures.
- Removed dead flight/entity remnants (`PaperPlaneFlightModel`, `PaperPlaneEntity`, `PaperPlaneEntityRenderer`, `PaperPlaneClientItemExtensions`, `entity.paper_plane.paper_plane`, and `docs/images/plane-in-flight.png`).
- Removed transitional version profiles (`1.19.2`, `1.20.4`, `1.20.6`, `1.21`, `1.21.11`) and unused `night-config` shading.

## [1.3.0] - 2026-10-27
- Added configurable native Back Paper Plane and Ender Back Paper Plane items.
- Settled single-use plane payments only after native teleport completion.

## [1.2.0] - 2026-10-24
- Fixed repeated teleport responses and removed throwing across all supported profiles.
