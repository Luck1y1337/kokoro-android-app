# KOKORO 4.7 AWAKENING — Test & Verification Report

Дата отчёта: 2026-12-27  
Окружение: Linux Cloud Build Container (JDK 21, Gradle, AGP, Robolectric 4.16.1 с `@Config(sdk = [36])`).  
Физическое устройство и Android Emulator/ADB в среде контейнера недоступны — соответствующие проверки честно отмечены как `UNVERIFIED`.

---

## 1. Сводная матрица проверок

| Проверка | Команда / Инструмент | Результат | Детали |
|---|---|---|---|
| Kotlin & Resource Compile | `compile_applet` / `:app:assembleDebug` | **PASSED** | `BUILD SUCCESSFUL`, Debug APK собран (`versionCode = 3`, `versionName = "4.7"`) |
| Unit-тесты (JVM) | `./gradlew :app:testDebugUnitTest` (`KokoroUnitTest`, `ExampleUnitTest`) | **PASSED (11/11)** | 0 failures, 0 skipped |
| Robolectric + Compose UI тесты | `./gradlew :app:testDebugUnitTest` (`ExampleRobolectricTest`, SDK 36) | **PASSED (9/9)** | 0 failures, 0 skipped |
| Суммарный прогон автотестов | `./gradlew :app:testDebugUnitTest` | **PASSED (20/20)** | 100% зелёный прогон |
| Android Static Lint | `./gradlew :app:lintDebug` | **PASSED** | **0 errors**, 56 warnings (единственная ошибка `MissingPermission` в `StudyReminderScheduler.kt` исправлена и перепроверена) |
| Аудит полноты локализации | Python AST/regex скан + `KokoroUnitTest` | **PASSED** | 449 ключей, 0 дубликатов, 0 отсутствующих ключей, 0 утечек сырых ключей |
| Размер Debug APK | `stat -c%s app/build/outputs/apk/debug/app-debug.apk` | **PASSED** | `24,423,976` B (`23.29 MiB`) <= лимит `35 MiB` |
| Физический Xiaomi 17 (HyperOS) | Ручная установка APK поверх 4.6 | **UNVERIFIED** | Нет физического устройства / ADB в контейнере |
| Живой Android Emulator / скриншоты / видео | ADB / Emulator | **UNVERIFIED** | Эмулятор недоступен агенту в контейнере |
| Профилирование 60/120 Hz на устройстве | Perfetto / Macrobenchmark | **UNVERIFIED** | Требуется физическое устройство |
| Доставка уведомлений в фоне (HyperOS) | `StudyReminderReceiver` на устройстве | **UNVERIFIED** | Код и permission-проверки верифицированы компилятором и Lint; реальная доставка требует устройства |
| Git commit / push в GitHub | `git` | **DEFERRED / N/A** | `.git` отсутствует в контейнере; пользователю предоставлена кнопка синхронизации GitHub в AI Studio |

---

## 2. Подробный список пройденных автотестов (20/20 PASSED)

### `KokoroUnitTest` (10/10 PASSED)
1. `localizationCatalog_isCompleteSafeAndPluralizesCorrectly` — проверка всех 449 ключей RU/UZ/EN, отсутствия утечки сырых ключей, безопасного fallback и правил склонения RU/UZ/EN.
2. `readingsEngine_producesExpectedFuriganaAndRomaji` — генерация фуриганы, ромадзи и режима «Только кана».
3. `srsScheduler_usesDirectionalKeysAndDeterministicIntervals` — направленные ключи `f:`/`r:` и интервалы SM-2.
4. `srsScheduler_matchesTypedAnswersAcrossMacronsAndScripts` — сопоставление ввода (кандзи, кана, ромадзи с макронами, переводы).
5. `srsScheduler_dueQueueOrdersOverdueBeforeNewAndRespectsLimits` — приоритет просроченных карточек и дневные лимиты.
6. `examAndRinAndWriting2Catalogs_haveCanonicalIntegrity` — 3 полных пробных теста + 4 блица, валидные индексы, только реальные MP3 ключи Rin, 142 знака Writing 2.0 (46+46+20+30) с проверкой траекторий `KanaStrokeMath.follows`.
7. `studyIntelligence_detectsDifficultWordsComputesForecastAndBuildsLocalizedPlans` — авто-выявление сложных слов, 7-дневный прогноз и удержание, 5 режимов плана дня на RU/UZ/EN.
8. `collectionsSerializer_roundTripsCsvAndJsonAndRejectsCorruptedPayloads` — CSV (включая нейтрализацию `=SUM(...)`) и JSON round-trip + отклонение битых файлов.
9. `companionDialogueEngine_coversAllCharactersTriggersAndLocalesWithAntiRepeat` — все 3 компаньона x все триггеры x RU/UZ/EN + анти-повтор + 4 времени суток.
10. `gamificationEngine_levelsStreakAndAchievementsWorkAccurately` — уровни XP, 28-дневный календарь серии и все 10 достижений (включая `GRAMMAR_10`).

### `ExampleRobolectricTest` (9/9 PASSED, `@Config(sdk = [36])`)
1. `appName_andExpandedN5Curriculum25Lessons_preserveIdsAndExactIntegrity` — 25 уроков, 207 слов, 73 грамматики, 143 вопроса, сохранённые ID/slug'и уроков 1–10, уникальность ID, валидность ответов и точные `questionBindings`.
2. `all20BundledRinMp3Resources_existAndAreNonEmpty` — все 20 `res/raw/rin_*.mp3` существуют и > 5 KB.
3. `roomMigration1To2To3_preservesExistingV1DataAndEnablesV3Tables` — реальная SQLite БД v1 -> Room v3 через `MIGRATION_1_2` + `MIGRATION_2_3`, сохранность всех строк, идемпотентный backfill XP, работа всех 5 таблиц v3.
4. `dailyGoalCompletion_regressionCheck_doesNotFireOnPartialProgress` — регрессия Phase 0: 1/4 целей НЕ вызывает ложное завершение дневной цели.
5. `coldRestartPersistence_andAntiFarmingXp_surviveDatabaseReopen` — анти-фарминг XP и сохранность кредитов, XP, черновика экзамена, колод и заметок после закрытия и повторного открытия БД с диска.
6. `composeUi_allCoreAnd47FlowsWorkAcrossThemesAndLocales` (`w412dp`) — переходы Home -> Courses -> Review (фильтры) -> Practice -> More -> Grammar Studio -> Study Plan -> Collections -> Settings (RU/UZ/EN, Gold accent, Dark) -> Home.
7. `composeUi_compact360dpWidthAndReducedMotion_rendersWithoutCrash` (`w360dp` + Reduced Motion).
8. `composeUi_large430dpWidth_rendersCleanly` (`w430dp` -> JLPT Center).
9. `composeUi_390dpWithLargeFontScale130Percent_rendersWithoutOverlapCrash` (`w390dp` + `fontScale = 1.3f`).

### `ExampleUnitTest` (1/1 PASSED)
1. `addition_isCorrect` — базовый шаблонный тест.
