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
 * plus clearly scoped Android experiment notices (experimental SRS, deferred audio/cloud/AI).
 */
object KokoroStrings {
    private val map: Map<String, Triple<String, String, String>> = mapOf(
        // Canonical KOKORO-UI-STRINGS.txt keys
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
        "violet" to Triple("Фиолетовый", "Binafsha", "Violet"),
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
        "dark" to Triple("Тёмная тема", "Tungi rejim", "Dark mode"),
        "light" to Triple("Светлая тема", "Kunduzgi rejim", "Light mode"),
        "lang" to Triple("Язык", "Til", "Language"),
        "hide" to Triple("Скрыть", "Yashirish", "Hide"),
        "show" to Triple("Показать", "Ko‘rsatish", "Show"),
        "friends" to Triple("Моя спутница", "Hamrohim", "My companion"),
        "sakura" to Triple("Сакура", "Sakura", "Sakura"),
        "aoi" to Triple("Аой", "Aoi", "Aoi"),
        "yuzu" to Triple("Юдзу", "Yuzu", "Yuzu"),
        "art" to Triple("Эскизы персонажей", "Qahramon eskizlari", "Character drafts"),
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
        // Transparent experiment & deferred-module notices (RU / UZ / EN)
        "srsNote" to Triple(
            "Экспериментальный локальный планировщик повторений (упрощённый, не веб-FSRS).",
            "Tajribaviy mahalliy takrorlash jadvali (soddalashtirilgan, veb-FSRS emas).",
            "Experimental local spaced-repetition scheduler (simplified, not web FSRS)."
        ),
        "audioDeferred" to Triple(
            "MP3-файлы Rin (elevenlabs.io, некоммерческая демо-лицензия) не вложены в этот офлайн-пакет. Воспроизведение отложено до импорта оригинальных аудиофайлов; ниже доступны точные тексты и переводы.",
            "Rin MP3 fayllari (elevenlabs.io, notijorat demo litsenziyasi) ushbu oflayn paketga kiritilmagan. Audio ijro asl fayllar import qilinguncha kechiktirilgan; quyida aniq matn va tarjimalar mavjud.",
            "Rin MP3 clips (elevenlabs.io, noncommercial demo license) are not bundled in this offline package. Playback is deferred until original MP3s are imported; exact transcripts and translations are shown below."
        ),
        "examListenDeferred" to Triple(
            "Аудиоклип не встроен в офлайн-сборку — ориентируйтесь на текст фразы ниже.",
            "Audio klip oflayn yig‘ilmaga kiritilmagan — quyidagi matnga qarang.",
            "Audio clip is not bundled in this offline build — use the transcript below."
        ),
        "deferredBadge" to Triple("Позже", "Keyinroq", "Deferred"),
        "deferredSpeakInfo" to Triple(
            "Практика речи и распознавание микрофона отложены для следующего этапа Android-эксперимента. Сейчас доступны уроки, словарь, повторение, письмо каны и пробный JLPT N5.",
            "Nutq mashqi va mikrofonni aniqlash Android tajribasining keyingi bosqichiga qoldirilgan. Hozir darslar, lug‘at, takrorlash, kana yozuvi va sinov JLPT N5 mavjud.",
            "Speaking recognition is deferred to a later stage of this Android experiment. Lessons, dictionary, review, kana writing, and mock JLPT N5 are available now."
        ),
        "deferredTutorInfo" to Triple(
            "ИИ-сенсей (облачный или локальный LLM) намеренно отключён в этом автономном гостевом прототипе и будет добавлен отдельно с явной настройкой.",
            "AI ustoz (bulutli yoki mahalliy LLM) ushbu avtonom mehmon prototipida ataylab o‘chirilgan va keyingi bosqichda alohida sozlama bilan qo‘shiladi.",
            "AI tutor is intentionally deferred in this offline guest prototype and will be added separately with explicit configuration."
        ),
        "deferredCloudInfo" to Triple(
            "Облачный аккаунт и синхронизация отложены. Весь прогресс надёжно сохраняется локально в Room и DataStore на этом устройстве.",
            "Bulutli hisob va sinxronizatsiya keyingi bosqichga qoldirilgan. Barcha natijalar qurilmada Room va DataStore orqali mahalliy saqlanadi.",
            "Cloud account sync is deferred. All progress is stored locally in Room and DataStore on this device."
        ),
        "unofficialBadge" to Triple("Неофициальная тренировка", "Norasmiy mashq", "Unofficial practice"),
        "writingSuccess" to Triple("Черта пройдена!", "Chiziq to‘g‘ri!", "Stroke matched!"),
        "writingRetry" to Triple("Попробуйте провести по направляющей линии.", "Yo‘naltiruvchi chiziq bo‘ylab qayta urinib ko‘ring.", "Try tracing closer to the guide."),
        "writingComplete" to Triple("Символ написан!", "Belgi yozildi!", "Character complete!"),
        "close" to Triple("Закрыть", "Yopish", "Close"),
        "allLessons" to Triple("Все уроки", "Barcha darslar", "All lessons"),
        "resetProgress" to Triple("Сбросить прогресс", "Natijalarni tozalash", "Reset progress"),
        "resetConfirm" to Triple(
            "Удалить весь локальный прогресс, закладки и историю повторений?",
            "Barcha mahalliy natijalar, saqlanganlar va takrorlash tarixi o‘chirilsinmi?",
            "Delete all local progress, bookmarks, and review history?"
        ),
        "cancel" to Triple("Отмена", "Bekor qilish", "Cancel")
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
