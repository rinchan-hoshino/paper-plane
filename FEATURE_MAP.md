# Paper Plane — Feature & Architecture Map

## Supported Targets (6)

| Profile Directory | Minecraft | Loaders | Java |
|---|---|---|---|
| `1.20.1/` | `1.20.1` | `fabric`, `forge` | 17 |
| `1.21.1/` | `1.21.1` | `fabric`, `neoforge` | 21 |
| `26.1.2/` | `26.1.2` | `fabric`, `neoforge` | 25 |

## Shared Layout (`shared/`)

| Directory | Scope | Contents |
|---|---|---|
| `shared/common.gradle` | All profiles | Wires shared source/resource sets, license packaging, and Fabric compile-only Mod Menu stub. |
| `shared/core/` | All profiles | Pure/cross-version core: `PlaneKind`, `PaperPlaneConfig` (zero-dep commented TOML + hot-reload `Holder` with `enableTpa`/`enableBack`/`enableChestLoot`/`enableRecipes`), `PaperPlaneChestLoot`, `PlayerFilter`, `SelectionSessions`, `TeleportPayments`, `TeleportResponseCommand`, `NativeWarmupMixin`. |
| `shared/modern/` | `1.21.1`, `26.1.2` | Shared modern server logic: `PaperPlane`, `TeleportRequestLedger`, `FtbBack`, `FtbPlayerData`, `PlayerEntry`, `TPACommandMixin`, `BackCommandInvoker`. |
| `shared/resources/` | All profiles | `icon.png` (512x512), 4-language `lang/*.json` (`en_us`, `zh_cn`, `zh_tw`, `ja_jp`), 4 3D origami item models (`models/item/*.json`), 4 item textures (`textures/item/*.png`). |
| `shared/resources-modern/` | `1.21.1`, `26.1.2` | 4 crafting recipes (`data/paper_plane/recipe/*.json`) and `paper_plane.mixins.json`. |
| `shared/test/` | All profiles | Unit, property, & architecture contract tests: `PaperPlaneConfigTest`, `PaperPlaneChestLootTest`, `PlayerFilterTest`, `SelectionSessionsTest`, `TeleportResponseCommandTest`, `PaperPlaneTextureRepairContractTest`, `PaperPlanePropertyTest`, `ArchitectureContractTest`. |
| `shared/modmenu-stub/` | Fabric compileOnly | Thin compile-time stub for `ModMenuApi` / `ConfigScreenFactory` (never packaged into output JARs). |

## Core Mechanics

1. **Server-Authoritative Selection & Ledger**
   - `SelectionSessions`: 30-second server-owned session tokens so clients cannot forge plane kinds or replay stale screens.
   - `TeleportRequestLedger`: Tracks active Paper Plane TPA requests tied to native FTB Essentials request IDs.
   - `TeleportPayments`: Wraps native FTB teleport execution (`NativeTeleportMixin` + `NativeWarmupMixin`) so single-use planes are consumed only after the teleport actually completes; cancellations/failures refund immediately.
2. **Legacy Save Migration**
   - `paper_plane:soggy_paper_plane` is aliased to `paper_plane:paper_plane` via `BuiltInRegistries.ITEM.addAlias` (Fabric 1.20.1 / 1.21.1 / 26.1.2), `DeferredRegister.addAlias` (NeoForge 1.21.1 / 26.1.2), and `MissingMappingsEvent` (Forge 1.20.1).
3. **Chest Loot & Recipe Gating**
   - `PaperPlaneChestLoot` + loader-native hooks (`PaperPlaneChestLootModifier` Global Loot Modifiers on Forge/NeoForge, `LootTableMixin` on Fabric): rare 1–2 single-use plane drops (`paper_plane` / `back_paper_plane`, never Ender planes) in exploration chests, hot-reloading `enableChestLoot`, `enableTpa`, and `enableBack`.
   - `ShapedRecipeMixin` (per MC version): hot-reloads `enableRecipes` to disable or restore all 4 crafting recipes without restarting.
4. **UI & Config**
   - `TeleportPlayerScreen` (per MC version): FTB Library scrollable `Panel` + `PanelScrollBar`, `FaceIcon` player avatars, live case-insensitive `TextBox` search with Enter-to-send.
   - `PaperPlaneConfigScreen` (per MC version): Native vanilla config screen (`enableTpa`, `enableBack`, `enableChestLoot`, `enableRecipes`) wired to Mod Menu (Fabric), `ConfigScreenHandler` (Forge), and `IConfigScreenFactory` (NeoForge).

## Verification Suites & Local Gates

- **Gate 1 — Packaged-JAR Black-Box E2E (`1.21.1/neoforge/src/e2e/` + `1.21.1/neoforge/src/e2eClient/`)**:
  Loads the built `paper_plane-neoforge-2.0.5.jar` alongside real upstream `FTB Library` + `FTB Essentials` + `Architectury` JARs in headless Minecraft `1.21.1` NeoForge `runE2eGameTestServer` (5 GameTests covering packaged JAR/Mixin verification, dual-player survival PaperPlane + `/tpaccept` + single-use consumption + BackPaperPlane return, reusable EnderPaperPlane + EnderBackPaperPlane, Global Loot Modifier chest loot config linkage, and hot-reloaded `enableRecipes` gating) plus `e2eClientTest` (`TeleportPlayerScreenBlackBoxE2eTest` exercising 12-player `initGui`/`addWidgets`/`alignWidgets`/scroll/`updateFilter`).
- **Gate 2 — Property-Based Invariant Tests (`shared/test/.../PaperPlanePropertyTest.java` + `1.21.1/common/src/test/.../TeleportRequestLedgerPropertyTest.java`)**:
  `>= 1,000` fixed-seed randomized iterations covering `SelectionSessions`, `PlayerFilter`, `TeleportResponseCommand`, and multi-player concurrent request/expiry/accept/deny/warmup payment state machine invariants.
- **Gate 3 — Architecture Contract Guardrails (`shared/test/.../ArchitectureContractTest.java`)**:
  Scans the real packaged `.jar` bytecode constant pool for dedicated-server client isolation, bidirectional Mixin closure, and clean artifact redlines (zero `rinlib`, zero `modmenu` compile-stub leakage).

## Build & Verification Commands

- Enable local `pre-push` hook (`.githooks/pre-push`):
  ```bash
  ./scripts/setup-hooks.sh
  ```
- Full 3-gate verification (native if JDK 17/21/25 installed, or reproducible container via `Dockerfile.verify`):
  ```bash
  ./scripts/verify.sh [--container]
  ```
