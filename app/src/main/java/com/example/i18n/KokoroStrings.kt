package com.example.i18n

enum class KokoroLocale(val code: String, val nativeName: String) {
    RU("ru", "Русский"),
    UZ("uz-Latn", "O‘zbekcha"),
    EN("en", "English");

    val index: Int
        get() = when (this) {
            RU -> 0
            UZ -> 1
            EN -> 2
        }

    companion object {
        fun fromCode(code: String): KokoroLocale =
            entries.firstOrNull { it.code == code } ?: RU
    }
}

/**
 * Exact canonical localization map from KOKORO-UI-STRINGS.txt (apps/web/src/locales/index.ts),
 * extended for KOKORO 4.6 ALIVE (Levels, Streaks, Achievements, Interactive Lesson, Audio, Review 2.0).
 */
object KokoroStrings {
    private val map: Map<String, Triple<String, String, String>> = mapOf(
        // --- Canonical KOKORO-UI-STRINGS.txt keys ---
        "offline" to Triple("Без интернета", "Internet yo‘q", "Offline"),
        "exam" to Triple("Пробный JLPT", "Sinov JLPT", "Mock JLPT"),
        "lexicon" to Triple("Лексика", "Lug‘at", "Vocabulary"),
        "examInfo" to Triple(
            "Тренировка KOKORO, не официальный экзамен. За каждый верный ответ — 1 балл. Пропуски дают 0. Таймер идёт даже при выходе из раздела.",
            "KOKORO mashqi, rasmiy imtihon emas. Har bir to‘g‘ri javob uchun 1 ball, javobsiz savolga 0. Bo‘limdan chiqsangiz ham vaqt davom etadi.",
            "KOKORO practice, not an official exam. Each correct answer earns one point. Skips earn zero. The clock keeps running if you leave."
        ),
        "examStart" to Triple("Начать тест", "Testni boshlash", "Start test"),
        "examDuration" to Triple("12 заданий · 10 минут", "12 ta savol · 10 daqiqa", "12 questions · 10 minutes"),
        "examPrev" to Triple("Назад", "Orqaga", "Previous"),
        "examCheck" to Triple("К сдаче", "Tekshirish", "Check answers"),
        "examSend" to Triple("Сдать тест", "Testni yakunlash", "Submit test"),
        "examLeft" to Triple("Без ответа", "Javobsiz", "Unanswered"),
        "examDone" to Triple("Результат тренировки", "Mashq natijasi", "Practice result"),
        "examTime" to Triple("Время вышло", "Vaqt tugadi", "Time is up"),
        "examRight" to Triple("Верный ответ", "To‘g‘ri javob", "Correct answer"),
        "examYours" to Triple("Ваш ответ", "Javobingiz", "Your answer"),
        "writing" to Triple("Письмо", "Yozuv", "Writing"),
        "listen" to Triple("Аудирование", "Tinglash", "Listening"),
        "speak" to Triple("Речь", "Nutq", "Speaking"),
        "tutor" to Triple("ИИ-сенсей", "AI ustoz", "AI tutor"),
        "trace" to Triple(
            "Ведите от точки по выделенной линии или выберите следующую черту кнопкой.",
            "Nuqtadan chiziq bo‘ylab yuring yoki tugma bilan keyingi chiziqni tanlang.",
            "Trace from the dot or choose the next stroke using the buttons."
        ),
        "stroke" to Triple("Черта", "Chiziq", "Stroke"),
        "clear" to Triple("Очистить", "Tozalash", "Clear"),
        "draft" to Triple(
            "Синтез речи · ожидает проверки человеком",
            "Sintezlangan ovoz · inson tekshiruvi kutilmoqda",
            "Synthetic voice · pending human review"
        ),
        "transcript" to Triple("Текст и перевод", "Matn va tarjima", "Transcript and translation"),
        "line" to Triple("Фраза", "Ibora", "Phrase"),
        "localFeature" to Triple(
            "Эта функция доступна только при локальном запуске KOKORO. Здесь можно послушать фразы из урока.",
            "Bu funksiya faqat KOKORO kompyuterda mahalliy ishga tushirilganda mavjud. Bu yerda darsdagi iboralarni tinglashingiz mumkin.",
            "This feature requires a local KOKORO installation. You can listen to the lesson here."
        ),
        "unavailable" to Triple(
            "Модель недоступна. Проверьте запуск API и Ollama.",
            "Model mavjud emas. API va Ollama ishini tekshiring.",
            "Model unavailable. Check the API and Ollama."
        ),
        "unsupported" to Triple(
            "Распознавание недоступно. Послушайте и повторите фразу самостоятельно.",
            "Nutqni aniqlash mavjud emas. Tinglang va iborani takrorlang.",
            "Recognition unavailable. Listen and repeat on your own."
        ),
        "plain" to Triple("Без значка", "Belgisisiz", "No pin"),
        "star" to Triple("Звезда", "Yulduz", "Star"),
        "moon" to Triple("Луна", "Oy", "Moon"),
        "pins" to Triple("Значки спутницы", "Hamroh belgilari", "Companion pins"),
        "unlock" to Triple(
            "Открываются за завершённые уроки",
            "Tugallangan darslar uchun ochiladi",
            "Unlocked by completing lessons"
        ),
        "newLesson" to Triple("Следующий урок", "Keyingi dars", "Next lesson"),
        "due" to Triple("К повторению", "Takrorlash kerak", "Due now"),
        "free" to Triple("Без расписания", "Jadvalsiz", "Free practice"),
        "later" to Triple("Следующее повторение", "Keyingi takrorlash", "Next review"),
        "reverse" to Triple("Перевод → 日本語", "Tarjima → 日本語", "Translation → 日本語"),
        "forward" to Triple("日本語 → перевод", "日本語 → tarjima", "日本語 → translation"),
        "choice" to Triple("Выбор", "Tanlash", "Choice"),
        "type" to Triple("Ввод", "Yozish", "Type"),
        "self" to Triple("Самопроверка", "O‘zini tekshirish", "Self-check"),
        "flip" to Triple("Показать ответ", "Javobni ko‘rsatish", "Reveal answer"),
        "check" to Triple("Проверить", "Tekshirish", "Check"),
        "answer" to Triple("Ваш ответ", "Javobingiz", "Your answer"),
        "again" to Triple("Снова", "Yana", "Again"),
        "hard" to Triple("Трудно", "Qiyin", "Hard"),
        "good" to Triple("Хорошо", "Yaxshi", "Good"),
        "easy" to Triple("Легко", "Oson", "Easy"),
        "miss" to Triple("Неверно", "Noto‘g‘ri", "Incorrect"),
        "grade" to Triple("Как легко вспомнили?", "Eslash oson bo‘ldimi?", "How easy was it?"),
        "saved" to Triple("Закладки", "Saqlanganlar", "Bookmarks"),
        "all" to Triple("Все слова", "Barcha so‘zlar", "All words"),
        "history" to Triple("История повторений", "Takrorlash tarixi", "Review history"),
        "attempts" to Triple("Попытки", "Urinishlar", "Attempts"),
        "accuracy" to Triple("Точность", "Aniqlik", "Accuracy"),
        "errors" to Triple("Ошибки", "Xatolar", "Mistakes"),
        "reading" to Triple("Чтение", "O‘qish", "Reading"),
        "motion" to Triple("Уменьшить движение", "Harakatni kamaytirish", "Reduce motion"),
        "accent" to Triple("Цвет акцента", "Asosiy rang", "Accent color"),
        "target" to Triple("Карточек в день", "Kunlik kartalar", "Cards per day"),
        "red" to Triple("Киноварь", "Qizil", "Vermilion"),
        "teal" to Triple("Бирюза", "Feruza", "Teal"),
        "gold" to Triple("Золото", "Oltin", "Gold"),
        "violet" to Triple("Глициния", "Binafsha", "Wisteria"),
        "showRomaji" to Triple("Ромадзи", "Romaji", "Romaji"),
        "showFurigana" to Triple("Фуригана", "Furigana", "Furigana"),
        "chapterCheck" to Triple("Проверьте себя", "O‘zingizni sinang", "Check yourself"),
        "kana" to Triple("Только кана", "Faqat kana", "Kana only"),
        "kanji" to Triple("Кандзи и кана", "Kanji va kana", "Kanji and kana"),
        "cloud" to Triple("Учётная запись", "Hisob", "Account"),
        "limit" to Triple("Новых карт в день", "Kunlik yangi kartalar", "New cards per day"),
        "reviewLimit" to Triple("Повторов в день", "Kunlik takrorlashlar", "Daily reviews"),
        "schedule" to Triple("По расписанию", "Jadval bo‘yicha", "Scheduled"),
        "noHistory" to Triple("Пока нет попыток", "Hali urinishlar yo‘q", "No attempts yet"),
        "home" to Triple("Главная", "Bosh sahifa", "Home"),
        "courses" to Triple("Уроки", "Darslar", "Lessons"),
        "words" to Triple("Словарь", "Lug‘at", "Dictionary"),
        "review" to Triple("Повторение", "Takrorlash", "Review"),
        "practice" to Triple("Практика", "Mashq", "Practice"),
        "quiz" to Triple("Тест", "Test", "Quiz"),
        "progress" to Triple("Прогресс", "Natijalar", "Progress"),
        "more" to Triple("Ещё", "Yana", "More"),
        "settings" to Triple("Настройки", "Sozlamalar", "Settings"),
        "demo" to Triple("Локальное демо", "Mahalliy demo", "Local demo"),
        "tag" to Triple("Японский язык", "Yapon tili", "Japanese"),
        "search" to Triple("Поиск по урокам и словам", "Dars va so‘zlarni qidirish", "Search lessons and words"),
        "dark" to Triple("Night Indigo", "Night Indigo", "Night Indigo"),
        "light" to Triple("Washi Light", "Washi Light", "Washi Light"),
        "lang" to Triple("Язык", "Til", "Language"),
        "hide" to Triple("Скрыть", "Yashirish", "Hide"),
        "show" to Triple("Показать", "Ko‘rsatish", "Show"),
        "friends" to Triple("Моя спутница", "Hamrohim", "My companion"),
        "sakura" to Triple("Сакура", "Sakura", "Sakura"),
        "aoi" to Triple("Аой", "Aoi", "Aoi"),
        "yuzu" to Triple("Юдзу", "Yuzu", "Yuzu"),
        "art" to Triple("Оригинальные иллюстрации KOKORO", "Asl KOKORO illyustratsiyalari", "Original KOKORO artwork"),
        "load" to Triple("Загружаем уроки…", "Darslar yuklanmoqda…", "Loading lessons…"),
        "error" to Triple("Не удалось загрузить курс", "Kurs yuklanmadi", "Could not load the course"),
        "empty" to Triple("Уроков пока нет", "Hozircha darslar yo‘q", "No lessons yet"),
        "retry" to Triple("Попробовать снова", "Qayta urinish", "Try again"),
        "none" to Triple("Ничего не найдено", "Hech narsa topilmadi", "No results"),
        "start" to Triple("Начать урок", "Darsni boshlash", "Start lesson"),
        "resume" to Triple("Продолжить", "Davom etish", "Continue"),
        "repeat" to Triple("Пройти ещё раз", "Yana o‘tish", "Start again"),
        "lesson" to Triple("Урок", "Dars", "Lesson"),
        "course" to Triple("Основы японского", "Yapon tili asoslari", "Japanese basics"),
        "welcome" to Triple("Начнём изучать японский?", "Yapon tilini boshlaymizmi?", "Ready to learn Japanese?"),
        "back" to Triple("Продолжим изучать японский?", "Yapon tilini davom ettiramizmi?", "Ready for more Japanese?"),
        "goals" to Triple("Цели на сегодня", "Bugungi maqsadlar", "Today’s goals"),
        "goal1" to Triple("Пройти упражнение", "Mashqni bajarish", "Finish an exercise"),
        "goal2" to Triple("Сдать тест", "Testdan o‘tish", "Pass a quiz"),
        "goal3" to Triple("Повторить слова", "So‘zlarni takrorlash", "Review vocabulary"),
        "goal4" to Triple("Завершить урок", "Darsni tugatish", "Finish a lesson"),
        "grammar" to Triple("Грамматика", "Grammatika", "Grammar"),
        "examples" to Triple("Примеры", "Misollar", "Examples"),
        "exercise" to Triple("Упражнение", "Mashq", "Exercise"),
        "translate" to Triple("Выберите перевод", "Tarjimani tanlang", "Choose the translation"),
        "right" to Triple("Верно!", "To‘g‘ri!", "Correct!"),
        "wrong" to Triple("Пока неверно. Попробуйте ещё раз.", "Xato. Yana urinib ko‘ring.", "Incorrect. Try again."),
        "done" to Triple("Урок пройден!", "Dars tugadi!", "Lesson complete!"),
        "finished" to Triple("Повторение завершено", "Takrorlash tugadi", "Review complete"),
        "next" to Triple("Дальше", "Keyingi", "Next"),
        "completed" to Triple("Пройдено уроков", "Tugallangan darslar", "Lessons completed"),
        "known" to Triple("Слов повторено", "Takrorlangan so‘zlar", "Words reviewed"),
        "answers" to Triple("Верных ответов", "To‘g‘ri javoblar", "Correct answers"),
        "quick" to Triple("Быстрая практика", "Tezkor mashq", "Quick practice"),
        "reviewStart" to Triple("Повторить слова", "Takrorlash", "Review words"),
        "reviewInfo" to Triple("Слова урока", "Dars so‘zlari", "Lesson vocabulary"),
        "read" to Triple("Читать урок", "Darsni o‘qish", "Read lesson"),
        "pick" to Triple("Выберите ответ", "Javobni tanlang", "Choose an answer"),
        "rule" to Triple(
            "Для завершения ответьте верно на все вопросы упражнения и теста.",
            "Darsni tugatish uchun mashq va testdagi barcha savollarga to‘g‘ri javob bering.",
            "Answer every exercise and quiz question correctly to finish."
        ),
        "local" to Triple(
            "Настройки и прогресс хранятся только на этом устройстве.",
            "Sozlamalar va natijalar faqat shu qurilmada saqlanadi.",
            "Settings and progress stay on this device."
        ),
        "srsNote" to Triple(
            "Экспериментальный локальный планировщик повторений (упрощённый, не веб-FSRS).",
            "Tajribaviy mahalliy takrorlash jadvali (soddalashtirilgan, veb-FSRS emas).",
            "Experimental local spaced-repetition scheduler (simplified, not web FSRS)."
        ),
        "audioLicenseNote" to Triple(
            "Озвучка Rin · elevenlabs.io (некоммерческая демо-лицензия; ожидает проверки носителем). Все 20 клипов доступны офлайн.",
            "Rin ovozi · elevenlabs.io (notijorat demo litsenziyasi; ona tili tekshiruvi kutilmoqda). Barcha 20 klip oflayn ishlaydi.",
            "Rin voice · elevenlabs.io (noncommercial demo license; pending native review). All 20 clips work offline."
        ),
        "deferredBadge" to Triple("Позже", "Keyinroq", "Later"),
        "deferredSpeakInfo" to Triple(
            "Практика речи и распознавание микрофона оставлены для следующего этапа. Сейчас доступны уроки, озвучка Rin, повторение, письмо и пробный JLPT N5.",
            "Nutq mashqi keyingi bosqichga qoldirilgan. Hozir darslar, Rin audio, takrorlash, yozuv va sinov JLPT N5 to‘liq ishlaydi.",
            "Speaking recognition is planned for a later stage. Lessons, Rin audio, flashcards, writing, and Mock JLPT N5 are ready now."
        ),
        "deferredTutorInfo" to Triple(
            "ИИ-сенсей намеренно не подключён в этой офлайн-версии. Локальные спутницы Сакура, Аой и Юдзу поддерживают тебя прямо на устройстве.",
            "AI ustoz ushbu oflayn versiyada ataylab ulanmagan. Sakura, Aoi va Yuzu hamrohlari qurilmada oflayn ishlaydi.",
            "AI tutor stays offline-disabled in this release. Local companions Sakura, Aoi, and Yuzu react right on your device."
        ),
        "deferredCloudInfo" to Triple(
            "Облачная синхронизация отложена. Весь прогресс, опыт, серия и достижения хранятся локально в Room и DataStore.",
            "Bulutli sinxronizatsiya keyinga qoldirilgan. Barcha natija, XP, seriya va yutuqlar qurilmada Room va DataStore da saqlanadi.",
            "Cloud sync is deferred. All progress, XP, streaks, and achievements stay safely stored locally in Room and DataStore."
        ),
        "unofficialBadge" to Triple("Неофициальный пробный тест", "Norasmiy sinov testi", "Unofficial practice test"),
        "writingSuccess" to Triple("Черта пройдена!", "Chiziq to‘g‘ri!", "Stroke matched!"),
        "writingRetry" to Triple("Попробуйте провести ближе к направляющей линии.", "Yo‘naltiruvchi chiziqqa yaqinroq chizing.", "Try tracing closer to the guide."),
        "writingComplete" to Triple("Символ написан!", "Belgi yozildi!", "Character complete!"),
        "writingDemo" to Triple("Показать порядок", "Tartibni ko‘rsatish", "Play stroke order"),
        "writingNote" to Triple(
            "Пошаговая обводка 10 знаков хираганы (не свободное OCR-распознавание).",
            "10 ta hiragana belgisini bosqichma-bosqich chizish (erkin OCR emas).",
            "Guided stroke tracing for 10 hiragana characters (not freeform handwriting OCR)."
        ),
        "close" to Triple("Закрыть", "Yopish", "Close"),
        "allLessons" to Triple("Все уроки", "Barcha darslar", "All lessons"),
        "resetProgress" to Triple("Сбросить прогресс", "Natijalarni tozalash", "Reset progress"),
        "resetConfirm" to Triple(
            "Удалить весь локальный прогресс, опыт, достижения, закладки и историю повторений?",
            "Barcha mahalliy natija, XP, yutuq, saqlanganlar va takrorlash tarixi o‘chirilsinmi?",
            "Delete all local progress, XP, achievements, bookmarks, and review history?"
        ),
        "cancel" to Triple("Отмена", "Bekor qilish", "Cancel"),

        // --- KOKORO 4.6 ALIVE additions ---
        "morning" to Triple("Утро", "Tong", "Morning"),
        "day" to Triple("День", "Kun", "Day"),
        "evening" to Triple("Вечер", "Kech", "Evening"),
        "night" to Triple("Ночь", "Tun", "Night"),
        "tapCompanionHint" to Triple("Нажми на спутницу", "Hamrohni bosing", "Tap companion"),

        // Gamification: Levels, XP, Streak, Achievements, Charms
        "level" to Triple("Уровень", "Daraja", "Level"),
        "levelNote" to Triple(
            "Уровень пути KOKORO (не официальная квалификация JLPT).",
            "KOKORO yo‘l darajasi (rasmiy JLPT darajasi emas).",
            "KOKORO journey level (separate from official JLPT grades)."
        ),
        "streak" to Triple("Серия", "Seriya", "Streak"),
        "bestStreak" to Triple("Лучшая", "Eng yaxshi", "Best"),
        "daysShort" to Triple("дн.", "kun", "d"),
        "activityCalendar" to Triple("Календарь активности · 28 дней", "Faollik taqvimi · 28 kun", "Activity calendar · 28 days"),
        "achievements" to Triple("Достижения", "Yutuqlar", "Achievements"),
        "rewards" to Triple("Награды", "Mukofotlar", "Rewards"),
        "earnedXp" to Triple("Получено опыта", "Olingan tajriba", "XP earned"),

        "lvlTitle1" to Triple("Первые шаги", "Ilk qadam", "First Steps"),
        "lvlTitle2" to Triple("Росток сакуры", "Sakura niholi", "Sakura Sprout"),
        "lvlTitle3" to Triple("Читатель каны", "Kana o‘quvchisi", "Kana Reader"),
        "lvlTitle4" to Triple("Путник тории", "Torii sayohatchisi", "Torii Traveler"),
        "lvlTitle5" to Triple("Искатель слов", "So‘z izlovchi", "Word Seeker"),
        "lvlTitle6" to Triple("Хранитель ритма", "Sur’at posboni", "Rhythm Keeper"),
        "lvlTitle7" to Triple("Мастер фраз", "Ibora ustasi", "Phrase Crafter"),
        "lvlTitle8" to Triple("Голос утра", "Tong ovozi", "Morning Voice"),
        "lvlTitle9" to Triple("Знаток частиц", "Yuklama bilimdoni", "Particle Sage"),
        "lvlTitle10" to Triple("Хранитель кокоро", "Kokoro posboni", "Heart of Kokoro"),
        "lvlTitle11" to Triple("Восхождение к Фудзи", "Fudzi sari yo‘l", "Mount Fuji Climber"),
        "lvlTitle12" to Triple("Свет вершины", "Cho‘qqi nuri", "Summit Light"),

        "achFirstLesson" to Triple("Первый урок", "Birinchi dars", "First Lesson"),
        "achFirstLessonDesc" to Triple("Завершите 1 урок курса N5", "N5 kursida 1 ta darsni tugating", "Complete 1 N5 lesson"),
        "achWords10" to Triple("Первые 10 слов", "Ilk 10 ta so‘z", "First 10 Words"),
        "achWords10Desc" to Triple("Повторите 10 разных слов", "10 ta turli so‘zni takrorlang", "Review 10 distinct words"),
        "achWords50" to Triple("50 слов N5", "50 ta N5 so‘zi", "50 N5 Words"),
        "achWords50Desc" to Triple("Повторите 50 разных слов", "50 ta turli so‘zni takrorlang", "Review 50 distinct words"),
        "achStreak3" to Triple("Серия 3 дня", "3 kunlik seriya", "3-Day Streak"),
        "achStreak3Desc" to Triple("Занимайтесь 3 дня подряд", "Ketma-ket 3 kun shug‘ullaning", "Study 3 days in a row"),
        "achStreak7" to Triple("Неделя в ритме", "7 kunlik seriya", "7-Day Streak"),
        "achStreak7Desc" to Triple("Занимайтесь 7 дней подряд", "Ketma-ket 7 kun shug‘ullaning", "Study 7 days in a row"),
        "achStreak30" to Triple("Месяц пути", "30 kunlik seriya", "30-Day Streak"),
        "achStreak30Desc" to Triple("Занимайтесь 30 дней подряд", "Ketma-ket 30 kun shug‘ullaning", "Study 30 days in a row"),
        "achFirstReview" to Triple("Первое повторение", "Birinchi takrorlash", "First Review"),
        "achFirstReviewDesc" to Triple("Оцените первую карточку", "Birinchi kartochkani baholang", "Grade your first flashcard"),
        "achFirstExam" to Triple("Первый пробный тест", "Birinchi sinov testi", "First Mock Exam"),
        "achFirstExamDesc" to Triple("Завершите пробный JLPT N5", "Sinov JLPT N5 ni yakunlang", "Complete a Mock JLPT N5"),
        "achAllLessons" to Triple("Весь маршрут N5", "To‘liq N5 yo‘li", "All N5 Lessons"),
        "achAllLessonsDesc" to Triple("Пройдите все 10 уроков курса", "Barcha 10 ta darsni tugating", "Finish all 10 course lessons"),

        "charmTorii" to Triple("Тории", "Torii", "Torii"),
        "charmStreak" to Triple("Солнце 7д", "Quyosh 7k", "Sun 7d"),
        "charmFuji" to Triple("Фудзи", "Fudzi", "Fuji"),

        // Immersive Lesson sections & Journey
        "journeyTag" to Triple("Маршрут по Японии · N5", "Yaponiya bo‘ylab yo‘l · N5", "Japan Journey · N5"),
        "checkpointGate" to Triple("Врата начала", "Boshlanish darvozasi", "Starting Gate"),
        "checkpointMid" to Triple("Сад сакуры · Экватор курса", "Sakura bog‘i · Kurs o‘rtasi", "Sakura Garden · Halfway"),
        "checkpointFuji" to Triple("Вершина Фудзи · Финал N5", "Fudzi cho‘qqisi · N5 marrasi", "Mount Fuji · N5 Finale"),
        "secIntro" to Triple("Введение", "Kirish", "Intro"),
        "secVocab" to Triple("Словарь", "Lug‘at", "Vocab"),
        "secGrammar" to Triple("Грамматика", "Grammatika", "Grammar"),
        "secExamples" to Triple("Примеры", "Misollar", "Examples"),
        "secCheck" to Triple("Проверка", "Tekshiruv", "Check"),
        "secPractice" to Triple("Практика", "Mashq", "Practice"),
        "secSummary" to Triple("Итог", "Yakun", "Summary"),
        "tapWordHint" to Triple("Нажмите на слово для деталей", "Tafsilot uchun so‘zni bosing", "Tap a word to inspect"),

        // Review 2.0 & Practice 2.0
        "shuffle" to Triple("Перемешать", "Aralashtirish", "Shuffle"),
        "retryMistakes" to Triple("Повторить ошибки", "Xatolarni takrorlash", "Retry mistakes"),
        "sessionSummary" to Triple("Итог сессии", "Sessiya yakuni", "Session summary"),
        "cardsReviewed" to Triple("Карточек", "Kartalar", "Cards"),
        "hardWords" to Triple("Сложные слова", "Qiyin so‘zlar", "Tricky words"),
        "remaining" to Triple("Осталось", "Qoldi", "Left"),
        "combo" to Triple("Серия", "Kombo", "Combo"),
        "explanation" to Triple("Пояснение", "Izoh", "Explanation"),
        "showTranscript" to Triple("Показать текст", "Matnni ko‘rsatish", "Show transcript"),
        "hideTranscript" to Triple("Скрыть текст", "Matnni yashirish", "Hide transcript"),
        "speed" to Triple("Скорость", "Tezlik", "Speed"),
        "play" to Triple("Слушать", "Tinglash", "Play"),
        "pause" to Triple("Пауза", "Pauza", "Pause"),
        "replay" to Triple("Повтор", "Qayta", "Replay"),
        "examRestored" to Triple("Незавершённая попытка восстановлена", "Tugallanmagan urinish tiklandi", "Unfinished attempt restored"),
        "examHistory" to Triple("Прошлые попытки", "Oldingi urinishlar", "Past attempts")
    )

    fun get(key: String, locale: KokoroLocale): String {
        val entry = map[key] ?: return key
        return when (locale) {
            KokoroLocale.RU -> entry.first
            KokoroLocale.UZ -> entry.second
            KokoroLocale.EN -> entry.third
        }
    }
}
