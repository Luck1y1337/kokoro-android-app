# KOKORO 4.7 — AWAKENING · Performance & Build Size Report

**Version:** `4.7` (`versionCode = 3`)  
**Artifact:** `app/build/outputs/apk/debug/app-debug.apk`  
**Build Tooling:** Android Gradle Plugin + Kotlin + Jetpack Compose + Room v3

---

## 1. Debug APK Size Comparison

| Build | APK Size (Bytes) | APK Size (MiB) | Delta vs 4.6 | Target Budget | Status |
| :--- | ---: | ---: | ---: | ---: | :--- |
| KOKORO 4.6 ALIVE (Baseline) | `23,611,231` B | `22.52 MiB` | — | ≤ `35.00 MiB` | Baseline |
| **KOKORO 4.7 AWAKENING** | **`24,423,976` B** | **`23.29 MiB`** | **`+812,745` B (`+0.77 MiB`)** | **≤ `35.00 MiB`** | **PASSED** |

Adding 15 new N5 lessons (127 new words, 42 grammar patterns, 96 questions), 96 new traceable characters, 6 new JLPT sets, 5 Room v3 tables, Study Intelligence, Personal Collections, Study Planner, Motion Engine 2.0, and ~190 new localized strings increased the Debug APK by only **`+0.77 MiB`** (`+3.4%`).

### Compressed APK Contents Breakdown (`app-debug.apk`)

| Bucket | Compressed Size (Bytes) | Size (MiB) | Share |
| :--- | ---: | ---: | ---: |
| `dex` (Compiled Kotlin/Compose/Room bytecode) | `14,496,571` B | `13.83 MiB` | 59.4% |
| `drawables` (Original KOKORO PNG art & launcher icons) | `6,790,172` B | `6.48 MiB` | 27.8% |
| `audio_mp3` (20 bundled Rin MP3 files) | `813,238` B | `0.78 MiB` | 3.3% |
| `other` (Manifest, resources.arsc, metadata) | `635,225` B | `0.61 MiB` | 2.6% |
| `fonts` (Bundled Noto/editorial `.ttf` fonts) | `609,920` B | `0.58 MiB` | 2.5% |
| `assets` (`n5.json` + `n5_extended.json`) | `63,592` B | `0.06 MiB` | 0.3% |
| `native_libs` | `60,292` B | `0.06 MiB` | 0.2% |

*(Note: Debug APK includes unminified DEX and debug metadata; a Release R8/ProGuard build would be substantially smaller.)*

---

## 2. Runtime Performance & Architecture Optimizations

### Motion Engine 2.0 & Reduced Motion
- **Centralized Motion Specs (`KokoroMotionEngine.kt`):** Uses GPU-friendly `graphicsLayer` transforms (`scaleX`/`scaleY`/`alpha`/`translationX`) rather than triggering layout relayouts during transitions (`enterTransition`, `exitTransition`, `popEnterTransition`, `popExitTransition`, `questionEnter`, `questionExit`, `celebrationEnter`, `Modifier.kokoroPressScale`, `Modifier.kokoroStaggerReveal`).
- **System & App Reduced Motion (`Theme.kt`):** Combines `prefs.reduceMotion` with system `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` via `LocalReducedMotion`. When active, continuous sway (`LivingCompanionPortrait`), stagger delays, and spring transitions degrade cleanly to instant or minimal fades.

### Compose Recomposition & List Efficiency
- **Keyed `LazyColumn` / `LazyRow` Lists:** Lesson journeys, 207-word vocabulary catalog, 73-pattern grammar studio, collections, and progress feeds use stable string IDs as keys (`key = { it.id }`) to prevent unnecessary item recomposition and scroll state resets.
- **State Derivation:** Heavy filtering and intelligence computations (`DifficultWordsEngine`, `ReviewAnalytics`, `StudyPlanEngine`) are memoized via `remember(...)` keyed on source lists and query inputs rather than recomputing on every frame.

### Database & I/O Hygiene
- **Non-Destructive Room Schema v3 (`KokoroDatabase.kt`):** Indexed Room tables (`word_telemetry`, `grammar_mastery`, `personal_decks`, `personal_words`, `user_notes`) upgraded via `MIGRATION_1_2` and `MIGRATION_2_3`, avoiding main-thread blocking queries via `Flow` and suspend DAOs.
- **Audio Focus & Resource Lifecycle (`RinAudioPlayer.kt`):** Requests `AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`, releases `MediaPlayer` cleanly on completion/stop/dispose, and prevents overlapping playback leaks.
- **Battery-Friendly Reminders (`StudyReminderScheduler.kt`):** Uses `AlarmManager.setInexactRepeating` (no exact-alarm battery drain or `SCHEDULE_EXACT_ALARM` Play Policy overhead).

---

## 3. Automated Layout, Density & Build Verification

| Verification | Scope | Status |
| :--- | :--- | :--- |
| `:app:assembleDebug` | Full Debug APK assembly | **PASSED** |
| `:app:lintDebug` | Android Lint static analysis | **PASSED** (`0` errors, `56` warnings) |
| `:app:testDebugUnitTest` | 20 JVM + Robolectric tests (API 36) | **PASSED** (`20/20`) |
| Compact 360dp + Reduced Motion UI test | `w360dp`, `reduceMotion = true` | **PASSED** |
| Large 430dp UI test | `w430dp` | **PASSED** |
| Accessibility Font Scale 1.3x UI test | `w390dp`, `fontScale = 1.3f` | **PASSED** |
| Standard 412dp multi-locale / light & dark UI test | `w412dp`, RU/UZ/EN, Light/Dark | **PASSED** |

---

## 4. Honest Unverified Metrics

Because this build environment has **no physical Android device, ADB, or hardware GPU profiler**, the following hardware metrics remain **UNVERIFIED** and should be profiled on the target Xiaomi 17 (HyperOS) after installing `app-debug.apk`:

- **UNVERIFIED:** Real-device 60 Hz / 120 Hz frame timing (Perfetto / `adb shell dumpsys gfxinfo` jank percentiles).
- **UNVERIFIED:** Cold/warm startup latency (`TTID` / `TTFD`) on Snapdragon hardware.
- **UNVERIFIED:** Live memory footprint (PSS / Compose recomposition counts in Android Studio Layout Inspector).
- **UNVERIFIED:** Background `AlarmManager.setInexactRepeating` notification delivery under HyperOS battery optimization policies.
