# KOKORO 4.6 — ALIVE · Developer Handoff (Android Studio & Codex)

## 1. Контекст и неизменяемые инварианты
При дальнейшей разработке в Android Studio или Codex **запрещено** нарушать следующие инварианты:
1. `applicationId = "com.aistudio.kokoro.jpn5kx"` и `namespace = "com.example"` — не менять, иначе сломается обновление поверх установленного APK на смартфоне владельца.
2. `debug.keystore*` и `signingConfigs` в `app/build.gradle.kts` — не изменять и не удалять.
3. `app/src/main/assets/n5.json` — канонический учебный контент KOKORO 4.5 (`10` уроков, `85` слов, `46` блоков грамматики, `20` упражнений, `20` тестов, `28` проверок). Не менять стабильные `id` и `slug`.
4. `KokoroDatabase` находится на **schema version 2** с недеструктивной миграцией `MIGRATION_1_2`. При любых будущих изменениях схемы добавлять `MIGRATION_2_3` и не включать `fallbackToDestructiveMigration()`.
5. Оригинальные иллюстрации (`art_sakura`, `art_aoi`, `art_yuzu`, `art_chibi`, `art_cast`, `art_gate`, `art_fuji`, `art_logo` в `drawable-nodpi/*.webp`) — не перегенерировать и не искажать пропорции.
6. Аудио `res/raw/voice_*.mp3` — записи `Rin · elevenlabs.io` с некоммерческой лицензией free-plan. Перед коммерческой публикацией в Google Play их необходимо перегенерировать на коммерческом тарифе или переозвучить.
7. Скриншоты `KOKORO-REF-*.png` являются только визуальными референсами и не входят в runtime APK.

## 2. Реализовано vs Отложено (4.6 ALIVE)
### Реализовано полностью и работает офлайн
- Atmospheric Home 2.0 (4 времени суток, мягкие частицы с автопаузой, живые Сакура/Аой/Юдзу с реакцией на касание, контекстный диалоговый движок `RU/UZ/EN`).
- Learning Journey 2.0 (10 станций N5 + вехи Тории / Сакура / Фудзи, без блокировок).
- Immersive Lesson (7 секций с верхней навигацией, раскрывающиеся карточки слов, подсветка грамматики в примерах, встроенные кнопки аудио Rin).
- Flashcards & Review 2.0 (3D flip, реальные превью интервалов на `Again/Hard/Good/Easy`, shuffle, retry mistakes, session summary, режимы Self/Choice/Type и Forward/Reverse).
- Practice & Quiz 2.0 (анимация вопросов, комбо, пояснения, retry mistakes).
- Offline Listening 2.0 (20 MP3 Rin, play/pause/replay, `0.85×/1.0×`, прогресс, сворачиваемый текст).
- Mock JLPT N5 с сохранением/восстановлением черновика в Room, реальным аудио Rin на Q10–Q12 и историей попыток.
- Writing Studio 2.0 (10 знаков хираганы, анимированная демонстрация порядка черт, сохранение прогресса + XP).
- Gamification (дедуплицированный XP без накрутки, 12 уровней пути, серия дней с учётом локального TZ, 28-дневный календарь, 9 достижений, 7 значков спутницы).
- Шрифты с полной поддержкой CJK/каны/кириллицы/узбекской латиницы (`Manrope` 5 весов, `Noto Sans JP`, `Noto Serif JP`).
- Оптимизация APK: удаление `material-icons-extended` (`KokoroIcons.kt`) + lossless WebP (`-7.51 MiB` vs 4.5).

### Осознанно отложено (не имитируется фейками)
- `Речь` (распознавание произношения) — требует отдельного модуля SpeechRecognizer / оценки фонетики.
- `ИИ-сенсей` — облачный LLM намеренно не подключался в офлайн-версии.
- `Облако` / аккаунты / синхронизация — отложено до этапа бэкенда.
- Release-сборка с продакшен-ключом (в репозитории только debug signing config).
- Тестирование на физическом Xiaomi 17 и визуальная проверка скриншотов на живом эмуляторе (недоступны в контейнерной среде).

## 3. Технический долг для следующих итераций
1. Несколько UI-файлов по-прежнему >500 строк (`HomeScreen.kt` 869, `KokoroApp.kt` 866, `ReviewScreen.kt` 836, `LessonScreen.kt` 732, `CompanionWidgets.kt` 609, `ExamScreen.kt` 584) — при добавлении новых фич выносить секции в подпакеты `screens/home/`, `screens/lesson/`, `screens/review/`.
2. В `ExampleRobolectricTest.kt` используется `createComposeRule()` (в Compose 1.10+ помечено deprecated в пользу `v2.createComposeRule` с явной синхронизацией `StandardTestDispatcher`).
3. `:app:lintDebug` сообщает `0 errors, 55 warnings` (в основном предложения обновления зависимостей в каталоге и мелкие lint-подсказки) — можно почистить при плановом обновлении AGP/Compose.
4. `ExamCatalog` и `RinAudioCatalog` можно в будущем перенести из Kotlin-объектов в JSON в `assets/` для унификации с `n5.json`.

## 4. Как открыть в Android Studio / Codex и собрать APK
1. Экспортируйте проект из AI Studio в ZIP (или подключите GitHub) и распакуйте локально.
2. Откройте корневую папку в **Android Studio (Meerkat / Narwhal+)** с JDK 17+.
3. Не создавайте вручную `local.properties` с секретами — Android Studio сгенерирует `sdk.dir` автоматически.
4. Команды проверки из терминала (включая Codex CLI):
   - Юнит- и Robolectric-тесты: `./gradlew :app:testDebugUnitTest`
   - Android Lint: `./gradlew :app:lintDebug`
   - Сборка Debug APK: `./gradlew :app:assembleDebug` → файл `app/build/outputs/apk/debug/app-debug.apk`
   - Установка на Xiaomi 17 (поверх KOKORO 4.5 без потери данных): `adb install -r app/build/outputs/apk/debug/app-debug.apk`
