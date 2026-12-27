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
 * Complete KOKORO 4.7 AWAKENING localization catalog (RU / UZ / EN).
 * - Preserves all canonical KOKORO-UI-STRINGS.txt entries.
 * - Resolves every missing 4.6 key and removes unsafe raw-key fallback.
 * - Provides grammatical RU/UZ/EN pluralization helpers.
 */
object KokoroStrings {
    private val map: Map<String, Triple<String, String, String>> = mapOf(
        // --- Core Navigation & Chrome ---
        "home" to Triple("Главная", "Bosh sahifa", "Home"),
        "courses" to Triple("Уроки", "Darslar", "Lessons"),
        "words" to Triple("Словарь", "Lug‘at", "Vocabulary"),
        "review" to Triple("Повторение", "Takrorlash", "Review"),
        "practice" to Triple("Практика", "Mashq", "Practice"),
        "quiz" to Triple("Тест", "Test", "Quiz"),
        "progress" to Triple("Прогресс", "Natijalar", "Progress"),
        "more" to Triple("Ещё", "Yana", "More"),
        "settings" to Triple("Настройки", "Sozlamalar", "Settings"),
        "grammarStudio" to Triple("Грамматика", "Grammatika", "Grammar"),
        "studyPlan" to Triple("План дня", "Kun rejasi", "Study Plan"),
        "collections" to Triple("Мои списки", "Ro‘yxatlarim", "My Lists"),
        "jlptCenter" to Triple("Центр JLPT N5", "JLPT N5 markazi", "JLPT N5 Center"),
        "offline" to Triple("Без интернета", "Internet yo‘q", "Offline"),
        "demo" to Triple("Локальный режим", "Mahalliy rejim", "Local mode"),
        "tag" to Triple("Японский язык", "Yapon tili", "Japanese"),
        "search" to Triple("Поиск по урокам и словам", "Dars va so‘zlarni qidirish", "Search lessons and words"),
        "searchPlaceholder" to Triple("Ищите слово, кану, кандзи или правило…", "So‘z, kana, kanji yoki qoida qidiring…", "Search word, kana, kanji, or grammar…"),
        "dark" to Triple("Night Indigo", "Night Indigo", "Night Indigo"),
        "light" to Triple("Washi Light", "Washi Light", "Washi Light"),
        "theme" to Triple("Тема оформления", "Mavzu", "Theme"),
        "lang" to Triple("Язык", "Til", "Language"),
        "language" to Triple("Язык интерфейса", "Interfeys tili", "Interface language"),
        "hide" to Triple("Скрыть", "Yashirish", "Hide"),
        "show" to Triple("Показать", "Ko‘rsatish", "Show"),
        "close" to Triple("Закрыть", "Yopish", "Close"),
        "cancel" to Triple("Отмена", "Bekor qilish", "Cancel"),
        "save" to Triple("Сохранить", "Saqlash", "Save"),
        "delete" to Triple("Удалить", "O‘chirish", "Delete"),
        "backNav" to Triple("Назад", "Orqaga", "Back"),
        "prev" to Triple("Назад", "Oldingi", "Previous"),
        "next" to Triple("Дальше", "Keyingi", "Next"),

        // --- Companions ---
        "friends" to Triple("Моя спутница", "Hamrohim", "My companion"),
        "friend" to Triple("Спутница", "Hamroh", "Companion"),
        "friendSub" to Triple("Выберите спутницу, которая поддерживает вас по пути N5.", "N5 yo‘lida sizni qo‘llaydigan hamrohni tanlang.", "Choose the companion who cheers you on along N5."),
        "sakura" to Triple("Сакура", "Sakura", "Sakura"),
        "aoi" to Triple("Аой", "Aoi", "Aoi"),
        "yuzu" to Triple("Юдзу", "Yuzu", "Yuzu"),
        "sakuraRole" to Triple("Мягкая поддержка", "Mayin ko‘mak", "Warm support"),
        "aoiRole" to Triple("Чёткая система", "Aniq tizim", "Structured pace"),
        "yuzuRole" to Triple("Бодрый ритм", "Quvnoq sur’at", "Upbeat energy"),
        "art" to Triple("Оригинальные иллюстрации KOKORO", "Asl KOKORO illyustratsiyalari", "Original KOKORO artwork"),
        "tapCompanionHint" to Triple("Нажми на спутницу", "Hamrohni bosing", "Tap companion"),
        "plain" to Triple("Без значка", "Belgisisiz", "No pin"),
        "star" to Triple("Звезда", "Yulduz", "Star"),
        "moon" to Triple("Луна", "Oy", "Moon"),
        "pins" to Triple("Значки спутницы", "Hamroh belgilari", "Companion pins"),
        "unlock" to Triple("Открываются за завершённые уроки", "Tugallangan darslar uchun ochiladi", "Unlocked by completing lessons"),
        "charmTorii" to Triple("Тории", "Torii", "Torii"),
        "charmStreak" to Triple("Солнце 7д", "Quyosh 7k", "Sun 7d"),
        "charmFuji" to Triple("Фудзи", "Fudzi", "Fuji"),

        // --- Course & Home ---
        "load" to Triple("Загружаем уроки…", "Darslar yuklanmoqda…", "Loading lessons…"),
        "error" to Triple("Не удалось загрузить курс", "Kurs yuklanmadi", "Could not load the course"),
        "empty" to Triple("Уроков пока нет", "Hozircha darslar yo‘q", "No lessons yet"),
        "retry" to Triple("Попробовать снова", "Qayta urinish", "Try again"),
        "none" to Triple("Ничего не найдено", "Hech narsa topilmadi", "No results"),
        "start" to Triple("Начать урок", "Darsni boshlash", "Start lesson"),
        "startLesson" to Triple("Начать урок", "Darsni boshlash", "Start lesson"),
        "continueLesson" to Triple("Продолжить урок", "Darsni davom ettirish", "Continue lesson"),
        "openCourse" to Triple("Открыть курс", "Kursni ochish", "Open course"),
        "resume" to Triple("Продолжить", "Davom etish", "Continue"),
        "repeat" to Triple("Пройти ещё раз", "Yana o‘tish", "Start again"),
        "lesson" to Triple("Урок", "Dars", "Lesson"),
        "allLessons" to Triple("Все уроки", "Barcha darslar", "All lessons"),
        "course" to Triple("Основы японского", "Yapon tili asoslari", "Japanese basics"),
        "courseName" to Triple("Основы японского · N5", "Yapon tili asoslari · N5", "Japanese Basics · N5"),
        "welcome" to Triple("Начнём изучать японский?", "Yapon tilini boshlaymizmi?", "Ready to learn Japanese?"),
        "welcomeSub" to Triple("Спокойный маршрут N5 с живыми примерами, карточками и озвучкой.", "Jonli misollar, kartochkalar va audio bilan sokin N5 yo‘li.", "A calm N5 journey with real examples, flashcards, and voice clips."),
        "back" to Triple("Продолжим изучать японский?", "Yapon tilini davom ettiramizmi?", "Ready for more Japanese?"),
        "welcomeBackSub" to Triple("Всё на месте — продолжим с текущей станции в удобном темпе.", "Hammasi tayyor — joriy bekatdan qulay sur’atda davom etamiz.", "Everything is ready — pick up right where you left off."),
        "morning" to Triple("Утро", "Tong", "Morning"),
        "day" to Triple("День", "Kun", "Day"),
        "evening" to Triple("Вечер", "Kech", "Evening"),
        "night" to Triple("Ночь", "Tun", "Night"),

        // --- Daily Goals ---
        "goals" to Triple("Цели на сегодня", "Bugungi maqsadlar", "Today’s goals"),
        "dailyGoals" to Triple("Цели на сегодня", "Bugungi maqsadlar", "Today’s goals"),
        "goal1" to Triple("Пройти упражнение", "Mashqni bajarish", "Finish an exercise"),
        "goal2" to Triple("Сдать тест", "Testdan o‘tish", "Pass a quiz"),
        "goal3" to Triple("Повторить слова", "So‘zlarni takrorlash", "Review vocabulary"),
        "goal4" to Triple("Завершить урок", "Darsni tugatish", "Finish a lesson"),
        "goalExercise" to Triple("Пройти упражнение", "Mashqni bajarish", "Finish an exercise"),
        "goalQuiz" to Triple("Сдать тест", "Testdan o‘tish", "Pass a quiz"),
        "goalReview" to Triple("Повторить слова", "So‘zlarni takrorlash", "Review vocabulary"),
        "goalLesson" to Triple("Завершить урок", "Darsni tugatish", "Finish a lesson"),
        "quick" to Triple("Быстрая практика", "Tezkor mashq", "Quick practice"),
        "quickPractice" to Triple("Быстрая практика", "Tezkor mashq", "Quick practice"),

        // --- Lesson, Practice & Quiz ---
        "grammar" to Triple("Грамматика", "Grammatika", "Grammar"),
        "examples" to Triple("Примеры", "Misollar", "Examples"),
        "exercise" to Triple("Упражнение", "Mashq", "Exercise"),
        "startPractice" to Triple("К практике", "Mashqqa o‘tish", "Start practice"),
        "translate" to Triple("Выберите перевод", "Tarjimani tanlang", "Choose the translation"),
        "pick" to Triple("Выберите ответ", "Javobni tanlang", "Choose an answer"),
        "chooseAnswer" to Triple("Выберите верный ответ", "To‘g‘ri javobni tanlang", "Choose the correct answer"),
        "right" to Triple("Верно!", "To‘g‘ri!", "Correct!"),
        "correct" to Triple("Верно!", "To‘g‘ri!", "Correct!"),
        "wrong" to Triple("Пока неверно. Попробуйте ещё раз.", "Xato. Yana urinib ko‘ring.", "Incorrect. Try again."),
        "tryAgain" to Triple("Попробуйте ещё раз", "Yana urinib ko‘ring", "Try again"),
        "miss" to Triple("Неверно", "Noto‘g‘ri", "Incorrect"),
        "done" to Triple("Урок пройден!", "Dars tugadi!", "Lesson complete!"),
        "practiceDone" to Triple("Упражнение завершено!", "Mashq yakunlandi!", "Practice complete!"),
        "quizDone" to Triple("Тест пройден!", "Test yakunlandi!", "Quiz complete!"),
        "finished" to Triple("Повторение завершено", "Takrorlash tugadi", "Review complete"),
        "completed" to Triple("Пройдено уроков", "Tugallangan darslar", "Lessons completed"),
        "known" to Triple("Слов повторено", "Takrorlangan so‘zlar", "Words reviewed"),
        "answers" to Triple("Верных ответов", "To‘g‘ri javoblar", "Correct answers"),
        "reviewStart" to Triple("Повторить слова", "Takrorlash", "Review words"),
        "reviewInfo" to Triple("Слова урока", "Dars so‘zlari", "Lesson vocabulary"),
        "read" to Triple("Читать урок", "Darsni o‘qish", "Read lesson"),
        "newLesson" to Triple("Следующий урок", "Keyingi dars", "Next lesson"),
        "rule" to Triple(
            "Для завершения ответьте верно на все вопросы упражнения и теста.",
            "Darsni tugatish uchun mashq va testdagi barcha savollarga to‘g‘ri javob bering.",
            "Answer every exercise and quiz question correctly to finish."
        ),
        "chapterCheck" to Triple("Проверьте себя", "O‘zingizni sinang", "Check yourself"),
        "explanation" to Triple("Пояснение", "Izoh", "Explanation"),
        "combo" to Triple("Серия", "Kombo", "Combo"),
        "remaining" to Triple("Осталось", "Qoldi", "Left"),
        "journeyTag" to Triple("Маршрут по Японии · N5", "Yaponiya bo‘ylab yo‘l · N5", "Japan Journey · N5"),
        "checkpointGate" to Triple("Врата начала · Уроки 1–5", "Boshlanish darvozasi · 1–5 darslar", "Starting Gate · Lessons 1–5"),
        "checkpointMid" to Triple("Сад сакуры · Уроки 6–10", "Sakura bog‘i · 6–10 darslar", "Sakura Garden · Lessons 6–10"),
        "checkpointKyoto" to Triple("Мост Киото · Уроки 11–15", "Kioto ko‘prigi · 11–15 darslar", "Kyoto Bridge · Lessons 11–15"),
        "checkpointTemple" to Triple("Осенний храм · Уроки 16–20", "Kuz ibodatxonasi · 16–20 darslar", "Autumn Temple · Lessons 16–20"),
        "checkpointFuji" to Triple("Вершина Фудзи · Финал N5", "Fudzi cho‘qqisi · N5 marrasi", "Mount Fuji · N5 Finale"),
        "secIntro" to Triple("Введение", "Kirish", "Intro"),
        "secVocab" to Triple("Словарь", "Lug‘at", "Vocab"),
        "secGrammar" to Triple("Грамматика", "Grammatika", "Grammar"),
        "secExamples" to Triple("Примеры", "Misollar", "Examples"),
        "secCheck" to Triple("Проверка", "Tekshiruv", "Check"),
        "secPractice" to Triple("Практика", "Mashq", "Practice"),
        "secSummary" to Triple("Итог", "Yakun", "Summary"),
        "tapWordHint" to Triple("Нажмите на слово для деталей", "Tafsilot uchun so‘zni bosing", "Tap a word to inspect"),

        // --- Review & Intelligent SRS ---
        "due" to Triple("К повторению", "Takrorlash kerak", "Due now"),
        "dueNow" to Triple("К повторению", "Takrorlash kerak", "Due now"),
        "allCaughtUp" to Triple("Очередь на сегодня разобрана! Можно включить свободную практику или повторить сложные слова.", "Bugungi navbat tugadi! Erkin mashq yoki qiyin so‘zlarni takrorlashingiz mumkin.", "You’re all caught up for now! Switch to free practice or drill difficult words."),
        "free" to Triple("Без расписания", "Jadvalsiz", "Free practice"),
        "schedule" to Triple("По расписанию", "Jadval bo‘yicha", "Scheduled"),
        "later" to Triple("Следующее повторение", "Keyingi takrorlash", "Next review"),
        "nextDue" to Triple("Следующая карточка", "Keyingi karta", "Next card due"),
        "reverse" to Triple("Перевод → 日本語", "Tarjima → 日本語", "Translation → 日本語"),
        "forward" to Triple("日本語 → перевод", "日本語 → tarjima", "日本語 → translation"),
        "choice" to Triple("Выбор", "Tanlash", "Choice"),
        "type" to Triple("Ввод", "Yozish", "Type"),
        "self" to Triple("Самопроверка", "O‘zini tekshirish", "Self-check"),
        "selfCheck" to Triple("Самопроверка", "O‘zini tekshirish", "Self-check"),
        "flip" to Triple("Показать ответ", "Javobni ko‘rsatish", "Reveal answer"),
        "showAnswer" to Triple("Показать ответ", "Javobni ko‘rsatish", "Show answer"),
        "check" to Triple("Проверить", "Tekshirish", "Check"),
        "answer" to Triple("Ваш ответ", "Javobingiz", "Your answer"),
        "typePlaceholder" to Triple("Введите ответ…", "Javobni kiriting…", "Type your answer…"),
        "again" to Triple("Снова", "Yana", "Again"),
        "hard" to Triple("Трудно", "Qiyin", "Hard"),
        "good" to Triple("Хорошо", "Yaxshi", "Good"),
        "easy" to Triple("Легко", "Oson", "Easy"),
        "grade" to Triple("Как легко вспомнили?", "Eslash oson bo‘ldimi?", "How easy was it?"),
        "saved" to Triple("Закладки", "Saqlanganlar", "Bookmarks"),
        "all" to Triple("Все слова", "Barcha so‘zlar", "All words"),
        "history" to Triple("История повторений", "Takrorlash tarixi", "Review history"),
        "attempts" to Triple("Попытки", "Urinishlar", "Attempts"),
        "accuracy" to Triple("Точность", "Aniqlik", "Accuracy"),
        "errors" to Triple("Ошибки", "Xatolar", "Mistakes"),
        "noHistory" to Triple("Пока нет попыток", "Hali urinishlar yo‘q", "No attempts yet"),
        "shuffle" to Triple("Перемешать", "Aralashtirish", "Shuffle"),
        "retryMistakes" to Triple("Повторить ошибки", "Xatolarni takrorlash", "Retry mistakes"),
        "mistakesOnly" to Triple("Только ошибки", "Faqat xatolar", "Mistakes only"),
        "difficultOnly" to Triple("Сложные слова", "Qiyin so‘zlar", "Difficult words"),
        "sessionSummary" to Triple("Итог сессии", "Sessiya yakuni", "Session summary"),
        "cardsReviewed" to Triple("Карточек", "Kartalar", "Cards"),
        "hardWords" to Triple("Сложные слова", "Qiyin so‘zlar", "Difficult words"),
        "forecast7d" to Triple("Прогноз на 7 дней", "7 kunlik prognoz", "7-day forecast"),
        "retentionRate" to Triple("Удержание", "Esda qolish", "Retention"),
        "wordHistory" to Triple("История слова", "So‘z tarixi", "Word history"),
        "schedulerInfoTitle" to Triple("Планировщик повторений", "Takrorlash jadvali", "Review scheduler"),
        "srsNote" to Triple(
            "Локальный интервальный планировщик на базе SM-2 (честная локальная модель, не FSRS).",
            "SM-2 asosidagi mahalliy oraliqli takrorlash (FSRS emas).",
            "Local SM-2-inspired spaced-repetition scheduler (honest local model, not FSRS)."
        ),
        "srsExperimentalNote" to Triple(
            "Локальный интервальный планировщик на базе SM-2. Интервалы сохраняются на устройстве.",
            "SM-2 asosidagi mahalliy takrorlash jadvali. Oraliqlar qurilmada saqlanadi.",
            "Local SM-2-inspired scheduler. All intervals stay stored on device."
        ),

        // --- Smart Vocabulary ---
        "learnBatch" to Triple("Учить группой", "Guruhlab o‘rganish", "Study batch"),
        "associationMode" to Triple("Ассоциации", "Assotsiatsiyalar", "Associations"),
        "associationHint" to Triple("Подсказка для запоминания", "Eslab qolish maslahati", "Memory cue"),
        "difficultQueue" to Triple("Сложные", "Qiyinlar", "Difficult"),
        "noDifficultWords" to Triple("Сложных слов пока нет — они появятся автоматически при ошибках или оценках «Снова»/«Трудно».", "Hozircha qiyin so‘zlar yo‘q — xatolar yoki «Yana»/«Qiyin» baholaridan so‘ng avtomatik qo‘shiladi.", "No difficult words yet — they are automatically tracked from misses and Again/Hard ratings."),
        "partOfSpeech" to Triple("Часть речи", "So‘z turkumi", "Part of speech"),
        "category" to Triple("Тема", "Mavzu", "Category"),
        "exampleUsage" to Triple("Пример в контексте", "Kontekstda misol", "Example in context"),
        "batchComplete" to Triple("Группа слов пройдена!", "So‘zlar guruhi tugadi!", "Word batch complete!"),
        "masteryCheck" to Triple("Проверка знаний", "Bilim tekshiruvi", "Mastery check"),
        "addNote" to Triple("Личная заметка", "Shaxsiy eslatma", "Personal note"),
        "notePlaceholder" to Triple("Добавьте свою ассоциацию или пометку…", "O‘z eslatmangiz yoki assotsiatsiyangizni yozing…", "Add your own cue or study note…"),

        // --- Grammar Studio ---
        "grammarCatalog" to Triple("Каталог грамматики N5", "N5 grammatika katalogi", "N5 Grammar Catalog"),
        "grammarFavorites" to Triple("Избранное", "Sevimlilar", "Favorites"),
        "grammarMastered" to Triple("Освоено", "O‘zlashtirilgan", "Mastered"),
        "grammarStructure" to Triple("Конструкция", "Tuzilma", "Structure"),
        "commonMistake" to Triple("Частая ошибка", "Ko‘p uchraydigan xato", "Common mistake"),
        "practiceGrammar" to Triple("Тренировать правило", "Qoidani mashq qilish", "Practice pattern"),
        "drillFillBlank" to Triple("Вставьте пропуск", "Bo‘sh joyni to‘ldiring", "Fill in the blank"),
        "drillParticle" to Triple("Выберите частицу", "Yuklamani tanlang", "Choose the particle"),
        "drillBuilder" to Triple("Соберите фразу", "Gapni yig‘ing", "Build the sentence"),
        "drillTranslate" to Triple("Выберите перевод", "Tarjimani tanlang", "Translate sentence"),
        "clearSentence" to Triple("Сбросить порядок", "Tartibni tozalash", "Clear order"),
        "grammarMasteredBadge" to Triple("Правило освоено", "Qoida o‘zlashtirildi", "Pattern mastered"),
        "colorLegend" to Triple("Цвета: тема · объект · действие", "Ranglar: mavzu · to‘ldiruvchi · harakat", "Colors: topic · object · action"),

        // --- Reading & Settings ---
        "reading" to Triple("Чтение", "O‘qish", "Reading"),
        "showRomaji" to Triple("Ромадзи", "Romaji", "Romaji"),
        "romaji" to Triple("Ромадзи", "Romaji", "Romaji"),
        "showFurigana" to Triple("Фуригана", "Furigana", "Furigana"),
        "furigana" to Triple("Фуригана", "Furigana", "Furigana"),
        "kana" to Triple("Только кана", "Faqat kana", "Kana only"),
        "kanaOnly" to Triple("Только кана", "Faqat kana", "Kana only"),
        "kanji" to Triple("Кандзи и кана", "Kanji va kana", "Kanji and kana"),
        "motion" to Triple("Уменьшить движение", "Harakatni kamaytirish", "Reduce motion"),
        "reduceMotion" to Triple("Уменьшить анимации", "Animatsiyalarni kamaytirish", "Reduce motion"),
        "accent" to Triple("Цвет акцента", "Asosiy rang", "Accent color"),
        "target" to Triple("Карточек в день", "Kunlik kartalar", "Cards per day"),
        "dailyTarget" to Triple("Цель карточек в день", "Kunlik karta maqsadi", "Daily card target"),
        "limit" to Triple("Новых карт в день", "Kunlik yangi kartalar", "New cards per day"),
        "dailyNewLimit" to Triple("Новых карт в день", "Kunlik yangi kartalar", "New cards per day"),
        "reviewLimit" to Triple("Повторов в день", "Kunlik takrorlashlar", "Daily reviews"),
        "dailyReviewLimit" to Triple("Лимит повторов в день", "Kunlik takrorlash limiti", "Daily review limit"),
        "red" to Triple("Киноварь", "Qizil", "Vermilion"),
        "teal" to Triple("Бирюза", "Feruza", "Teal"),
        "gold" to Triple("Золото", "Oltin", "Gold"),
        "violet" to Triple("Глициния", "Binafsha", "Wisteria"),
        "local" to Triple(
            "Настройки, словари, заметки и прогресс хранятся локально на этом устройстве и работают без интернета.",
            "Sozlamalar, lug‘atlar, eslatmalar va natijalar ushbu qurilmada mahalliy saqlanadi va internetsiz ishlaydi.",
            "Settings, lists, notes, and progress stay stored locally on this device and work fully offline."
        ),
        "localModeTitle" to Triple("Автономное хранение", "Oflayn saqlash", "Offline storage"),
        "resetProgress" to Triple("Сбросить прогресс", "Natijalarni tozalash", "Reset progress"),
        "resetConfirm" to Triple(
            "Удалить весь локальный прогресс, опыт, достижения, закладки и историю повторений?",
            "Barcha mahalliy natija, XP, yutuq, saqlanganlar va takrorlash tarixi o‘chirilsinmi?",
            "Delete all local progress, XP, achievements, bookmarks, and review history?"
        ),

        // --- JLPT N5 Center & Exam ---
        "exam" to Triple("Пробный JLPT", "Sinov JLPT", "Mock JLPT"),
        "lexicon" to Triple("Лексика", "Lug‘at", "Vocabulary"),
        "sec_lexicon" to Triple("Лексика", "Lug‘at", "Vocabulary"),
        "sec_grammar" to Triple("Грамматика", "Grammatika", "Grammar"),
        "sec_reading" to Triple("Чтение", "O‘qish", "Reading"),
        "sec_listen" to Triple("Аудирование", "Tinglash", "Listening"),
        "unofficialBadge" to Triple("Неофициальный пробный тест", "Norasmiy sinov testi", "Unofficial practice test"),
        "examInfo" to Triple(
            "Тренировка KOKORO, не официальный экзамен. За каждый верный ответ — 1 балл. Пропуски дают 0. Таймер идёт даже при выходе из раздела.",
            "KOKORO mashqi, rasmiy imtihon emas. Har bir to‘g‘ri javob uchun 1 ball, javobsiz savolga 0. Bo‘limdan chiqsangiz ham vaqt davom etadi.",
            "KOKORO practice, not an official exam. Each correct answer earns one point. Skips earn zero. The clock keeps running if you leave."
        ),
        "examIntro" to Triple(
            "Неофициальная тренировка формата JLPT N5: лексика, грамматика, чтение и аудирование с офлайн-озвучкой Rin.",
            "JLPT N5 formatidagi norasmiy mashq: lug‘at, grammatika, o‘qish va oflayn Rin audio bilan tinglash.",
            "Unofficial JLPT N5 practice covering vocabulary, grammar, reading, and listening with offline Rin voice clips."
        ),
        "examStart" to Triple("Начать тест", "Testni boshlash", "Start test"),
        "startExam" to Triple("Начать тест", "Testni boshlash", "Start test"),
        "retakeExam" to Triple("Пройти снова", "Qayta topshirish", "Retake test"),
        "examDuration" to Triple("12 заданий · 10 минут", "12 ta savol · 10 daqiqa", "12 questions · 10 minutes"),
        "examPrev" to Triple("Назад", "Orqaga", "Previous"),
        "examCheck" to Triple("К сдаче", "Tekshirish", "Check answers"),
        "examSend" to Triple("Сдать тест", "Testni yakunlash", "Submit test"),
        "submitExam" to Triple("Сдать тест", "Testni yakunlash", "Submit test"),
        "examLeft" to Triple("Без ответа", "Javobsiz", "Unanswered"),
        "examDone" to Triple("Результат тренировки", "Mashq natijasi", "Practice result"),
        "examResultSub" to Triple("Разберите ошибки ниже и укрепите слабые разделы в практике.", "Quyida xatolarni ko‘rib chiqing va kuchsiz bo‘limlarni mustahkamlang.", "Review each explanation below and strengthen weaker sections."),
        "examTime" to Triple("Время вышло", "Vaqt tugadi", "Time is up"),
        "examRight" to Triple("Верный ответ", "To‘g‘ri javob", "Correct answer"),
        "examYours" to Triple("Ваш ответ", "Javobingiz", "Your answer"),
        "examRestored" to Triple("Незавершённая попытка восстановлена", "Tugallanmagan urinish tiklandi", "Unfinished attempt restored"),
        "examHistory" to Triple("Прошлые попытки", "Oldingi urinishlar", "Past attempts"),
        "examMockSets" to Triple("Полные пробные варианты", "To‘liq sinov variantlari", "Full mock tests"),
        "examTopicDrills" to Triple("Тесты по разделам", "Bo‘lim testlari", "Topic drills"),
        "examAnalytics" to Triple("Аналитика по разделам", "Bo‘limlar tahlili", "Section analytics"),
        "examRecommendation" to Triple("Рекомендация к повторению", "Takrorlash tavsiyasi", "Recommended focus"),
        "examMock1" to Triple("Вариант 1 · Базовый N5", "1-variant · Asosiy N5", "Mock 1 · Core N5"),
        "examMock2" to Triple("Вариант 2 · Глаголы и время", "2-variant · Fe’llar va vaqt", "Mock 2 · Verbs & Time"),
        "examMock3" to Triple("Вариант 3 · Город и диалоги", "3-variant · Shahar va suhbat", "Mock 3 · Daily Life"),

        // --- Writing Studio 2.0 ---
        "writing" to Triple("Письмо", "Yozuv", "Writing"),
        "trace" to Triple(
            "Ведите от точки по выделенной линии или выберите следующую черту кнопкой.",
            "Nuqtadan chiziq bo‘ylab yuring yoki tugma bilan keyingi chiziqni tanlang.",
            "Trace from the dot or choose the next stroke using the buttons."
        ),
        "stroke" to Triple("Черта", "Chiziq", "Stroke"),
        "clear" to Triple("Очистить", "Tozalash", "Clear"),
        "writingSuccess" to Triple("Черта пройдена!", "Chiziq to‘g‘ri!", "Stroke matched!"),
        "writingRetry" to Triple("Попробуйте провести ближе к направляющей линии.", "Yo‘naltiruvchi chiziqqa yaqinroq chizing.", "Try tracing closer to the guide."),
        "writingComplete" to Triple("Символ написан!", "Belgi yozildi!", "Character complete!"),
        "writingDemo" to Triple("Показать порядок", "Tartibni ko‘rsatish", "Play stroke order"),
        "writingHiragana" to Triple("Хирагана", "Hiragana", "Hiragana"),
        "writingKatakana" to Triple("Катакана", "Katakana", "Katakana"),
        "writingDakuten" to Triple("Дакутэн / Ёон", "Dakuten / Yoon", "Dakuten / Yoon"),
        "writingKanji" to Triple("Кандзи N5", "N5 Kanji", "N5 Kanji"),
        "writingTraceMode" to Triple("Обводка", "Chiziq bo‘ylab", "Trace"),
        "writingFreeMode" to Triple("Свободно", "Erkin", "Freehand"),
        "writingGuides" to Triple("Сетка", "To‘r", "Guides"),
        "writingMastered" to Triple("Освоено знаков", "O‘zlashtirilgan belgilar", "Characters mastered"),
        "writingNote" to Triple(
            "Геометрическая проверка траектории черт (не свободное OCR-распознавание почерка).",
            "Chiziqlar yo‘nalishini geometrik tekshirish (erkin OCR emas).",
            "Geometric stroke-path matching (not freeform handwriting OCR)."
        ),

        // --- Audio & Listening ---
        "listen" to Triple("Аудирование", "Tinglash", "Listening"),
        "draft" to Triple(
            "Синтез речи · ожидает проверки человеком",
            "Sintezlangan ovoz · inson tekshiruvi kutilmoqda",
            "Synthetic voice · pending human review"
        ),
        "transcript" to Triple("Текст и перевод", "Matn va tarjima", "Transcript and translation"),
        "line" to Triple("Фраза", "Ibora", "Phrase"),
        "audioNotice" to Triple(
            "20 офлайн-фраз · Rin · elevenlabs.io (некоммерческая демо-озвучка).",
            "20 ta oflayn ibora · Rin · elevenlabs.io (notijorat demo ovoz).",
            "20 offline clips · Rin · elevenlabs.io (noncommercial demo voice)."
        ),
        "audioLicenseNote" to Triple(
            "Озвучка Rin · elevenlabs.io (некоммерческая демо-лицензия; ожидает проверки носителем). Все 20 клипов доступны офлайн.",
            "Rin ovozi · elevenlabs.io (notijorat demo litsenziyasi; ona tili tekshiruvi kutilmoqda). Barcha 20 klip oflayn ishlaydi.",
            "Rin voice · elevenlabs.io (noncommercial demo license; pending native review). All 20 clips work offline."
        ),
        "showTranscript" to Triple("Показать текст", "Matnni ko‘rsatish", "Show transcript"),
        "hideTranscript" to Triple("Скрыть текст", "Matnni yashirish", "Hide transcript"),
        "speed" to Triple("Скорость", "Tezlik", "Speed"),
        "play" to Triple("Слушать", "Tinglash", "Play"),
        "pause" to Triple("Пауза", "Pauza", "Pause"),
        "replay" to Triple("Повтор", "Qayta", "Replay"),

        // --- Deferred Modules ---
        "speak" to Triple("Речь", "Nutq", "Speaking"),
        "tutor" to Triple("ИИ-сенсей", "AI ustoz", "AI tutor"),
        "cloud" to Triple("Учётная запись", "Hisob", "Account"),
        "deferredBadge" to Triple("Позже", "Keyinroq", "Later"),
        "localFeature" to Triple(
            "Эта функция отложена для следующих этапов. Сейчас все основные учебные модули работают офлайн.",
            "Bu funksiya keyingi bosqichga qoldirilgan. Hozir asosiy o‘quv bo‘limlari oflayn ishlaydi.",
            "This feature is planned for a later stage. Core study modules work fully offline now."
        ),
        "unavailable" to Triple(
            "Модель недоступна. Проверьте запуск API.",
            "Model mavjud emas. API ishini tekshiring.",
            "Model unavailable. Check the API."
        ),
        "unsupported" to Triple(
            "Распознавание речи пока не подключено. Слушайте и повторяйте фразы вслух.",
            "Nutqni aniqlash hali ulanmagan. Tinglang va iboralarni ovoz chiqarib takrorlang.",
            "Speech recognition is not connected yet. Listen and repeat phrases aloud."
        ),
        "deferredSpeakInfo" to Triple(
            "Практика речи и распознавание микрофона оставлены для следующего этапа. Сейчас доступны уроки, грамматика, озвучка Rin, повторение, письмо и центр JLPT N5.",
            "Nutq mashqi keyingi bosqichga qoldirilgan. Hozir darslar, grammatika, Rin audio, takrorlash, yozuv va JLPT N5 markazi to‘liq ishlaydi.",
            "Speaking recognition is planned for a later stage. Lessons, Grammar Studio, Rin audio, Review, Writing 2.0, and JLPT N5 Center are ready now."
        ),
        "deferredTutorInfo" to Triple(
            "ИИ-сенсей намеренно не подключён в этой офлайн-версии. Локальные спутницы Сакура, Аой и Юдзу поддерживают вас прямо на устройстве.",
            "AI ustoz ushbu oflayn versiyada ataylab ulanmagan. Sakura, Aoi va Yuzu hamrohlari qurilmada oflayn ishlaydi.",
            "AI tutor stays offline-disabled in this release. Local companions Sakura, Aoi, and Yuzu react right on your device."
        ),
        "deferredCloudInfo" to Triple(
            "Облачная синхронизация отложена. Вы можете делать локальный экспорт и восстановление резервной копии в разделе «Мои списки».",
            "Bulutli sinxronizatsiya keyinga qoldirilgan. «Ro‘yxatlarim» bo‘limida mahalliy zaxira nusxa yaratishingiz va tiklashingiz mumkin.",
            "Cloud sync is deferred. You can export and restore local backups anytime from My Lists."
        ),

        // --- Gamification: Levels, XP, Streak, Achievements ---
        "level" to Triple("Уровень", "Daraja", "Level"),
        "levelNote" to Triple(
            "Уровень пути KOKORO (не официальная квалификация JLPT).",
            "KOKORO yo‘l darajasi (rasmiy JLPT darajasi emas).",
            "KOKORO journey level (separate from official JLPT grades)."
        ),
        "rewardNote" to Triple(
            "Опыт и достижения начисляются только за реальные выполненные задания и повторения.",
            "Tajriba va yutuqlar faqat bajarilgan haqiqiy mashqlar va takrorlashlar uchun beriladi.",
            "XP and achievements are earned strictly from real completed tasks and reviews."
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
        "achAllLessonsDesc" to Triple("Пройдите все уроки курса N5", "Kursning barcha darslarini tugating", "Finish all N5 course lessons"),
        "achGrammar10" to Triple("Мастер правил", "Qoida ustasi", "Grammar Builder"),
        "achGrammar10Desc" to Triple("Освойте 10 правил грамматики", "10 ta grammatika qoidasini o‘zlashtiring", "Master 10 grammar patterns"),

        // --- Personal Study System & Reminders ---
        "planQuick5" to Triple("Быстро · 5 мин", "Tez · 5 daq", "Quick · 5 min"),
        "planStandard15" to Triple("Стандарт · 15 мин", "Standart · 15 daq", "Standard · 15 min"),
        "planIntensive30" to Triple("Интенсив · 30 мин", "Intensiv · 30 daq", "Intensive · 30 min"),
        "planReviewOnly" to Triple("Только повторение", "Faqat takrorlash", "Review only"),
        "planDifficultOnly" to Triple("Только сложные", "Faqat qiyin so‘zlar", "Difficult only"),
        "studyPlanSub" to Triple("Адаптивный план строится из вашего текущего урока, очереди повторения и сложных слов.", "Moslashuvchan reja joriy dars, takrorlash navbati va qiyin so‘zlar asosida tuziladi.", "Built dynamically from your current lesson, due queue, and difficult words."),
        "remindersTitle" to Triple("Напоминание об учёбе", "O‘qish eslatmasi", "Study reminder"),
        "remindersDesc" to Triple("Мягкое локальное уведомление раз в день без рекламы и навязчивости.", "Kuniga bir marta sokin mahalliy bildirishnoma.", "A gentle once-a-day local notification on this device."),
        "reminderTime" to Triple("Время напоминания", "Eslatma vaqti", "Reminder time"),
        "reminderPermissionNeeded" to Triple("Разрешите уведомления в системе, чтобы получать напоминания.", "Eslatmalar uchun tizimda bildirishnomalarga ruxsat bering.", "Allow notifications in system settings to receive reminders."),
        "reminderNotificationTitle" to Triple("Время для KOKORO", "KOKORO vaqti", "Time for KOKORO"),
        "reminderNotificationBody" to Triple("Пять спокойных минут японского поддержат вашу серию.", "Besh daqiqalik sokin mashq seriyangizni saqlab qoladi.", "Five calm minutes of Japanese keeps your rhythm alive."),

        // --- Personal Collections & Backup ---
        "personalDecks" to Triple("Личные колоды", "Shaxsiy to‘plamlar", "Custom decks"),
        "createDeck" to Triple("Новая колода", "Yangi to‘plam", "New deck"),
        "deckName" to Triple("Название колоды", "To‘plam nomi", "Deck name"),
        "addCustomWord" to Triple("Добавить слово", "So‘z qo‘shish", "Add word"),
        "exportCsv" to Triple("Экспорт CSV", "CSV eksport", "Export CSV"),
        "importCsv" to Triple("Импорт CSV", "CSV import", "Import CSV"),
        "exportBackup" to Triple("Резервная копия JSON", "JSON zaxira nusxa", "Export JSON backup"),
        "importBackup" to Triple("Восстановить JSON", "JSON tiklash", "Restore JSON backup"),
        "backupRestoreConfirm" to Triple(
            "Восстановление заменит текущий локальный прогресс данными из выбранного файла. Продолжить?",
            "Tiklash joriy mahalliy natijalarni tanlangan fayldagi ma’lumotlar bilan almashtiradi. Davom etasizmi?",
            "Restoring will replace your current local progress with the selected backup file. Continue?"
        ),
        "backupSuccess" to Triple("Операция выполнена успешно.", "Amal muvaffaqiyatli bajarildi.", "Operation completed successfully."),
        "backupInvalid" to Triple("Файл повреждён или имеет неверный формат.", "Fayl buzilgan yoki noto‘g‘ri formatda.", "File is corrupted or has an invalid format."),
        "favoritesWords" to Triple("Избранные слова", "Sevimli so‘zlar", "Favorite words"),
        "favoritesGrammar" to Triple("Избранная грамматика", "Sevimli grammatika", "Favorite grammar"),
        "myNotes" to Triple("Мои заметки", "Eslatmalarim", "My notes"),
        "noDecksYet" to Triple("Создайте свою колоду или импортируйте слова из CSV.", "O‘z to‘plamingizni yarating yoki CSV dan so‘zlar yuklang.", "Create your own deck or import words from CSV."),

        // --- KOKORO 4.7 Screen & Studio Keys (RU / UZ / EN) ---
        "demoNotice" to Triple(
            "Локальный автономный режим: весь прогресс, заметки и колоды хранятся на этом устройстве. Облачная синхронизация, аккаунт и ИИ-сенсей запланированы на следующий этап.",
            "Mahalliy oflayn rejim: barcha natijalar, eslatmalar va to‘plamlar shu qurilmada saqlanadi. Bulut sinxronizatsiyasi, hisob va AI-sensey keyingi bosqichga rejalashtirilgan.",
            "Local offline mode: all progress, notes, and decks are stored on this device. Cloud sync, accounts, and AI Sensei are planned for a future phase."
        ),
        "personalNotes" to Triple("Личные заметки", "Shaxsiy eslatmalar", "Personal notes"),
        "addNotePlaceholder" to Triple("Добавьте свою подсказку или ассоциацию…", "O‘z eslatmangiz yoki assotsiatsiyangizni yozing…", "Add your own note or mnemonic…"),
        "saveNote" to Triple("Сохранить заметку", "Eslatmani saqlash", "Save note"),
        "noSearchResults" to Triple("Ничего не найдено по запросу.", "So‘rov bo‘yicha hech narsa topilmadi.", "No matching results found."),

        // Smart Vocabulary & Batch Quiz
        "allWordsTab" to Triple("Все слова", "Barcha so‘zlar", "All words"),
        "studyBatchTab" to Triple("Учебный набор", "Mashq to‘plami", "Study batch"),
        "difficultTag" to Triple("Сложное", "Qiyin", "Difficult"),
        "startBatchQuiz" to Triple("Мини-квиз по набору", "To‘plam bo‘yicha mini-test", "Start batch quiz"),
        "batchQuizChoice" to Triple("Выбор", "Tanlash", "Choice"),
        "batchQuizType" to Triple("Ввод", "Yozish", "Type"),
        "batchQuizSelf" to Triple("Самопроверка", "O‘z-o‘zini tekshirish", "Self-check"),
        "forwardDir" to Triple("JP → Перевод", "JP → Tarjima", "JP → Meaning"),
        "reverseDir" to Triple("Перевод → JP", "Tarjima → JP", "Meaning → JP"),
        "typeAnswerPlaceholder" to Triple("Введите ответ…", "Javobni kiriting…", "Type your answer…"),
        "checkAnswer" to Triple("Проверить ответ", "Javobni tekshirish", "Check answer"),
        "batchQuizDone" to Triple("Набор пройден!", "To‘plam yakunlandi!", "Batch complete!"),

        // Grammar Studio
        "grammarStudioSub" to Triple(
            "Структуры, частые ошибки и быстрые мини-упражнения по всем 25 урокам N5.",
            "Barcha 25 ta N5 darsi bo‘yicha qoidalar, keng tarqalgan xatolar va tezkor mashqlar.",
            "Formulas, common mistakes, and quick drills across all 25 N5 lessons."
        ),
        "searchGrammarPlaceholder" to Triple("Поиск по шаблону или правилу…", "Qoida yoki shablon bo‘yicha qidirish…", "Search grammar pattern or rule…"),
        "grammarDrillTitle" to Triple("Быстрое закрепление", "Tezkor mustahkamlash", "Quick drill"),
        "markGrammarMastered" to Triple("Отметить освоенным", "O‘zlashtirilgan deb belgilash", "Mark mastered"),

        // Writing Studio 2.0
        "writingCatHiragana" to Triple("Хирагана", "Xiragana", "Hiragana"),
        "writingCatKatakana" to Triple("Катакана", "Katakana", "Katakana"),
        "writingCatDakuten" to Triple("Дакутэн / Ёон", "Dakuten / Yoon", "Dakuten / Yoon"),
        "writingCatKanji" to Triple("Кандзи N5", "N5 Kanji", "N5 Kanji"),
        "writingTotalMastered" to Triple("Освоено знаков", "O‘zlashtirilgan belgilar", "Characters mastered"),
        "writingModeTrace" to Triple("По контуру", "Kontur bo‘ylab", "Trace"),
        "writingModeFreehand" to Triple("Свободно", "Erkin yozuv", "Freehand"),
        "writingToggleGuides" to Triple("Подсказки", "Yo‘riqnoma", "Guides"),
        "writingMasteredShort" to Triple("освоено", "o‘zlashtirildi", "mastered"),

        // JLPT N5 Practice Center
        "examFullMocksTitle" to Triple("Полные пробные тесты N5", "To‘liq N5 sinov testlari", "Full N5 Mock Exams"),
        "examTopicDrillsTitle" to Triple("Тренировка по разделам", "Bo‘limlar bo‘yicha mashq", "Topic Drills"),
        "examDrillLexicon" to Triple("Блиц: лексика N5", "Blits: N5 lug‘at", "Drill: N5 Vocabulary"),
        "examDrillGrammar" to Triple("Блиц: грамматика N5", "Blits: N5 grammatika", "Drill: N5 Grammar"),
        "examDrillReading" to Triple("Блиц: чтение N5", "Blits: N5 o‘qish", "Drill: N5 Reading"),
        "examDrillListen" to Triple("Блиц: аудирование N5", "Blits: N5 tinglash", "Drill: N5 Listening"),
        "examWeakAreaTitle" to Triple("Что подтянуть в первую очередь", "Avvalo nimani mustahkamlash kerak", "Priority focus area"),
        "jlptMiniDrillLabel" to Triple("Блиц N5", "N5 mashq", "N5 drill"),
        "minShort" to Triple("мин", "daq", "min"),

        // SRS Review 3.0 & Analytics
        "reviewFilterAll" to Triple("Все к повтору", "Barchasi", "All due"),
        "reviewFilterDifficult" to Triple("Сложные", "Qiyin so‘zlar", "Difficult"),
        "reviewFilterMistakes" to Triple("Недавние ошибки", "So‘nggi xatolar", "Recent mistakes"),
        "reviewForecastTitle" to Triple("Прогноз на 7 дней и удержание", "7 kunlik prognoz va eslab qolish", "7-day forecast & retention"),
        "dueToday" to Triple("На сегодня", "Bugun", "Due today"),
        "masteredCards" to Triple("Закреплено", "Mustahkamlangan", "Mastered"),
        "todayShort" to Triple("Сег", "Bug", "Now"),
        "reviewWordHistory" to Triple("История повторения", "Takrorlash tarixi", "Review history"),
        "srsReps" to Triple("Повторов", "Takror", "Reps"),
        "srsEase" to Triple("Лёгкость", "Osonlik", "Ease"),
        "srsLapses" to Triple("Сбросов", "Xatolar", "Lapses"),
        "avgRecallTime" to Triple("Среднее время ответа", "O‘rtacha javob vaqti", "Avg recall time"),
        "wrongCountLabel" to Triple("Ошибок", "Xatolar", "Mistakes"),
        "noReviewHistoryYet" to Triple("По этому слову ещё нет истории повторений.", "Bu so‘z uchun hali takrorlash tarixi yo‘q.", "No review history for this word yet."),

        // Adaptive Study Plan & Reminders
        "chooseSessionMode" to Triple("Режим занятия", "Mashg‘ulot rejimi", "Session mode"),
        "todaySessionSteps" to Triple("Шаги на сегодня", "Bugungi qadamlar", "Today's steps"),
        "studyReminderTitle" to Triple("Ежедневное напоминание", "Kundalik eslatma", "Daily study reminder"),
        "studyReminderEnable" to Triple("Напоминать об уроке локально", "Dars haqida mahalliy eslatish", "Enable local study reminder"),
        "reminderHourLabel" to Triple("Время напоминания", "Eslatma vaqti", "Reminder time"),
        "notificationPermissionDenied" to Triple(
            "Разрешение на уведомления не выдано. Вы можете включить его в настройках Android.",
            "Bildirishnomalar uchun ruxsat berilmadi. Uni Android sozlamalaridan yoqishingiz mumkin.",
            "Notification permission was denied. You can enable it later in Android settings."
        ),
        "studyBatchSizeLabel" to Triple("Размер учебного набора слов", "So‘zlar mashq to‘plami hajmi", "Vocabulary study batch size"),

        // Collections, Decks, CSV & JSON Backup
        "collectionsDecks" to Triple("Колоды", "To‘plamlar", "Decks"),
        "collectionsSavedWords" to Triple("Слова", "So‘zlar", "Saved words"),
        "collectionsSavedGrammar" to Triple("Грамматика", "Grammatika", "Saved grammar"),
        "collectionsNotes" to Triple("Заметки", "Eslatmalar", "Notes"),
        "collectionsAndBackup" to Triple("Мои списки и резервная копия", "Ro‘yxatlar va zaxira nusxa", "My lists & local backup"),
        "collectionsBackupSub" to Triple("Личные колоды, заметки, CSV и JSON-бэкап", "Shaxsiy to‘plamlar, eslatmalar, CSV va JSON nusxa", "Custom decks, notes, CSV & JSON backup"),
        "addWord" to Triple("Добавить слово", "So‘z qo‘shish", "Add word"),
        "deckNamePlaceholder" to Triple("Название колоды (например, «Кафе»)", "To‘plam nomi (masalan, «Kafe»)", "Deck name (e.g. Cafe)"),
        "deckDescPlaceholder" to Triple("Короткое описание (необязательно)", "Qisqa tavsif (ixtiyoriy)", "Short description (optional)"),
        "wordKanjiPlaceholder" to Triple("Кандзи / запись (например, 水)", "Kanji / yozuv (masalan, 水)", "Kanji / written form (e.g. 水)"),
        "wordKanaPlaceholder" to Triple("Чтение каной (например, みず)", "Kana o‘qilishi (masalan, みず)", "Kana reading (e.g. みず)"),
        "wordRomajiPlaceholder" to Triple("Ромадзи (например, mizu)", "Romaji (masalan, mizu)", "Romaji (e.g. mizu)"),
        "wordMeaningPlaceholder" to Triple("Перевод (например, вода)", "Tarjima (masalan, suv)", "Meaning (e.g. water)"),
        "noPersonalWordsYet" to Triple("В этой колоде пока нет слов. Добавьте слово или импортируйте CSV.", "Bu to‘plamda hali so‘z yo‘q. So‘z qo‘shing yoki CSV yuklang.", "No words in this deck yet. Add a word or import CSV."),
        "noSavedWords" to Triple("Вы ещё не добавили слова в избранное.", "Hali hech qanday so‘z saqlanmagan.", "You haven't bookmarked any words yet."),
        "noSavedGrammar" to Triple("Вы ещё не сохранили грамматические правила.", "Hali hech qanday grammatika qoidasi saqlanmagan.", "You haven't bookmarked any grammar rules yet."),
        "noNotesYet" to Triple("У вас пока нет заметок. Добавляйте их на экране урока или в словаре.", "Hali eslatmalar yo‘q. Ularni dars yoki lug‘at ekranida qo‘shing.", "No notes yet. Add notes from any lesson or vocabulary word."),
        "removeBookmark" to Triple("Убрать из избранного", "Saqlanganlardan olib tashlash", "Remove bookmark"),
        "backupRestoreTitle" to Triple("Локальная резервная копия (JSON)", "Mahalliy zaxira nusxa (JSON)", "Local backup & restore (JSON)"),
        "backupRestoreSub" to Triple(
            "Сохраните весь прогресс, SRS, заметки и колоды в файл или восстановите на этом устройстве.",
            "Barcha natija, SRS, eslatma va to‘plamlarni faylga saqlang yoki qayta tiklang.",
            "Save all progress, SRS cards, notes, and decks to a file, or restore them locally."
        ),
        "restoreBackup" to Triple("Восстановить JSON", "JSON tiklash", "Restore JSON"),
        "restoreConfirmBody" to Triple(
            "Восстановление перезапишет ваш текущий локальный прогресс данными из выбранного файла JSON. Продолжить?",
            "Tiklash joriy mahalliy natijalaringizni tanlangan JSON fayl ma’lumotlari bilan almashtiradi. Davom etasizmi?",
            "Restoring will overwrite your current local progress with the selected JSON backup file. Continue?"
        ),
        "exportSuccess" to Triple("CSV-файл успешно сохранён.", "CSV fayl muvaffaqiyatli saqlandi.", "CSV file exported successfully."),
        "exportError" to Triple("Не удалось сохранить файл.", "Faylni saqlab bo‘lmadi.", "Could not export file."),
        "importSuccess" to Triple("Импортировано из CSV", "CSV dan yuklandi", "Imported from CSV"),
        "importError" to Triple("Не удалось прочитать CSV-файл. Проверьте формат.", "CSV faylni o‘qib bo‘lmadi. Formatni tekshiring.", "Could not import CSV file. Check its format."),
        "backupExportSuccess" to Triple("Резервная копия JSON сохранена.", "JSON zaxira nusxa saqlandi.", "JSON backup saved successfully."),
        "backupRestoreSuccess" to Triple("Локальный прогресс восстановлен из резервной копии.", "Mahalliy natijalar zaxira nusxadan tiklandi.", "Local progress restored from backup."),
        "backupRestoreError" to Triple("Неверный или повреждённый файл резервной копии.", "Zaxira nusxa fayli noto‘g‘ri yoki buzilgan.", "Invalid or corrupted backup file.")
    )

    fun hasKey(key: String): Boolean = map.containsKey(key)

    fun allKeys(): Set<String> = map.keys

    fun get(key: String, locale: KokoroLocale): String {
        val entry = map[key]
        if (entry != null) {
            val localized = when (locale) {
                KokoroLocale.RU -> entry.first
                KokoroLocale.UZ -> entry.second
                KokoroLocale.EN -> entry.third
            }
            if (localized.isNotBlank()) return localized
            if (entry.third.isNotBlank()) return entry.third
            if (entry.first.isNotBlank()) return entry.first
        }
        // Safe non-technical fallback: NEVER leak raw camelCase/snake_case keys to users
        return when (locale) {
            KokoroLocale.RU -> "Раздел"
            KokoroLocale.UZ -> "Bo‘lim"
            KokoroLocale.EN -> "Section"
        }
    }

    // --- Russian / Uzbek / English pluralization helpers ---

    private fun ruPlural(count: Int, one: String, few: String, many: String): String {
        val abs = kotlin.math.abs(count)
        val mod100 = abs % 100
        val mod10 = abs % 10
        val form = when {
            mod100 in 11..14 -> many
            mod10 == 1 -> one
            mod10 in 2..4 -> few
            else -> many
        }
        return "$count $form"
    }

    fun pluralWords(count: Int, locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ruPlural(count, "слово", "слова", "слов")
        KokoroLocale.UZ -> "$count ta so‘z"
        KokoroLocale.EN -> if (count == 1) "1 word" else "$count words"
    }

    fun pluralCards(count: Int, locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ruPlural(count, "карточка", "карточки", "карточек")
        KokoroLocale.UZ -> "$count ta karta"
        KokoroLocale.EN -> if (count == 1) "1 card" else "$count cards"
    }

    fun pluralDays(count: Int, locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ruPlural(count, "день", "дня", "дней")
        KokoroLocale.UZ -> "$count kun"
        KokoroLocale.EN -> if (count == 1) "1 day" else "$count days"
    }

    fun pluralLessons(count: Int, locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ruPlural(count, "урок", "урока", "уроков")
        KokoroLocale.UZ -> "$count ta dars"
        KokoroLocale.EN -> if (count == 1) "1 lesson" else "$count lessons"
    }

    fun pluralMinutes(count: Int, locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ruPlural(count, "минута", "минуты", "минут")
        KokoroLocale.UZ -> "$count daqiqa"
        KokoroLocale.EN -> if (count == 1) "1 min" else "$count min"
    }

    fun pluralQuestions(count: Int, locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> ruPlural(count, "вопрос", "вопроса", "вопросов")
        KokoroLocale.UZ -> "$count ta savol"
        KokoroLocale.EN -> if (count == 1) "1 question" else "$count questions"
    }
}
