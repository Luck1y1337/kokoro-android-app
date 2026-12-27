# KOKORO 4.6 — ALIVE (Native Android)

## 1. Обзор проекта
**KOKORO 4.6 — ALIVE** — нативное Android-приложение (Kotlin + Jetpack Compose + Material 3) для ежедневного офлайн-изучения японского языка уровня JLPT N5, развивающее KOKORO 4.5 с сохранением оригинального бренда, иллюстраций, локализации (`RU / UZ / EN`), канонического контента `n5.json` и полной совместимости обновлений (`applicationId = "com.aistudio.kokoro.jpn5kx"`, `versionCode = 2`, `versionName = "4.6"`).

## 2. Идентификаторы и параметры сборки
- **App Name:** `KOKORO`
- **Namespace:** `com.example`
- **Application ID:** `com.aistudio.kokoro.jpn5kx`
- **Version:** `versionCode = 2`, `versionName = "4.6"`
- **SDK:** `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`
- **Размер Debug APK:** `23,611,231` байт (`22.52 MiB`) — на `7.51 MiB` (`-25.0%`) меньше, чем в 4.5 (`31,481,298` байт / `30.02 MiB`), несмотря на встроенные 20 MP3-записей Rin и полные CJK/кириллические шрифты.
- **Release Optimization:** `isMinifyEnabled = true`, `isShrinkResources = true` включены в `app/build.gradle.kts` (`release` не собирался без release-ключа — см. `TEST-REPORT.md`).

## 3. Архитектура и структура исходного кода (`app/src/main/java/com/example/`)

### Entry & Navigation
- `MainActivity.kt` — `enableEdgeToEdge()`, инициализация `KokoroAppContainer` (Room + DataStore + `RinAudioPlayer`) и `KokoroViewModel`.
- `ui/KokoroApp.kt` — `NavHost` (16 маршрутов), адаптивный макет (компактная нижняя панель с анимированным индикатором на телефонах и тёмная индиго-панель на планшетах `>= 740dp`), `ModalBottomSheet` «Ещё», `RewardToastOverlay` для уведомлений о XP/достижениях и автоматическая пауза аудио при `ON_PAUSE`.
- `ui/KokoroViewModel.kt` — единый реактивный `StateFlow<KokoroUiState>`, `StateFlow<AudioPlaybackState>`, `StateFlow<ExamAttemptState?>` с авто-восстановлением черновика пробного теста из Room, реакциями спутниц и однократным бэкфиллом геймификации при обновлении с 4.5.

### Data Layer (`data/`)
- `CourseModels.kt`, `CourseRepository.kt` — чтение канонического `assets/n5.json` через Moshi (`10` уроков, `85` слов, `46` блоков грамматики, `20` упражнений, `20` тестов, `28` быстрых проверок).
- `ExamAndWritingData.kt` — канонические данные 12 вопросов Mock JLPT N5, индекса 20 аудиоклипов Rin и 10 знаков хираганы с алгоритмом проверки штрихов `KanaStrokeMath.follows()`.
- `KokoroDatabase.kt` — **Room schema v2** с безопасной недеструктивной миграцией `MIGRATION_1_2` (добавлены таблицы `xp_ledger`, `unlocked_achievements`, `exam_drafts`, `exam_history`; все 5 таблиц v1 сохранены без потерь).
- `KokoroRepository.kt` — дедуплицированное начисление XP (защита от накрутки), авто-разблокировка 9 достижений, бэкфилл прогресса v1 → v2, сохранение и восстановление черновика и истории экзамена, запись завершённых знаков каны.
- `PrefsRepository.kt` — Jetpack DataStore Preferences (`locale`, `dark`, `accent`, `friend`, `charm`, `showFurigana`, `showRomaji`, `kanaOnly`, `reduceMotion`, дневные лимиты, направление/режим повторения, `hasLaunchedBefore`).
- `RinAudioPlayer.kt` — офлайн-обёртка над `MediaPlayer` для всех 20 локальных ресурсов `res/raw/voice_*.mp3` с play/pause/replay, прогрессом воспроизведения и переключением скорости `0.85× / 1.0×`.

### Domain Layer (`domain/`)
- `ReadingsEngine.kt` — разбор кандзи на фуригану (ruby), ромадзи и режим «Только кана».
- `SrsScheduler.kt` — локальный экспериментальный интервальный планировщик (SM-2-inspired) с направленными ключами `f:<id>` / `r:<id>` и `ProgressCalculator`.
- `CompanionDialogueEngine.kt` — полностью офлайн-движок характеров Сакуры, Аой и Юдзу: 4 времени суток (`DayAtmosphere`), 14 триггеров (`CompanionTrigger`), отдельные реплики на `RU / UZ / EN` и защита от повторов.
- `GamificationEngine.kt` — детерминированные ключи XP, 12 уровней пути KOKORO (явно отделённых от официального JLPT), серия дней по локальному часовому поясу, 28-дневный календарь активности и 9 достижений.

### Design System 2.0 (`ui/theme/`)
- `Color.kt` — палитра Washi Light / Night Indigo Dark, 4 акцента (Vermilion, Teal, Yuzu Gold, Wisteria Violet), атмосферные тинты времени суток, семантика обратной связи и геймификации.
- `Type.kt` — локальные шрифты с полной поддержкой кириллицы, узбекской латиницы, макронов и всех кандзи/каны N5 (`Manrope` 5 весов, `Noto Sans JP` 2 веса, `Noto Serif JP` 2 веса).
- `Theme.kt` — `KokoroTheme`, `LocalKokoroColors`, `LocalReduceMotion`, `KokoroMotion`.
- `KokoroIcons.kt` — компактный набор векторных иконок (замена тяжёлой библиотеки `material-icons-extended`, сэкономившая >4.5 МБ в DEX).

### Modular UI Components (`ui/components/`)
- `JapaneseText.kt` — `JapaneseReadingText` с Ruby-фуриганой, подсветкой грамматических токенов, `ReadingToggleBar`, `RinInlinePlayButton`, `RinAudioPlayerBar`.
- `CompanionWidgets.kt` — `LivingCompanionPortrait` (дыхание/нажатие, остановка при `ON_PAUSE` и `reduceMotion`), `CompanionSpeechBubble`, `ChibiSprite`, `CompanionSwitcherCard`, `CompanionRewardsCard`.
- `KokoroSurfaces.kt` — `KokoroPanel`, `KokoroPrimaryButton`, `KokoroBannerHeader`, `AtmosphereParticlesLayer`, `LessonPickerBar`, `RewardToastOverlay`.
- `ProgressWidgets.kt` — `XpLevelStrip`, `StreakCalendarCard`, `AchievementsCard`.

### Screens (`ui/screens/`)
1. `HomeScreen.kt` — Atmospheric Home 2.0 (герой с тории и тинтом времени суток, частицы, живая спутница и облачко реплик, накладывающаяся карточка урока, полоса Уровня/XP/Серии, раскрывающиеся цели дня, 2-колоночная быстрая практика, карточка повторения с Фудзи, выбор спутницы и значков).
2. `CoursesScreen.kt` — Learning Journey 2.0 (маршрут по 10 станциям N5 с вехами «Врата начала», «Сад сакуры», «Вершина Фудзи», без искусственных блокировок).
3. `LessonScreen.kt` — 7-секционный урок с верхней панелью быстрого перехода (`Введение / Словарь / Грамматика / Примеры / Проверка / Практика / Итог`), раскрывающимися карточками слов, подсветкой грамматики и кнопками аудио Rin.
4. `ActivityScreen.kt` — Практика и тест 2.0 (анимированные переходы, серия верных ответов/комбо, пояснение грамматики, «Повторить ошибки», чиби-реакции).
5. `ReviewScreen.kt` — Повторение 2.0 (3D-переворот карточки, превью реальных интервалов на кнопках `Again/Hard/Good/Easy`, перемешивание, «Повторить ошибки», экран итогов сессии).
6. `ExamScreen.kt` — Пробный JLPT N5 с авто-восстановлением черновика из Room, реальным аудио Rin в вопросах Q10–Q12, переключателем текста (transcript) и историей прошлых попыток.
7. `WritingScreen.kt` — Студия письма 2.0 (10 знаков хираганы, анимированный показ порядка черт, сетка васи, сохранённый прогресс и +15 XP за знак, честная пометка «не OCR»).
8. `ListeningScreen.kt` — Аудирование 2.0 (20 локальных MP3-клипов Rin с прогрессом, скоростью `0.85×/1.0×` и сворачиваемым текстом + переводом).
9. `VocabularyScreen.kt` — Словарь N5 с поиском, фильтром по урокам и закладками.
10. `SearchScreen.kt` — Мгновенный офлайн-поиск по урокам, 85 словам и грамматике.
11. `ProgressScreen.kt` — Уровень, XP, 28-дневный календарь, 9 достижений, значки спутницы и прогресс по урокам.
12. `SettingsScreen.kt` — Язык (`RU/UZ/EN`), тема, 4 акцента, живое превью японского чтения, выбор спутницы, Reduced Motion, лимиты, атрибуция аудио и сброс прогресса.
13. `DeferredFeatureScreen.kt` — Прозрачные офлайн-страницы для отложенных модулей (`Речь`, `ИИ-сенсей`, `Облако`).

## 4. Оригинальные ресурсы и атрибуция
- 8 оригинальных иллюстраций переведены в **lossless WebP** (побитово без потерь, с сохранением исходных размеров и прозрачности альфа-канала) в `app/src/main/res/drawable-nodpi/art_*.webp` (`6.47 MiB` против `9.56 MiB` PNG). Оригинальные PNG в `public/assets/aistudio/` не изменялись.
- 20 оригинальных аудиоклипов `Rin · elevenlabs.io` встроены в `app/src/main/res/raw/voice_*.mp3` (`813 KB`). **Лицензионное ограничение:** бесплатный некоммерческий тариф ElevenLabs — нельзя публиковать коммерчески без замены аудио.
