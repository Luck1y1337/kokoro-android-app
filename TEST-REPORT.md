# Test & Verification Report — KOKORO 4.6 ALIVE

Дата отчёта: 2026-12-27  
Среда выполнения: Linux cloud build container (JDK + Gradle + Robolectric 4.16.1, SDK 36; физического устройства и Android Emulator/ADB в контейнере нет).

## 1. Сводная таблица проверок

| Проверка | Команда / Метод | Статус | Фактический результат |
|---|---|---|---|
| Компиляция приложения | `compile_applet` | **PASSED** | `Build succeeded - the applet is compiled` |
| Сборка Debug APK | `./gradlew :app:assembleDebug` | **PASSED** | `app/build/outputs/apk/debug/app-debug.apk` (`23,611,231` байт / `22.52 MiB`) |
| Unit + Robolectric + Compose UI тесты | `./gradlew :app:testDebugUnitTest` | **PASSED** | `13 / 13` тестов пройдено, `0` падений, `0` пропусков |
| Android Lint | `./gradlew :app:lintDebug` | **PASSED** | `0 errors`, `55 warnings` (`app/build/reports/lint-results-debug.html`) |
| Миграция Room v1 → v2 (`MIGRATION_1_2`) | `ExampleRobolectricTest.roomMigration1To2_preservesExistingV1DataAndBackfillsGamification` | **PASSED** | Реальный SQLite v1 файл с 5 таблицами мигрирован в v2 без потери строк; идемпотентный бэкфилл подтверждён |
| Холодный перезапуск Room + анти-накрутка XP + черновик экзамена | `ExampleRobolectricTest.coldRestartPersistence_andAntiFarmingXp_surviveDatabaseReopen` | **PASSED** | Файловая БД закрыта и открыта заново: прогресс, XP, запись каны и черновик экзамена восстановились |
| Проверка 20 встроенных MP3 Rin | `ExampleRobolectricTest.all20BundledRinMp3Resources_existAndAreNonEmpty` | **PASSED** | Все 20 ресурсов `res/raw/voice_*.mp3` существуют и содержат >5 KB каждый |
| Проверка шрифтов (CJK / Кириллица / Узбекский) | Python `fontTools` инспекция `.ttf` | **PASSED** | `Manrope` (5 весов, 285 глифов, кириллица + `‘` + макроны), `Noto Sans/Serif JP` (509 глифов: полная хирагана, катакана, все кандзи N5) |
| Сравнение размера APK (4.5 → 4.6) | `ls -la app-debug.apk` | **PASSED** | `31,481,298` Б → `23,611,231` Б (**-7,870,067 Б / -25.0%**) |
| Тестирование на физическом Xiaomi 17 | Установка и ручной прогон на смартфоне | **UNVERIFIED** | Физическое устройство недоступно в облачном контейнере |
| Живые скриншоты эмулятора / `adb` / `androidTest` | Эмулятор / ADB | **UNVERIFIED** | В среде выполнения отсутствуют Android Emulator и ADB |
| Release APK с продакшен-подписью | `./gradlew :app:assembleRelease` | **UNVERIFIED** | В проекте настроены только тестовые signingConfigs; release keystore отсутствует |
| Модули `Речь`, `ИИ-сенсей`, `Облако` | Осознанный скоуп 4.6 | **DEFERRED** | Явно помечены как отложенные без имитации фейковой работы |

## 2. Подробный список автоматических тестов (13 / 13 PASSED)

### `ExampleUnitTest` (1 тест)
1. `addition_isCorrect` — **PASSED**

### `KokoroUnitTest` (7 тестов)
2. `readingsEngine_producesExpectedFuriganaAndRomaji` — **PASSED**
3. `srsScheduler_usesDirectionalKeysAndDeterministicIntervals` — **PASSED**
4. `srsScheduler_matchesTypedAnswersAcrossMacronsAndScripts` — **PASSED**
5. `srsScheduler_dueQueueOrdersOverdueBeforeNewAndRespectsLimits` — **PASSED**
6. `examAndRinAndWritingCatalogs_haveCanonicalCounts` — **PASSED**
7. `companionDialogueEngine_coversAllCharactersTriggersAndLocalesWithAntiRepeat` — **PASSED** (3 спутницы × 14 триггеров × 3 языка + анти-повтор + 4 времени суток)
8. `gamificationEngine_levelsStreakAndAchievementsWorkAccurately` — **PASSED** (уровни 1..12, локальный TZ streak, 28-дневный календарь, оценка 9 достижений)

### `ExampleRobolectricTest` (`@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")`, 5 тестов)
9. `appName_andCanonicalN5Dataset_matchExactCounts` — **PASSED** (`10` уроков, `85` слов, `46` грамматик, `20` упражнений, `20` тестов, `28` проверок)
10. `all20BundledRinMp3Resources_existAndAreNonEmpty` — **PASSED**
11. `roomMigration1To2_preservesExistingV1DataAndBackfillsGamification` — **PASSED**
12. `coldRestartPersistence_andAntiFarmingXp_surviveDatabaseReopen` — **PASSED**
13. `composeUi_homeNavigationCompanionAndSettingsFlowsWork` — **PASSED** (Home CTA, тап по спутнице, переходы Courses → Review → Practice → Settings → смена языка/акцента/тёмной темы → возврат на Home)

## 3. Обнаруженные и исправленные ошибки во время QA
1. `ExamScreen.kt`: состояние `showTranscript` первоначально было объявлено вне `item { }` в `LazyListScope` — перенесено внутрь composable-блока.
2. `KokoroRepository.kt`: в `recordExamCompletion()` бонусный XP достижений суммировался дважды — исправлено.
3. `HomeScreen.kt`: высота героя уменьшена с `318dp` до `292dp` для комфортного размещения накладывающейся карточки урока на компактных экранах.
4. `ExampleRobolectricTest.kt`: в тесте миграции v1→v2 поправлено имя v1-таблицы `attempt_logs` (соответствует реальной схеме KOKORO 4.5).
