# KOKORO 4.7 — AWAKENING · Content Audit

**Version:** `4.7` (`versionCode = 3`)  
**Audit Date:** 2026-12-27  
**Verification Basis:** Automated integrity checks in `ExampleRobolectricTest` and `KokoroUnitTest` (`20/20` PASSED).

---

## 1. Executive Summary

KOKORO 4.7 expands the original canonical 10-lesson N5 snapshot (`app/src/main/assets/n5.json`) using a non-destructive additive layer (`app/src/main/assets/n5_extended.json`) while strictly preserving every legacy lesson ID, slug, translation, and bundled audio mapping.

| Content Domain | KOKORO 4.6 | KOKORO 4.7 | Source of Truth | Verification |
| :--- | ---: | ---: | :--- | :--- |
| N5 Lessons | 10 (`n5-01`..`n5-10`) | **25** (`n5-01`..`n5-25`) | `n5.json` + `n5_extended.json` | PASSED (`ExampleRobolectricTest`) |
| Vocabulary Words | 80 | **207** | `n5.json` + `n5_extended.json` | PASSED (`ExampleRobolectricTest`) |
| Grammar Patterns | 31 | **73** | `n5.json` + `n5_extended.json` | PASSED (`ExampleRobolectricTest`) |
| Lesson Questions (Exercises / Quizzes / Checks) | 47 | **143** | `n5.json` + `n5_extended.json` | PASSED (`ExampleRobolectricTest`) |
| Writing Studio Traceable Characters | 46 | **142** | `WritingCatalog.kt` | PASSED (`KokoroUnitTest`) |
| JLPT Practice Center Sets | 1 | **7** (3 full mocks + 4 topic drills) | `ExamAndWritingData.kt` | PASSED (`KokoroUnitTest`) |
| Bundled Rin Audio Clips (MP3) | 20 | **20** (unchanged, real only) | `res/raw/rin_*.mp3` | PASSED (`ExampleRobolectricTest`) |
| Localized UI Strings (RU / UZ / EN) | ~260 | **449** | `KokoroStrings.kt` | PASSED (`KokoroUnitTest`) |

---

## 2. Canonical Data Preservation (Lessons 1–10)

`app/src/main/assets/n5.json` was kept **100% intact** as the immutable canonical base snapshot from KOKORO 4.5. All 10 legacy lesson IDs and slugs remain unchanged so existing user progress and Room rows survive upgrades without data loss:

1. `n5-01` — `introductions`
2. `n5-02` — `things`
3. `n5-03` — `cafe`
4. `n5-04` — `hours`
5. `n5-05` — `travel`
6. `n5-06` — `meals`
7. `n5-07` — `gifts`
8. `n5-08` — `town`
9. `n5-09` — `hobbies`
10. `n5-10` — `location`

`app/src/main/assets/n5_extended.json` layers metadata onto Lessons 1–10 (localized `partOfSpeech`, `category`, mnemonic `association`, grammar `formula`, and `questionBindings` linking questions to target vocabulary/grammar IDs for telemetry) and appends Lessons `n5-11` through `n5-25` covering the full N5 progression (counters, adjectives, desires/requests, te-form, progressive actions, permission/prohibition, dictionary form, plain forms, giving/receiving, conditionals, and review topics).

---

## 3. Writing Studio 2.0 Catalog (`WritingCatalog.kt`)

Total traceable characters: **142** (all with vector guide strokes and readings/meanings in RU, UZ, EN):

- **Hiragana (Gojūon):** 46 characters
- **Katakana (Gojūon):** 46 characters
- **Dakuten, Handakuten & Yōon:** 20 characters
- **Starter JLPT N5 Kanji:** 30 characters

---

## 4. JLPT N5 Practice Center (`ExamAndWritingData.kt`)

Total sets: **7**

- **3 Full N5 Mock Exams** (12 questions each = 36 full mock questions covering Vocabulary, Grammar, Reading, and Listening).
- **4 Focused Topic Drills** (Vocabulary, Grammar, Reading, Listening).
- Every explanation (`whyRu`, `whyUz`, `whyEn`) is populated across all three supported locales.
- Listening items exclusively reference existing bundled `res/raw/rin_*.mp3` files; zero missing or broken audio references exist.

---

## 5. Audio Resources & Noncommercial Attribution

- **Bundled Audio:** 20 real MP3 files (`res/raw/rin_*.mp3`, total `813,238` B compressed inside APK), verified non-empty by `ExampleRobolectricTest.all20BundledRinMp3Resources_existAndAreNonEmpty`.
- **Attribution:** Preserved as **Rin · elevenlabs.io** (noncommercial free-plan audio; not licensed for commercial Play Store publication without licensed replacement recordings).
- **Honest Limitation:** Lessons `n5-11`..`n5-25` do **not** include synthetic, TTS-generated, or silent placeholder MP3 files. Audio playback controls appear strictly where real audio resources exist.

---

## 6. Visual Artwork Integrity

All original KOKORO PNG assets (`KOKORO-ART-Gate.png`, `KOKORO-ART-Fuji.png`, `KOKORO-ART-Sakura.png`, `KOKORO-ART-Aoi.png`, `KOKORO-ART-Yuzu.png`, `KOKORO-ART-Chibi.png`, `KOKORO-ART-Cast.png`, `KOKORO-ART-Logo.png`) are preserved as native Android drawable resources with original proportions and alpha transparency intact. No mascots or landscapes were redesigned or regenerated.

---

## 7. Deferred Content Modules

The following modules remain intentionally **DEFERRED** (not stubbed with fake data):
- **Speak (Speech Recognition / Pronunciation Scoring)**
- **AI Sensei / LLM Tutor**
- **Cloud Account Sync & Multi-Device Backup** (local JSON/CSV export & restore is implemented instead)
- **Additional Audio Recordings for Lessons 11–25**
