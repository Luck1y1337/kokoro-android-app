# KOKORO 4.7 — AWAKENING (Native Android)

Нативное экспериментальное Android-приложение для ежедневного изучения японского языка уровня **JLPT N5** на базе **Kotlin + Jetpack Compose + Material 3 + Room + DataStore**.  
Независимый нативный компаньон веб-платформы KOKORO (не WebView, без изменения production web-проекта).

---

## 1. Идентификация сборки

| Параметр | Значение |
|---|---|
| App Name | `KOKORO` |
| `applicationId` | `com.aistudio.kokoro.jpn5kx` |
| `namespace` | `com.example` |
| `versionCode` | `3` |
| `versionName` | `4.7` |
| `minSdk` / `targetSdk` / `compileSdk` | `24` / `36` / `37` |
| Debug APK Size (`4.7`) | `24,423,976` B (`23.29 MiB`) |
| Debug APK Size (`4.6` baseline) | `23,611,231` B (`22.52 MiB`) |
| Delta (`4.6 -> 4.7`) | `+812,745` B (`+0.77 MiB`) |
| Локализация | Русский (`ru`), O‘zbekcha (`uz-Latn`), English (`en`) — 449 ключей |

---

## 2. Ключевые возможности KOKORO 4.7

### Учебная программа N5 (`n5.json` + `n5_extended.json`)
- **25 уроков N5** (`n5-01`..`n5-25`): канонические уроки 1–10 полностью сохранены (стабильные ID и slug'и `introductions`..`location`) и обогащены точными привязками объяснений `questionBindings`, частями речи, категориями, ассоциациями и формулами грамматики; добавлены уроки 11–25.
- **207 слов**, **73 грамматических правила**, **143 вопроса** (упражнения, тесты, быстрые проверки).
- Автоматическая фуригана, ромадзи и режим «Только кана» (`ReadingsEngine.kt`), покрывающие словарь всех 25 уроков.

### Студии обучения и практики
1. **Home (`HomeScreen.kt`)** — динамическая атмосфера по времени суток (`DayAtmosphere`), живой маскот (`Sakura` / `Aoi` / `Yuzu` + `Hide`), карточка продолжения урока, адаптивный **План дня**, раскрываемые дневные цели (0/4..4/4), 6 плиток быстрой практики, прогресс и выбор компаньона.
2. **Courses (`CoursesScreen.kt`)** — карта путешествия N5 из 25 станций с 5 визуальными чекпоинтами.
3. **Lesson (`LessonScreen.kt`)** — 6 секций урока, словарь с частями речи/категориями/ассоциациями, переходом в Grammar Studio, оффлайн-аудио Rin и личными заметками к уроку.
4. **Grammar Studio (`GrammarStudioScreen.kt`)** — 73 правила N5 с поиском, фильтром по урокам, избранным, формулами структуры, частыми ошибками, мини-упражнениями и трекингом освоения.
5. **Smart Vocabulary Studio (`VocabularyScreen.kt`)** — вкладки Все / Сохранённые / Сложные / Учебный набор (5–10 слов), режим ассоциаций, мини-квиз по набору (Выбор / Ввод / Самопроверка, Прямое / Обратное направление), шторка деталей слова с личной заметкой.
6. **SRS Review 3.0 (`ReviewScreen.kt`)** — детерминированный SM-2 (`f:<id>` / `r:<id>`), 3D-переворот карточки, фильтры очереди (Все / Сложные / Недавние ошибки), прогноз нагрузки на 7 дней, процент удержания, шторка истории повторения карточки, измерение времени ответа (`responseMs`).
7. **Writing Studio 2.0 (`WritingScreen.kt` + `WritingCatalog.kt`)** — **142 знака**: 46 хирагана (с сохранением оригинальных 10 траекторий `strokes.ts`), 46 катакана, 20 дакутэн/ёон и 30 базовых кандзи N5; режимы «По контуру» и «Свободно», показ/скрытие подсказок, пошаговая демонстрация черт, честное уведомление об отсутствии ИИ-распознавания почерка.
8. **JLPT N5 Practice Center (`ExamScreen.kt` + `ExamAndWritingData.kt`)** — 3 полных пробных теста N5 (`mock-1`, `mock-2`, `mock-3`, по 12 вопросов) + 4 тематических блица (лексика, грамматика, чтение, аудирование), таймер, восстановление черновика из Room, аналитика по разделам и рекомендации слабых зон. Все задания на аудирование используют только реальные встроенные MP3 Rin.
9. **Listening 2.0 (`ListeningScreen.kt`)** — оффлайн-воспроизведение 20 встроенных MP3 (`Rin · elevenlabs.io`, некоммерческая лицензия) с `AudioManager` audio focus, скоростью 0.85x/1.0x, повтором и раскрываемой транскрипцией.
10. **Adaptive Study Plan & Local Reminders (`StudyPlanScreen.kt` + `StudyReminderScheduler.kt`)** — 5 режимов сессии (5 мин, 15 мин, 30 мин, Только повтор, Только сложные) + локальное ежедневное напоминание через `AlarmManager.setInexactRepeating` и runtime-запрос `POST_NOTIFICATIONS` на Android 13+.
11. **Personal Collections & Local Backup (`CollectionsScreen.kt` + `CollectionsSerializer.kt`)** — личные колоды и слова (CRUD), сохранённые слова и грамматика, заметки, экспорт/импорт CSV (защита от CSV formula injection) и полный JSON-бэкап/восстановление через системный Android SAF без широких разрешений хранилища.
12. **Progress & Settings (`ProgressScreen.kt`, `SettingsScreen.kt`)** — XP, уровни, 28-дневный календарь серии, 10 достижений (включая `GRAMMAR_10`), чармы компаньонов, 4 цветовых акцента, светлая/тёмная тема, Reduced Motion (с учётом системного `ANIMATOR_DURATION_SCALE`), честные дисклеймеры локального режима, SM-2 и аудио Rin.

---

## 3. Архитектура и локальное хранение

- **UI:** Jetpack Compose + Material 3 + Navigation Compose + `KokoroMotionEngine` + `KokoroChrome`.
- **State:** `KokoroViewModel` + `StateFlow<KokoroUiState>` (`collectAsStateWithLifecycle`).
- **Database:** Room **Schema v3** (`KokoroDatabase.kt`) с неразрушающими миграциями `MIGRATION_1_2` и `MIGRATION_2_3`.
  - v1 таблицы: `question_credits`, `attempt_logs`, `bookmarks`, `srs_cards`, `review_events`.
  - v2 таблицы: `xp_ledger`, `unlocked_achievements`, `exam_history`, `exam_draft`.
  - v3 таблицы: `word_telemetry`, `grammar_mastery`, `personal_decks`, `personal_words`, `user_notes`.
- **Preferences:** Jetpack Preferences DataStore (`PrefsRepository.kt`).

---

## 4. Осознанно отложенные модули (DEFERRED)

- `Speak` (распознавание японской речи) — честный экран-заглушка (`DeferredFeatureScreen`).
- `AI Sensei / Tutor` — отложен до отдельного этапа интеграции.
- `Cloud Sync / Accounts` — отложены до отдельного этапа; в 4.7 добавлен локальный JSON-бэкап через SAF.
- Расширение некоммерческих аудиозаписей Rin для уроков 11–25 (на уроках 11–25 фиктивное аудио не добавляется).
