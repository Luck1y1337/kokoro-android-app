# Changelog

## [4.7] — AWAKENING (Unified Android Experience & Knowledge Update)

### Phase 0 — Критические исправления (4.6.1)
- **Локализация (`KokoroStrings.kt`):** устранён небезопасный fallback `return key`, который мог показывать технические ключи пользователю; добавлены все недостающие ключи RU/UZ/EN (итого 449 ключей), грамматическая плюрализация (`pluralWords`, `pluralCards`, `pluralDays`, `pluralLessons`, `pluralMinutes`, `pluralQuestions`) и автоматический тест полноты словарей.
- **Компоновка и вёрстка:** убран отрицательный `.offset()` и жёсткая обрезка hero-блока на `HomeScreen.kt` (переход на `IntrinsicSize.Min`); убрана надпись «Локальное демо» из верхнего бара (`KokoroChrome.kt`) и перенесена в `SettingsScreen.kt`; убран встроенный баннер `srsExperimentalNote` с `ReviewScreen.kt` (перенесён в `SettingsScreen.kt`); `RewardToastOverlay` перенесён вниз (`Alignment.BottomCenter`) с закрытием по тапу.
- **Корректность обучения и геймификации:**
  - Исправлена привязка объяснений в `ActivityScreen.kt` — каждый вопрос использует собственное `q.explanation` или точное `q.grammarId` вместо некорректного `lesson.grammar.firstOrNull()`.
  - Исправлен баг ложного поздравления с дневными целями в `KokoroRepository.kt` (`dailyGoalJustCompleted` срабатывает только при выполнении всех 4 целей, а не 1 из 4).
  - Исправлен расчёт серии (`streak`) в `syncAchievements()`.
  - В `RinAudioPlayer.kt` добавлена корректная работа с `AudioManager` audio focus (API 26+ и API 24–25).
  - В `AndroidManifest.xml` добавлен `android:windowSoftInputMode="adjustResize"`.

### Расширение учебной программы N5
- **25 уроков N5:** канонические уроки 1–10 (`n5.json`) сохранены со стабильными ID/slug'ами и обогащены через `n5_extended.json`; добавлены уроки 11–25 (`n5-11`..`n5-25`).
- Общий объём контента: **207 слов**, **73 грамматических правила**, **143 вопроса**.
- Расширен словарь `ReadingsEngine.kt` для фуриганы и ромадзи всех 25 уроков.

### Новые и обновлённые студии обучения
- **Grammar Studio (`GrammarStudioScreen.kt`):** поиск, фильтр по урокам, избранное, формулы построения, частые ошибки, мини-упражнения и трекинг освоения (+ достижение `GRAMMAR_10`).
- **Smart Vocabulary Studio (`VocabularyScreen.kt`):** вкладки Все / Сохранённые / Сложные / Учебный набор (5–10 слов), режим ассоциаций, мини-квиз по набору (Выбор / Ввод / Самопроверка, Прямое/Обратное), шторка слова с заметками.
- **SRS Review 3.0 (`ReviewScreen.kt`):** фильтры очереди (Все / Сложные / Недавние ошибки), прогноз нагрузки на 7 дней, процент удержания, шторка истории повторения слова и запись времени отклика (`responseMs`).
- **Writing Studio 2.0 (`WritingScreen.kt` + `WritingCatalog.kt`):** расширено с 10 хирагана до **142 знаков** (46 хирагана, 46 катакана, 20 дакутэн/ёон, 30 кандзи N5), режимы «По контуру» и «Свободно», переключение подсказок, пошаговая демонстрация.
- **JLPT N5 Practice Center (`ExamScreen.kt` + `ExamAndWritingData.kt`):** 3 полных пробных теста (`mock-1`, `mock-2`, `mock-3`) + 4 тематических блица, аналитика слабых разделов с переходом к тренировке.
- **Adaptive Study Plan & Local Reminders (`StudyPlanScreen.kt` + `StudyReminderScheduler.kt`):** 5 режимов сессии + локальное ежедневное напоминание (`AlarmManager.setInexactRepeating`, runtime `POST_NOTIFICATIONS`).
- **Personal Collections & Local Backup (`CollectionsScreen.kt` + `CollectionsSerializer.kt`):** личные колоды и слова, сохранённые слова/грамматика, заметки, экспорт/импорт CSV и JSON-бэкап/восстановление через Android SAF с подтверждением перезаписи.

### Motion Engine 2.0, Living Companions 3.0 и БД
- Добавлен `KokoroMotionEngine.kt` (направленные переходы `NavHost`, анимации вопросов, `kokoroPressScale`, `kokoroStaggerReveal`), учёт системного `ANIMATOR_DURATION_SCALE` в `Theme.kt`.
- Новые триггеры компаньонов (`ANSWER_WRONG_STREAK`, `DIFFICULT_WORDS_SESSION`, `GRAMMAR_MASTERED`, `COLLECTION_SAVED`) и плавное покачивание портрета (`LivingCompanionPortrait`).
- Room **Schema v3** с неразрушающей миграцией `MIGRATION_2_3` (`word_telemetry`, `grammar_mastery`, `personal_decks`, `personal_words`, `user_notes`).

---

## [4.6] — ALIVE
- Атмосфера по времени суток, живые компаньоны с чармами, геймификация XP/уровней/достижений/28-дневного календаря, 20 оффлайн MP3 Rin, Writing 1.0 (10 хирагана), Mock JLPT #1 (12 вопросов), Room v2 (`MIGRATION_1_2`), оптимизация размера APK до 22.52 MiB.

## [4.5] — Native Android Prototype
- Первичная нативная адаптация KOKORO 4.5 на Kotlin + Jetpack Compose с 10 уроками N5, SRS SM-2, RU/UZ/EN, светлой/тёмной темой и Room v1.
