# CLAUDE.md — Lumen Bastion

Guide and operational skill for analyzing **Lumen Bastion** (Android Kotlin + Jetpack Compose optical tower-defence game), making safe changes, verifying gameplay & tests, and compiling a working APK.

---

## 1. Project Snapshot

- **App Name:** Lumen Bastion
- **Orientation:** `sensorLandscape` (16:9 world: `1600 × 900`, `16 × 9` grid, `100f` cell size, playable cols `1..14`, rows `1..7`)
- **Namespace:** `com.example` (do **not** rename `com/example/` packages or directories)
- **Application ID:** `com.aistudio.lumenbastion.qxvrkm`
- **Core Stack:** Kotlin `2.4.21` · AGP `9.1.1` · Compose BOM `2024.09.00` · Material 3 · Room `2.7.0` (KSP `2.3.14`) · Coroutines `1.10.2` · `minSdk 24` · `targetSdk 36` · `compileSdk 36.1`
- **Persistence:** Offline-only local Room database (`LumenDatabase`) — no login, no network required.
- **CI / APK Automation:** `.github/workflows/build-apk.yml` builds and uploads `app-debug.apk` as a downloadable artifact on push to `main`/`master` or manual dispatch.

---

## 2. Architecture & File Map

Keep simulation logic strictly decoupled from Android/Compose UI (`game/` must never import Compose or Android View classes).

### Simulation & Domain (`app/src/main/java/com/example/game/`)
| File | Responsibility |
| --- | --- |
| `model/Vec2.kt` | Pure math vector helpers, angle normalization, segment distance. |
| `model/GameModels.kt` | `WorldConfig`, `BeamColor`, `OpticalComponentType`, `EnemyType`, `Difficulty`, `RunModifiers`, `GameSnapshot`, `TutorialStep`, `UpgradeOption`, etc. |
| `simulation/LightSimulationEngine.kt` | Deterministic optical ray propagation (`BASE_DPS = 48f`, `MAX_RAY_DEPTH = 14`, `MAX_TOTAL_SEGMENTS = 96`, `MIN_INTENSITY = 0.14f`). Implements mirror reflection law, 3-way prism dispersion, focus lens multi-beam convergence, and 2-way splitter forks. |
| `simulation/CombatAndWaveEngine.kt` | Wave spawn scheduling, enemy movement along waypoints, ray hit checks (`hitRadius = enemy.type.radius + ray.width * 0.55f`), Shield Shade frontal/flank multipliers, Brute armor threshold, upgrade generation & application. |
| `simulation/CampaignDefinitions.kt` | **12 handcrafted progressive campaign stages** (`TOTAL_CAMPAIGN_STAGES = 12`, `36 ★` max) plus the 3-emitter **Endless Sanctum** (`generateEndlessWave`). |
| `simulation/GameEngine.kt` | Orchestrates state transitions (`PREP`, `COMBAT`, `UPGRADE_CHOICE`, `VICTORY`, `DEFEAT`), staging/preview-before-confirm drag-drop, direct-aim solver (`aimComponentToward`), undo/redo stacks, economy, tutorial triggers, and discoveries. |
| `audio/SoundEngine.kt` | Synthesized/local audio playback respecting SFX and music volume settings. |

### Persistence (`app/src/main/java/com/example/data/`)
| File | Responsibility |
| --- | --- |
| `PlayerProgressEntity.kt` | Local save schema (stars per stage, Shards, Cores, permanent upgrades, discoveries, volumes, tutorial toggle). |
| `GameDao.kt` / `LumenDatabase.kt` | Room DAO and DB setup (Schema v1). |
| `ProgressionRepository.kt` | Read/write bridge for player progression and resets. |

### UI & Rendering (`app/src/main/java/com/example/ui/`)
| File | Responsibility |
| --- | --- |
| `theme/Color.kt`, `Theme.kt`, `Type.kt` | Cosmic indigo-navy backdrop + glossy cobalt-blue panel palette, lime-green/cyan/gold/crimson accents, Material 3 theme. |
| `components/ArcadeUiKit.kt` | Reusable 3D glossy UI primitives: `CosmicBackdrop`, `ArcadePanel`, `ArcadeHeaderRibbon`, `ArcadeButton`, `ArcadeIconButton`, `ArcadeStatPill`, `SegmentedGaugeBar`, `ArcadeAlertDot`. |
| `components/OpticalIcons.kt` | Vector badges and tactical physics diagrams used in the HUD and Codex. |
| `canvas/BattlefieldCanvas.kt`, `BattlefieldViewport.kt` | Custom Compose `Canvas` renderer, pan/zoom transform, tile validation highlights, brass/golden aim handle drag controller, and touch routing. |
| `screens/MainMenuScreen.kt` | Cosmic menu with 4×3 12-level star-pedestal select grid, Endless Sanctum entry, Codex/Upgrades/Options triggers. |
| `screens/GameplayScreen.kt` | Landscape split: full-height battlefield + 212dp glossy cobalt right command rail (speed/codex/pause, HP/Lumen pills, 2×2 tap-or-drag optics deck, staged/selected rotation controls, green `SEND WAVE` button, floating `PreviewConfirmBar`). |
| `screens/GameplayOverlays.kt` | `UpgradeChoiceOverlay`, `PauseOverlay`, `VictoryOverlay` (3-star crown), `DefeatOverlay`, `ComponentInfoOverlay`. |
| `screens/CodexScreen.kt` | Tabbed field guide (`Optics`, `Shadows`, `Tactics`, `Discoveries`) in 2-column landscape layout. |
| `screens/UpgradesAndSettingsScreens.kt` | Permanent Shards upgrade shop (`BUY` buttons) + Options (`SegmentedGaugeBar` volume steppers, Tutorial `ON`/`OFF`, Reset Save dialog). |
| `GameViewModel.kt` / `MainActivity.kt` | Lifecycle-aware state holder, screen routing, edge-to-edge display setup, `BackHandler` integration. |

### Tests (`app/src/test/java/com/example/`)
- `LumenBastionEngineTest.kt` — Optics physics, placement/preview/aiming, 12-stage integrity, Stage 1 Mirror clear, Stage 6 undefended defeat, Endless Sanctum.
- `ProgressionRepositoryTest.kt` — Save/progression logic.
- `ExampleUnitTest.kt` — Sanity test.
- `ExampleRobolectricTest.kt` — Robolectric test (requires network on first run to fetch Robolectric SDK 36 JAR if not cached).

---

## 3. Skill Workflow: Analyze the Game

Follow this checklist whenever auditing, debugging, or balancing Lumen Bastion:

1. **Map & Optical Geometry Audit**
   - Verify all `LightSource` emitters in `CampaignDefinitions.kt` align with playable grid centers (`WorldConfig.cellCenter(col, row)`) and are blocked by neither pillars nor `SOURCE_EXCLUSION_RADIUS`.
   - Confirm un-bounced emitters do **not** accidentally sweep straight down the main lane/merge and auto-clear undefended waves (always test undefended `HARD` defeat on mid-campaign stages).
   - Check that `TOTAL_CAMPAIGN_STAGES == stages.size == 12` and every stage has non-empty `lightSources`, `paths`, and `waves`.
   - Verify Endless Sanctum intersection sockets `(5, 4)` and `(9, 4)` remain valid and fuse beams with a Focus Lens.

2. **Ray Physics & Performance Check**
   - Confirm `LightSimulationEngine.MAX_RAY_DEPTH`, `MAX_TOTAL_SEGMENTS`, and `MIN_INTENSITY` stay bounded so facing mirrors can never freeze the thread.
   - Check mirror reflection math (`r = d - 2(d·n)n`) and `aimComponentToward` (handles both placed components with `componentId != null` and staged previews with `componentId == null`).

3. **Balance Sanity Check**
   - Baseline tuned values: `BASE_DPS = 48f`, `hitRadius = enemy.type.radius + ray.width * 0.55f`, `REFUND_RATIO = 0.85f`.
   - `EnemyType` base HP/speed: Runner `34f / 76f`, Brute `132f / 44f` (armor threshold `1.05f`, mitigated `0.42×`, converged `1.40×`), Shield Shade `88f / 58f` (frontal `0.30×`, flank `1.45×`).
   - Run `LumenBastionEngineTest` after any balance/level edit to ensure Stage 1 Wave 1 is winnable unscathed with 1 aimed mirror **and** undefended Stage 6 Hard still results in `DEFEAT`.

4. **Interaction & Touch Control Invariants**
   - Never break the **preview-before-confirm** flow (`updateDragPlacementPreview` → `finishDockDrag` → `aimComponentToward(null, ...)` → `confirmStagedPlacement` / `cancelPlacement`).
   - Ensure zero Lumen is deducted until `confirmStagedPlacement()` passes validation.
   - Keep `Modifier.minimumInteractiveComponentSize()` (placed **before** `.size()`/`.height()`/`.clickable`) for 48dp touch targets on all interactive UI.
   - Preserve existing `snake_case` `testTag`s (`battlefield_canvas`, `dock_card_*`, `confirm_placement_button`, `cancel_placement_button`, `canvas_confirm_placement_button`, `canvas_cancel_placement_button`, `preview_confirm_bar`, `start_wave_button`, `speed_button`, `hud_codex_button`, `pause_button`, `undo_button`, `redo_button`, `reset_zoom_button`, `reclaim_button`, `tutorial_coach_banner`, `endless_wave_chip`, `codex_back_button`, `codex_tab_*`, `upgrades_back_button`, `upgrade_buy_*`, `settings_back_button`, `reset_save_button`).

5. **UI Theme & Metadata Sync**
   - Use `MaterialTheme.colorScheme` / `ArcadeUiKit` tokens rather than ad-hoc dark-gray colors.
   - If renaming `app_name` in `app/src/main/res/values/strings.xml`, also keep `metadata.json` `name` in sync.

---

## 4. Skill Workflow: Run Tests & Compile a Working APK

### Critical Constraints
- **Never** create or edit `local.properties` (set `ANDROID_SDK_ROOT` / `ANDROID_HOME` in the environment instead if running outside this container).
- **Never** modify `debug.keystore`, `debug.keystore.base64`, or the `signingConfigs` / `signingConfig` blocks in `app/build.gradle.kts`.
- **Never** remove `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API` from `metadata.json` if present.
- **Do not** run `./gradlew clean` unless strictly necessary.
- **Do not** run `adb` or instrumented `androidTest/` suites unless a real device/emulator is explicitly attached.

### Step 1 — Ensure `debug.keystore` Exists (Fresh GitHub Clone / CI)
Because `debug.keystore` is `.gitignore`d, generate a standard local debug keystore **only if missing**:
```bash
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -v \
    -keystore debug.keystore \
    -storepass android \
    -alias androiddebugkey \
    -keypass android \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi
```

### Step 2 — Run Fast JVM Unit Tests
Run the core simulation, balance, and progression tests first:
```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest \
  --tests com.example.LumenBastionEngineTest \
  --tests com.example.ProgressionRepositoryTest \
  --tests com.example.ExampleUnitTest
```
*(In offline containers, avoid running `ExampleRobolectricTest` because Robolectric may fail attempting to download its SDK 36 runtime JAR.)*

### Step 3 — Compile the Debug APK
```bash
./gradlew :app:assembleDebug --no-daemon
```

### Step 4 — Verify the Output APK
```bash
ls -lh app/build/outputs/apk/debug/app-debug.apk
cat app/build/outputs/apk/debug/output-metadata.json
```
Expected output:
- `app/build/outputs/apk/debug/app-debug.apk` (installable debug APK, ~19 MB)
- `applicationId`: `com.aistudio.lumenbastion.qxvrkm`
- `versionName`: `1.0` (`versionCode`: `1`)

### Optional — Verify APK Signature & Manifest (if Android build-tools are available)
```bash
apksigner verify --print-certs app/build/outputs/apk/debug/app-debug.apk
```

### Release APK Note
`buildTypes.release` requires environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) for the `upload` key alias. Do **not** hardcode credentials or commit `.jks` files. Use `:app:assembleDebug` for shareable testing builds and GitHub Actions artifacts unless release signing secrets are configured.

---

## 5. Troubleshooting Quick Reference

| Issue | Likely Cause | Fix |
| --- | --- | --- |
| `File google-services.json is missing` | Warning only (`MissingGoogleServicesStrategy.WARN`) | Safe to ignore; app runs offline with Room. |
| `debug.keystore` not found during `validateSigningDebug` | Fresh clone where `debug.keystore` is gitignored | Run the `keytool` command in Section 4, Step 1. |
| `ExampleRobolectricTest` fails with `IOException` | Offline environment cannot fetch Robolectric SDK 36 | Run the pure JVM `--tests` filter in Section 4, Step 2. |
| `full landscape combat ... expected:<DEFEAT> but was:<VICTORY>` | Un-reflected emitter beams sweeping across enemy spawn/merge lanes or `BASE_DPS` too high | Check `CampaignDefinitions.kt` emitter-to-lane alignment and `LightSimulationEngine.BASE_DPS`. |
| Unresolved Compose color/icon reference | Missing import after UI refactor | Add import from `com.example.ui.theme.*` or `androidx.compose.material.icons.*` and re-run `:app:assembleDebug`. |
| `Permission denied: ./gradlew` | Git executable bit missing | Run `chmod +x gradlew`. |
