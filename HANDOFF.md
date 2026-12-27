# KOKORO 4.7 AWAKENING — Developer Handoff

Документ для бесшовного продолжения разработки в Android Studio / Codex / CI без потери контекста, совместимости БД и бренд-идентичности.

---

## 1. Статус репозитория и сборки

- **Целевой репозиторий:** `https://github.com/Luck1y1337/kokoro-android-app`
- **Базовый коммит 4.6:** `fee06a925e0e40d2ea507fb75fc95289d8aeaf83`
- **Статус Git в облачном контейнере AI Studio:** `.git` не инициализирован в рабочей среде контейнера, поэтому локальный git-коммит/пуш не выполнялся автоматически. Для синхронизации с GitHub используйте кнопку GitHub в AI Studio или экспорт ZIP.
- **Собранный APK:** `app/build/outputs/apk/debug/app-debug.apk` (`24,423,976` B / `23.29 MiB`, `versionCode = 3`, `versionName = "4.7"`).
- **Signing & Package Compatibility:** `applicationId = "com.aistudio.kokoro.jpn5kx"`, `namespace = "com.example"`, `signingConfigs` и `debug.keystore*` сохранены без изменений — установка поверх 4.5/4.6 проходит как обычное обновление без потери данных.

---

## 2. Неприкосновенные инварианты

1. **Бренд и графика:** все оригинальные иллюстрации (`res/drawable-nodpi/art_*.webp`) не перерисовываются и сохраняют пропорции/альфу.
2. **Уроки 1–10 (`app/src/main/assets/n5.json`):** канонические ID (`n5-01`..`n5-10`) и slug'и (`introductions`, `things`, `cafe`, `hours`, `travel`, `meals`, `gifts`, `town`, `hobbies`, `location`) не изменяются. Все расширения 4.7 лежат в `app/src/main/assets/n5_extended.json` и сливаются в `CourseRepository.kt`.
3. **Неразрушающие миграции Room:** `KokoroDatabase` (версия 3) использует `MIGRATION_1_2` и `MIGRATION_2_3`. Никогда не включать `fallbackToDestructiveMigration()` в production-сборке.
4. **Аудио Rin (`res/raw/rin_*.mp3`):** 20 реальных MP3-файлов с некоммерческой атрибуцией `Rin · elevenlabs.io`. Не публиковать коммерчески без замены/лицензирования аудио и не подкладывать фиктивное аудио.
5. **Безопасность локализации:** `KokoroStrings.get()` никогда не возвращает сырой ключ; полнота словарей RU/UZ/EN проверяется в `KokoroUnitTest.localizationCatalog_isCompleteSafeAndPluralizesCorrectly`.
6. **Robolectric SDK:** `Robolectric 4.16.1` не поддерживает API 37 — во всех тестах сохраняйте `@Config(sdk = [36])`.

---

## 3. Карта ключевых файлов 4.7

### Data & Persistence
- `app/src/main/assets/n5.json` — канонические уроки 1–10.
- `app/src/main/assets/n5_extended.json` — обогащения уроков 1–10 + уроки 11–25.
- `app/src/main/java/com/example/data/CourseModels.kt`, `CourseRepository.kt` — модели и слияние контента.
- `app/src/main/java/com/example/data/KokoroDatabase.kt` — Room Schema v3 (`MIGRATION_1_2`, `MIGRATION_2_3`), DAO.
- `app/src/main/java/com/example/data/KokoroRepository.kt` — единый репозиторий, анти-фарминг XP, исправленная логика 4/4 дневных целей, v3 CRUD и backup/restore.
- `app/src/main/java/com/example/data/PrefsRepository.kt` — DataStore настройки (включая `reminderEnabled/Hour/Minute`, `studyBatchSize`).
- `app/src/main/java/com/example/data/RinAudioPlayer.kt` — оффлайн MediaPlayer с `AudioManager` focus.
- `app/src/main/java/com/example/data/StudyReminderScheduler.kt` — локальные напоминания (`AlarmManager.setInexactRepeating`, `StudyReminderReceiver`, runtime `POST_NOTIFICATIONS`).
- `app/src/main/java/com/example/data/WritingCatalog.kt` — 142 знака (46 хирагана, 46 катакана, 20 дакутэн/ёон, 30 кандзи N5).
- `app/src/main/java/com/example/data/ExamAndWritingData.kt` — 3 полных пробных теста N5 + 4 тематических блица.

### Domain & Intelligence
- `app/src/main/java/com/example/i18n/KokoroStrings.kt` — 449 ключей RU/UZ/EN + плюрализация.
- `app/src/main/java/com/example/domain/StudyIntelligence.kt` — `DifficultWordsEngine`, `ReviewAnalytics`, `StudyPlanEngine`.
- `app/src/main/java/com/example/domain/CollectionsSerializer.kt` — CSV/JSON сериализация с валидацией и защитой от CSV formula injection.
- `app/src/main/java/com/example/domain/GamificationEngine.kt` — XP, уровни, серия, 10 достижений (включая `GRAMMAR_10`).
- `app/src/main/java/com/example/domain/CompanionDialogueEngine.kt` — реплики Sakura/Aoi/Yuzu (Living Companions 3.0).
- `app/src/main/java/com/example/domain/ReadingsEngine.kt` — словарь фуриганы/ромадзи на 25 уроков.

### UI, Theme & Motion
- `app/src/main/java/com/example/ui/theme/Theme.kt` — темы + учёт системного `ANIMATOR_DURATION_SCALE` + плавные цветовые переходы.
- `app/src/main/java/com/example/ui/theme/KokoroMotionEngine.kt` — направленные переходы `NavHost`, анимации вопросов, `kokoroPressScale`, `kokoroStaggerReveal`.
- `app/src/main/java/com/example/ui/navigation/KokoroChrome.kt` — TopBar (без «Локальное демо»), BottomBar, MoreSheet, Sidebar.
- `app/src/main/java/com/example/ui/KokoroApp.kt`, `KokoroViewModel.kt` — маршрутизация всех 19 роутов и состояние.
- Новые/обновлённые экраны: `HomeScreen.kt`, `CoursesScreen.kt`, `LessonScreen.kt`, `ActivityScreen.kt`, `VocabularyScreen.kt`, `GrammarStudioScreen.kt`, `ReviewScreen.kt`, `WritingScreen.kt`, `ExamScreen.kt`, `StudyPlanScreen.kt`, `CollectionsScreen.kt`, `ProgressScreen.kt`, `SettingsScreen.kt`.

---

## 4. Что проверить на физическом устройстве (Xiaomi 17 / HyperOS)

Поскольку в облачном контейнере отсутствуют физическое устройство и ADB, на реальном смартфоне рекомендуется проверить:
1. Обновление поверх установленного APK `4.6` — убедиться в сохранности всех прошлых данных и миграции `v2 -> v3`.
2. Скролл, клавиатуру (`adjustResize`), SAF-диалоги экспорта/импорта CSV и JSON.
3. Системный запрос `POST_NOTIFICATIONS` и доставку локального напоминания в HyperOS (при агрессивном энергосбережении HyperOS может задерживать `setInexactRepeating`).
4. 60/120 Hz плавность переходов и отключение анимаций при системном `Animator duration scale = 0`.
5. Оффлайн-воспроизведение 20 MP3 Rin и перехват аудиофокуса при входящем звонке / стороннем плеере.
