package com.example.domain

import com.example.data.CompanionChoice
import com.example.i18n.KokoroLocale
import java.util.Calendar

enum class DayAtmosphere(val key: String, val jpGreeting: String) {
    MORNING("morning", "おはよう！"),
    DAY("day", "こんにちは！"),
    EVENING("evening", "こんばんは！"),
    NIGHT("night", "こんばんは！");

    companion object {
        fun fromHour(hourOfDay: Int): DayAtmosphere = when (hourOfDay) {
            in 5..10 -> MORNING
            in 11..16 -> DAY
            in 17..20 -> EVENING
            else -> NIGHT
        }

        fun current(): DayAtmosphere {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return fromHour(hour)
        }
    }
}

enum class CompanionTrigger {
    FIRST_LAUNCH,
    RETURN_APP,
    LESSON_START,
    LESSON_COMPLETE,
    ANSWER_CORRECT,
    ANSWER_WRONG,
    ANSWER_STREAK,
    DAILY_GOAL_COMPLETE,
    HARD_WORD_REVIEW,
    ACHIEVEMENT_UNLOCKED,
    COMEBACK_AFTER_BREAK,
    EXAM_COMPLETE,
    TIME_OF_DAY,
    TAP_INTERACTION,
    ANSWER_WRONG_STREAK,
    DIFFICULT_WORDS_SESSION,
    GRAMMAR_MASTERED,
    COLLECTION_SAVED
}

data class CompanionLine(
    val text: String,
    val variantIndex: Int
)

/**
 * Fully local, offline personality & contextual dialogue engine for Sakura, Aoi, and Yuzu.
 * No LLM or external API calls. Distinct tone per character in RU / UZ / EN with anti-repeat cycling.
 */
object CompanionDialogueEngine {

    private data class LocalizedLines(
        val ru: List<String>,
        val uz: List<String>,
        val en: List<String>
    ) {
        fun forLocale(locale: KokoroLocale): List<String> = when (locale) {
            KokoroLocale.RU -> ru
            KokoroLocale.UZ -> uz
            KokoroLocale.EN -> en
        }
    }

    fun pick(
        companion: CompanionChoice,
        trigger: CompanionTrigger,
        locale: KokoroLocale,
        seed: Int = 0,
        atmosphere: DayAtmosphere = DayAtmosphere.current(),
        lastIndex: Int = -1
    ): CompanionLine {
        val active = if (companion == CompanionChoice.HIDE) CompanionChoice.SAKURA else companion
        val list = linesFor(active, trigger, atmosphere).forLocale(locale)
        if (list.isEmpty()) return CompanionLine("", 0)
        if (list.size == 1) return CompanionLine(list[0], 0)
        var idx = kotlin.math.abs(seed) % list.size
        if (idx == lastIndex) {
            idx = (idx + 1) % list.size
        }
        return CompanionLine(list[idx], idx)
    }

    private fun linesFor(
        companion: CompanionChoice,
        trigger: CompanionTrigger,
        atmosphere: DayAtmosphere
    ): LocalizedLines = when (companion) {
        CompanionChoice.SAKURA, CompanionChoice.HIDE -> sakuraLines(trigger, atmosphere)
        CompanionChoice.AOI -> aoiLines(trigger, atmosphere)
        CompanionChoice.YUZU -> yuzuLines(trigger, atmosphere)
    }

    private fun sakuraLines(trigger: CompanionTrigger, atmo: DayAtmosphere): LocalizedLines = when (trigger) {
        CompanionTrigger.FIRST_LAUNCH -> LocalizedLines(
            ru = listOf(
                "Я Сакура. Давай сделаем первый спокойный шаг в японском вместе.",
                "Рада знакомству! Не торопись — начнём с первого урока в твоём темпе."
            ),
            uz = listOf(
                "Men Sakuraman. Keling, yapon tilidagi ilk sokin qadamni birga qo‘yamiz.",
                "Tanishganimdan xursandman! Shoshilmay, birinchi darsdan boshlaymiz."
            ),
            en = listOf(
                "I’m Sakura. Let’s take your first calm step into Japanese together.",
                "So glad to meet you! No rush — let’s begin Lesson 1 at your own pace."
            )
        )
        CompanionTrigger.RETURN_APP -> LocalizedLines(
            ru = listOf(
                "С возвращением! Сегодня даже десять минут принесут пользу.",
                "Как приятно снова заниматься вместе. Продолжим с того места?",
                "Я берегла твои заметки. Готов к мягкому ритму на сегодня?"
            ),
            uz = listOf(
                "Qaytganingiz bilan! Bugun o‘n daqiqa ham katta foyda beradi.",
                "Yana birga o‘rganish juda yoqimli. Qolgan joydan davom etamizmi?",
                "Darslaringiz tayyor turibdi. Bugungi sokin mashqni boshlaymizmi?"
            ),
            en = listOf(
                "Welcome back! Even ten calm minutes today will make a difference.",
                "It’s lovely studying with you again. Shall we pick up right where we left off?",
                "I kept your place in the course. Ready for a gentle session today?"
            )
        )
        CompanionTrigger.COMEBACK_AFTER_BREAK -> LocalizedLines(
            ru = listOf(
                "Ничего страшного, что был перерыв. Я рада, что ты вернулся — начнём мягко.",
                "Передышки тоже важны. Давай освежим пару знакомых слов без спешки."
            ),
            uz = listOf(
                "Tanaffus bo‘lgani hechqisi yo‘q. Qaytganingizdan xursandman — asta boshlaymiz.",
                "Dam olish ham muhim. Keling, bir nechta tanish so‘zni eslab olamiz."
            ),
            en = listOf(
                "Breaks happen, and that’s completely fine. I’m glad you’re back — let’s ease in.",
                "Rest matters too. Let’s gently refresh a few familiar words together."
            )
        )
        CompanionTrigger.LESSON_START -> LocalizedLines(
            ru = listOf(
                "Хороший выбор. Прочитаем слова и примеры спокойно, строка за строкой.",
                "Если встретится новый кандзи, фуригана всегда рядом — я помогу."
            ),
            uz = listOf(
                "Yaxshi tanlov. So‘z va misollarni xotirjam, satrma-satr o‘qiymiz.",
                "Yangi kanji uchrasa, furigana doim yoningizda — men yordam beraman."
            ),
            en = listOf(
                "Lovely choice. Let’s read the words and examples calmly, line by line.",
                "Whenever a new kanji appears, furigana is right here to guide you."
            )
        )
        CompanionTrigger.LESSON_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Прекрасная работа! Ещё одна станция N5 пройдена бережно и уверенно.",
                "Урок завершён! Горжусь твоим терпением и внимательностью."
            ),
            uz = listOf(
                "Ajoyib ish! N5 yo‘lidagi yana bir bekat ishonch bilan bosib o‘tildi.",
                "Dars tugadi! Sabringiz va e’tiboringiz bilan faxrlanaman."
            ),
            en = listOf(
                "Wonderful work! Another N5 station completed with care and confidence.",
                "Lesson finished! I’m proud of your steady focus."
            )
        )
        CompanionTrigger.ANSWER_CORRECT -> LocalizedLines(
            ru = listOf(
                "Верно! У тебя уже отлично получается чувствовать фразу.",
                "Точно в цель. Двигаемся дальше спокойно и уверенно.",
                "Молодец! Слово звучит всё естественнее."
            ),
            uz = listOf(
                "To‘g‘ri! Iborani juda yaxshi his qilyapsiz.",
                "Aynan shunday. Xotirjam va ishonch bilan davom etamiz.",
                "Barakalla! So‘zlar tobora tabiiy eshitilmoqda."
            ),
            en = listOf(
                "That’s right! You’re developing a lovely feel for the phrasing.",
                "Spot on. Let’s carry this calm momentum forward.",
                "Well done! That word is becoming second nature."
            )
        )
        CompanionTrigger.ANSWER_WRONG -> LocalizedLines(
            ru = listOf(
                "Ничего страшного — ошибки помогают памяти. Попробуем ещё разок?",
                "Почти! Взгляни на подсказку и спокойно выбери снова.",
                "Сложный момент, но именно так слова запоминаются надолго."
            ),
            uz = listOf(
                "Hechqisi yo‘q — xatolar xotirani mustahkamlaydi. Yana bir urinamizmi?",
                "Deyarli! Izohga qarab, bemalol qayta tanlang.",
                "Biros qiyin joy, lekin so‘zlar aynan shunday uzoq esda qoladi."
            ),
            en = listOf(
                "No worries at all — mistakes gently anchor memory. Want to try once more?",
                "Close! Take a calm look at the note and give it another try.",
                "A tricky one, and those are the words you remember longest."
            )
        )
        CompanionTrigger.ANSWER_STREAK -> LocalizedLines(
            ru = listOf(
                "Несколько верных подряд! Какой красивый и ровный темп.",
                "Замечательная серия! Ты сегодня особенно внимателен."
            ),
            uz = listOf(
                "Ketma-ket to‘g‘ri javoblar! Juda chiroyli va barqaror sur’at.",
                "Ajoyib seriya! Bugun juda diqqatlisiz."
            ),
            en = listOf(
                "Several right in a row! What a graceful, steady rhythm.",
                "Lovely streak! Your focus is shining today."
            )
        )
        CompanionTrigger.DAILY_GOAL_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Цель дня достигнута! Можно сделать перерыв с чашкой чая.",
                "Все сегодняшние шаги выполнены. Маленькие привычки творят чудеса."
            ),
            uz = listOf(
                "Kunlik maqsad bajarildi! Bir piyola choy bilan dam olsangiz bo‘ladi.",
                "Bugungi qadamlar tayyor. Kichik odatlar katta natija beradi."
            ),
            en = listOf(
                "Daily goal reached! Time for a well-earned breath and a cup of tea.",
                "Today’s steps are complete. Small daily habits quietly build fluency."
            )
        )
        CompanionTrigger.HARD_WORD_REVIEW -> LocalizedLines(
            ru = listOf(
                "Это слово непростое, но я верну его пораньше, чтобы оно точно закрепилось.",
                "Хорошо, что отметил честно — повторим его бережно через пару минут."
            ),
            uz = listOf(
                "Bu so‘z oson emas, lekin mustahkamlanishi uchun uni ertaroq qaytaraman.",
                "Halol baholaganingiz yaxshi — birozdan keyin yana takrorlaymiz."
            ),
            en = listOf(
                "This one is tough, so I’ll bring it back sooner until it feels comfortable.",
                "Honest grading helps most — we’ll revisit it gently in a moment."
            )
        )
        CompanionTrigger.ACHIEVEMENT_UNLOCKED -> LocalizedLines(
            ru = listOf(
                "Новая награда в коллекции! Каждый твой шаг оставляет тёплый след.",
                "Достижение открыто! Пусть оно напоминает, какой путь уже пройден."
            ),
            uz = listOf(
                "Kolleksiyada yangi yutuq! Har bir qadamingiz iliq iz qoldiradi.",
                "Yutuq ochildi! Bosib o‘tilgan yo‘lingizni eslatib tursin."
            ),
            en = listOf(
                "A new milestone unlocked! Every quiet step leaves a lasting mark.",
                "Achievement earned! Let it remind you how far you’ve already walked."
            )
        )
        CompanionTrigger.EXAM_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Пробный тест завершён! Посмотрим разбор — каждая деталь делает тебя сильнее.",
                "Отличная тренировка. Разберём сложные места без волнения."
            ),
            uz = listOf(
                "Sinov testi yakunlandi! Tahlilni ko‘ramiz — har bir tafsilot sizni kuchaytiradi.",
                "Yaxshi mashq bo‘ldi. Qiyin savollarni xotirjam ko‘rib chiqamiz."
            ),
            en = listOf(
                "Mock test complete! Let’s review the notes — every detail makes you stronger.",
                "Great practice run. Let’s look through the tricky questions calmly."
            )
        )
        CompanionTrigger.TIME_OF_DAY -> when (atmo) {
            DayAtmosphere.MORNING -> LocalizedLines(
                ru = listOf("Доброе утро! Утренняя тишина идеально подходит для пары новых слов."),
                uz = listOf("Xayrli tong! Tonggi sukunat bir nechta yangi so‘z uchun juda qulay."),
                en = listOf("Good morning! Quiet dawn light is ideal for a few fresh words.")
            )
            DayAtmosphere.DAY -> LocalizedLines(
                ru = listOf("Хорошего дня! Заглянул на короткую передышку с японским?"),
                uz = listOf("Xayrli kun! Yapon tili bilan qisqa tanaffusga kirdingizmi?"),
                en = listOf("Good afternoon! Taking a calm Japanese study break?")
            )
            DayAtmosphere.EVENING -> LocalizedLines(
                ru = listOf("Тёплого вечера. Закат над тории — самое уютное время для повторения."),
                uz = listOf("Xayrli kech. Torii ustidagi shafaq takrorlash uchun eng shinam vaqt."),
                en = listOf("Warm evening. Sunset over the torii is the coziest time to review.")
            )
            DayAtmosphere.NIGHT -> LocalizedLines(
                ru = listOf("Тихой ночи. Спокойное повторение перед сном отлично закрепляет слова."),
                uz = listOf("Sokin tun. Uyqudan oldingi xotirjam takrorlash so‘zlarni yaxshi esda qoldiradi."),
                en = listOf("Quiet night. A gentle review before sleep helps words settle deeply.")
            )
        }
        CompanionTrigger.TAP_INTERACTION -> LocalizedLines(
            ru = listOf(
                "Лепестки сегодня особенно мягко кружатся. Чем займёмся?",
                "Я всегда рядом, если захочется повторить слова или почитать урок.",
                "Помни: регулярность важнее идеальности. Ты отлично справляешься.",
                "Хочешь заглянуть к тории в карте уроков?"
            ),
            uz = listOf(
                "Bugun gulbarglar juda mayin uchmoqda. Nimadan boshlaymiz?",
                "So‘zlarni takrorlamoqchi yoki dars o‘qimoqchi bo‘lsangiz, doim yoningizdaman.",
                "Esda tuting: muntazamlik mukammallikdan muhim. Juda yaxshi ketayapsiz.",
                "Darslar xaritasidagi torii yo‘liga qaraymizmi?"
            ),
            en = listOf(
                "The petals are drifting softly today. What shall we study?",
                "I’m right here whenever you’d like to review cards or read a lesson.",
                "Remember: gentle consistency beats perfection. You’re doing wonderfully.",
                "Shall we visit the next station along the N5 path?"
            )
        )
        CompanionTrigger.ANSWER_WRONG_STREAK -> LocalizedLines(
            ru = listOf(
                "Сделаем глубокий вдох. Сбавим темп, посмотрим пояснение и спокойно разберём этот момент.",
                "Даже сложные темы поддаются, если не спешить. Я рядом — попробуем шаг за шагом."
            ),
            uz = listOf(
                "Chuqur nafas olamiz. Shoshilmay izohni ko‘rib, bu nuqtani xotirjam tushunib olamiz.",
                "Qiyin mavzular ham sabr bilan yengiladi. Men yoningizdaman — bosqichma-bosqich urinamiz."
            ),
            en = listOf(
                "Let’s take a calm breath. Slow down, read the note together, and take it one step at a time.",
                "Even tricky grammar softens with patience. I’m right here — let’s walk through it gently."
            )
        )
        CompanionTrigger.DIFFICULT_WORDS_SESSION -> LocalizedLines(
            ru = listOf(
                "Повторим трудные слова без давления. Именно они дают самый заметный рост.",
                "Я собрала сложные карточки вместе — пройдём их бережно и спокойно."
            ),
            uz = listOf(
                "Qiyin so‘zlarni bosimsiz takrorlaymiz. Aynan ular eng katta o‘sish beradi.",
                "Murakkab kartochkalarni bir joyga yig‘dim — ularni xotirjam ko‘rib chiqamiz."
            ),
            en = listOf(
                "Let’s revisit your tricky words gently. These are the ones that unlock real confidence.",
                "I gathered your hardest cards together — let’s warm them up calmly."
            )
        )
        CompanionTrigger.GRAMMAR_MASTERED -> LocalizedLines(
            ru = listOf(
                "Конструкция закреплена! Теперь ты узнаешь её в живых предложениях.",
                "Отлично — ещё одна грамматическая опора стала родной."
            ),
            uz = listOf(
                "Grammatika qolipi mustahkamlandi! Endi uni jonli gaplarda darhol tanib olasiz.",
                "Ajoyib — yana bir grammatik tayanch o‘zingizniki bo‘ldi."
            ),
            en = listOf(
                "Pattern mastered! You’ll spot it effortlessly in real Japanese sentences now.",
                "Lovely work — another grammar anchor feels right at home."
            )
        )
        CompanionTrigger.COLLECTION_SAVED -> LocalizedLines(
            ru = listOf(
                "Сохранила в твою личную коллекцию. Всё нужное всегда под рукой.",
                "Отличная заметка — так свой словарь становится по-настоящему живым."
            ),
            uz = listOf(
                "Shaxsiy to‘plamingizga saqladim. Kerakli hamma narsa doim qo‘l ostida.",
                "Ajoyib eslatma — shaxsiy lug‘atingiz tobora boyib bormoqda."
            ),
            en = listOf(
                "Saved to your personal collection. Everything important is right at hand.",
                "Wonderful note — building your own deck makes Japanese truly yours."
            )
        )
    }

    private fun aoiLines(trigger: CompanionTrigger, atmo: DayAtmosphere): LocalizedLines = when (trigger) {
        CompanionTrigger.FIRST_LAUNCH -> LocalizedLines(
            ru = listOf(
                "Я Аой. 25 уроков N5 и более 200 слов — выстроим чёткий и спокойный маршрут.",
                "Приветствую. Начнём с базы: структура и регулярность быстро дадут результат."
            ),
            uz = listOf(
                "Men Aoiman. 25 ta N5 darsi va 200 dan ortiq so‘z — aniq va tartibli marshrut tuzamiz.",
                "Salom. Asosdan boshlaymiz: tizim va intizom tez natija beradi."
            ),
            en = listOf(
                "I’m Aoi. Twenty-five N5 lessons and 200+ words — let’s build a crisp, steady routine.",
                "Welcome. Start with structure and consistency, and results follow quickly."
            )
        )
        CompanionTrigger.RETURN_APP -> LocalizedLines(
            ru = listOf(
                "С возвращением. Очередь повторения и текущий урок готовы к работе.",
                "Хороший ритм. Закроем сегодня хотя бы одну цель из списка.",
                "Точность растёт с каждой короткой сессией. Приступим."
            ),
            uz = listOf(
                "Qaytganingiz bilan. Takrorlash navbati va joriy dars tayyor.",
                "Yaxshi sur’at. Bugun ro‘yxatdagi kamida bitta maqsadni yopamiz.",
                "Aniqlik har bir qisqa mashg‘ulot bilan oshadi. Boshladik."
            ),
            en = listOf(
                "Welcome back. Your review queue and current lesson are lined up.",
                "Good rhythm. Let’s clear at least one daily target today.",
                "Accuracy compounds with every short, focused session. Let’s begin."
            )
        )
        CompanionTrigger.COMEBACK_AFTER_BREAK -> LocalizedLines(
            ru = listOf(
                "Пауза позади. Лучший способ вернуться — короткий блок карточек N5.",
                "Снова в строю. Пять минут повторения быстро вернут фокус."
            ),
            uz = listOf(
                "Tanaffus ortda qoldi. Qaytishning eng yaxshi yo‘li — qisqa N5 kartochkalari.",
                "Yana safdasiz. Besh daqiqa takrorlash diqqatni tez qaytaradi."
            ),
            en = listOf(
                "Break complete. The cleanest restart is a quick set of N5 flashcards.",
                "Back on track. Five focused minutes will restore your recall quickly."
            )
        )
        CompanionTrigger.LESSON_START -> LocalizedLines(
            ru = listOf(
                "Сначала разбери лексику и грамматику, затем закрепи всё на практике.",
                "Обрати внимание на частицы в примерах — они держат всю конструкцию."
            ),
            uz = listOf(
                "Avval lug‘at va grammatikani ko‘ring, so‘ng mashqda mustahkamlang.",
                "Misollardagi yuklamalarga e’tibor bering — ular butun tuzilmani ushlab turadi."
            ),
            en = listOf(
                "Scan vocabulary and grammar first, then lock them in with practice.",
                "Watch the particles in each example — they anchor the whole sentence."
            )
        )
        CompanionTrigger.LESSON_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Урок закрыт на 100%. Чёткое исполнение — переходим к следующему этапу.",
                "Отличный результат. Закрепи новые слова в повторении, пока свежи."
            ),
            uz = listOf(
                "Dars 100% yakunlandi. Aniq natija — keyingi bosqichga o‘tamiz.",
                "Zo‘r ko‘rsatkich. Yangi so‘zlarni xotirada yangiligida takrorlab qo‘ying."
            ),
            en = listOf(
                "Lesson cleared at 100%. Clean execution — ready for the next station.",
                "Solid result. Run a quick review while the new words are fresh."
            )
        )
        CompanionTrigger.ANSWER_CORRECT -> LocalizedLines(
            ru = listOf(
                "Точно. Отличное распознавание конструкции.",
                "Верно. Сохраняй эту концентрацию.",
                "Чистый ответ. Двигаемся дальше."
            ),
            uz = listOf(
                "Aniq. Tuzilmani juda yaxshi ajratdingiz.",
                "To‘g‘ri. Shu diqqatni saqlab qoling.",
                "Aniq javob. Keyingisiga o‘tamiz."
            ),
            en = listOf(
                "Exact. Strong pattern recognition.",
                "Correct. Keep that sharp focus.",
                "Clean answer. Moving on."
            )
        )
        CompanionTrigger.ANSWER_WRONG -> LocalizedLines(
            ru = listOf(
                "Мимо, но ошибка сразу показывает, что нужно уточнить. Попробуй снова.",
                "Сравни форму глагола и частицу — правильный вариант станет очевиден.",
                "Фиксируем этот пункт и повторяем спокойно."
            ),
            uz = listOf(
                "Noto‘g‘ri, ammo xato nimani aniqlashtirish kerakligini darhol ko‘rsatadi.",
                "Fe’l shakli va yuklamani solishtiring — to‘g‘ri javob aniq ko‘rinadi.",
                "Bu nuqtani belgilab oldik, xotirjam qayta urining."
            ),
            en = listOf(
                "Missed, which pinpoints exactly what to refine. Try once more.",
                "Compare the particle and ending — the right option will click.",
                "Noted. Adjust and take another calm pass."
            )
        )
        CompanionTrigger.ANSWER_STREAK -> LocalizedLines(
            ru = listOf(
                "Серия точных ответов. Дисциплина приносит плоды.",
                "Стабильная точность подряд — очень сильный темп."
            ),
            uz = listOf(
                "Ketma-ket aniq javoblar. Intizom o‘z samarasini bermoqda.",
                "Barqaror aniqlik — juda kuchli sur’at."
            ),
            en = listOf(
                "A string of clean hits. Discipline is paying off.",
                "Consistent accuracy in a row — strong momentum."
            )
        )
        CompanionTrigger.DAILY_GOAL_COMPLETE -> LocalizedLines(
            ru = listOf(
                "План на сегодня выполнен полностью. Отличная самоорганизация.",
                "Дневная цель закрыта — серия уверенно продолжается."
            ),
            uz = listOf(
                "Bugungi reja to‘liq bajarildi. A’lo darajada tartib.",
                "Kunlik maqsad yopildi — seriya ishonchli davom etmoqda."
            ),
            en = listOf(
                "Today’s plan is complete. Impressive consistency.",
                "Daily goal logged — your streak stays strong."
            )
        )
        CompanionTrigger.HARD_WORD_REVIEW -> LocalizedLines(
            ru = listOf(
                "Сложная карточка зафиксирована. Короткий интервал ускорит запоминание.",
                "Правильное решение — вернуть слово в очередь, пока оно не станет автоматическим."
            ),
            uz = listOf(
                "Qiyin karta belgilandi. Qisqa interval eslab qolishni tezlashtiradi.",
                "To‘g‘ri qaror — avtomatik bo‘lguncha so‘zni navbatda ushlab turamiz."
            ),
            en = listOf(
                "Tough card flagged. A shorter interval will sharpen recall.",
                "Smart grading — we’ll cycle this card until it’s effortless."
            )
        )
        CompanionTrigger.ACHIEVEMENT_UNLOCKED -> LocalizedLines(
            ru = listOf(
                "Веха зафиксирована. Прогресс подтверждён реальными данными.",
                "Достижение получено — так выстраивается уверенный уровень."
            ),
            uz = listOf(
                "Bosqich qayd etildi. Natija haqiqiy amaliyot bilan tasdiqlandi.",
                "Yutuq qo‘lga kiritildi — ishonchli bilim shunday quriladi."
            ),
            en = listOf(
                "Milestone recorded. Progress backed by real practice.",
                "Achievement unlocked — steady proof of measurable growth."
            )
        )
        CompanionTrigger.EXAM_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Пробный N5 сдан. Проверь разбивку по 4 секциям, чтобы увидеть слабые зоны.",
                "Результат сохранён. Разбор ошибок даст максимальный прирост перед следующей попыткой."
            ),
            uz = listOf(
                "Sinov N5 topshirildi. Kuchsiz joylarni ko‘rish uchun 4 bo‘lim natijasini tekshiring.",
                "Natija saqlandi. Xatolar tahlili keyingi urinishda eng katta o‘sish beradi."
            ),
            en = listOf(
                "Mock N5 submitted. Inspect the 4 section scores to spot weak areas.",
                "Result logged. Reviewing each explanation gives the highest return."
            )
        )
        CompanionTrigger.TIME_OF_DAY -> when (atmo) {
            DayAtmosphere.MORNING -> LocalizedLines(
                ru = listOf("Доброе утро. Свежая голова — лучшее время для новой грамматики."),
                uz = listOf("Xayrli tong. Tiniq aql — yangi grammatika uchun eng yaxshi vaqt."),
                en = listOf("Good morning. A clear mind is prime time for new grammar.")
            )
            DayAtmosphere.DAY -> LocalizedLines(
                ru = listOf("Добрый день. 5 минут карточек в середине дня удерживают кривую памяти."),
                uz = listOf("Xayrli kun. Kun o‘rtasidagi 5 daqiqa kartalar xotirani ushlab turadi."),
                en = listOf("Good day. Five midday minutes keep your recall curve sharp.")
            )
            DayAtmosphere.EVENING -> LocalizedLines(
                ru = listOf("Добрый вечер. Подведём итог дня короткой практикой или тестом."),
                uz = listOf("Xayrli kech. Kunni qisqa mashq yoki test bilan yakunlaymiz."),
                en = listOf("Good evening. Let’s close the day with a focused practice set.")
            )
            DayAtmosphere.NIGHT -> LocalizedLines(
                ru = listOf("Поздний час. Сделаем короткий проход по сложным словам и отдыхать."),
                uz = listOf("Kech bo‘ldi. Qiyin so‘zlardan qisqa o‘tib, dam olamiz."),
                en = listOf("Late hour. One crisp review pass on tricky words, then rest.")
            )
        }
        CompanionTrigger.TAP_INTERACTION -> LocalizedLines(
            ru = listOf(
                "Хочешь свериться со статистикой? Все метрики под рукой.",
                "Попробуй режим «Перевод → 日本語» в повторении — он отлично тренирует активный словарь.",
                "Один урок, один тест, горсть карточек — формула без перегрузки.",
                "Фуригану можно отключать по мере уверенности в кандзи."
            ),
            uz = listOf(
                "Statistikani tekshiramizmi? Barcha ko‘rsatkichlar tayyor.",
                "Takrorlashda «Tarjima → 日本語» rejimini sinab ko‘ring — faol lug‘atni zo‘r rivojlantiradi.",
                "Bitta dars, bitta test, bir nechta karta — charchoqsiz formula.",
                "Kanjiga ishonchingiz ortgach, furiganani o‘chirib sinab ko‘ring."
            ),
            en = listOf(
                "Want to check your stats? Every metric is real and up to date.",
                "Try Reverse mode in Review — recalling Japanese directly strengthens memory.",
                "One lesson, one quiz, a handful of cards — sustainable structure.",
                "Try toggling Furigana off once a chapter’s kanji look familiar."
            )
        )
        CompanionTrigger.ANSWER_WRONG_STREAK -> LocalizedLines(
            ru = listOf(
                "Несколько ошибок подряд — хороший сигнал сделать паузу и свериться с правилом.",
                "Остановимся на секунду: разбери структуру формулы, и точность сразу вернётся."
            ),
            uz = listOf(
                "Ketma-ket bir nechta xato — qisqa to‘xtab, qoidani tekshirish uchun yaxshi belgi.",
                "Bir soniya to‘xtaylik: qolip tuzilmasini ko‘ring, aniqlik darhol qaytadi."
            ),
            en = listOf(
                "A few misses in a row is a useful signal to pause and inspect the rule structure.",
                "Reset for a second: check the particle and ending, and accuracy comes right back."
            )
        )
        CompanionTrigger.DIFFICULT_WORDS_SESSION -> LocalizedLines(
            ru = listOf(
                "Фокус на слабых словах даёт максимальный прирост удержания памяти.",
                "Трудная очередь сформирована по реальным ошибкам. Закроем её точно."
            ),
            uz = listOf(
                "Qiyin so‘zlarga e’tibor qaratish xotira barqarorligini eng ko‘p oshiradi.",
                "Murakkab navbat haqiqiy xatolar asosida tuzildi. Uni aniq yopamiz."
            ),
            en = listOf(
                "Targeting weak words delivers the highest retention gain per minute.",
                "Your difficult queue is built from real miss history. Let’s clear it cleanly."
            )
        )
        CompanionTrigger.GRAMMAR_MASTERED -> LocalizedLines(
            ru = listOf(
                "Грамматический шаблон освоен. Проверь его в контексте уроков и пробных тестов.",
                "Чёткое усвоение конструкции. Переходим к следующей модели N5."
            ),
            uz = listOf(
                "Grammatik qolip o‘zlashtirildi. Uni darslar va sinov testlarida sinab ko‘ring.",
                "Tuzilma aniq o‘zlashtirildi. Keyingi N5 qolipiga o‘tamiz."
            ),
            en = listOf(
                "Grammar pattern mastered. Test it across lessons and mock JLPT drills.",
                "Clean mastery of this structure. Ready for the next N5 pattern."
            )
        )
        CompanionTrigger.COLLECTION_SAVED -> LocalizedLines(
            ru = listOf(
                "Запись добавлена в локальную базу. Можешь экспортировать резервную копию в любой момент.",
                "Личный словарь обновлён и сохранён на устройстве."
            ),
            uz = listOf(
                "Yozuv lokal bazaga qo‘shildi. Istalgan payt zaxira nusxa eksport qilishingiz mumkin.",
                "Shaxsiy lug‘at yangilandi va qurilmada saqlandi."
            ),
            en = listOf(
                "Entry stored in your local database. Export a backup anytime from Collections.",
                "Personal deck updated and persisted on device."
            )
        )
    }

    private fun yuzuLines(trigger: CompanionTrigger, atmo: DayAtmosphere): LocalizedLines = when (trigger) {
        CompanionTrigger.FIRST_LAUNCH -> LocalizedLines(
            ru = listOf(
                "Йо-хо! Я Юдзу! Готов нырнуть в японский? Будет ярко и весело!",
                "Ура, ты здесь! Погнали открывать первый урок — обещаю, скучно не будет!"
            ),
            uz = listOf(
                "Salom-salom! Men Yuzuman! Yapon tiliga sho‘ng‘ishga tayyormisiz? Qiziq bo‘ladi!",
                "Ura, keldingiz! Birinchi darsni ochamiz — zerikishga vaqt bo‘lmaydi!"
            ),
            en = listOf(
                "Hey hey! I’m Yuzu! Ready to dive into Japanese? Let’s make it spark!",
                "Yay, you’re here! Let’s jump straight into Lesson 1 — no boring drills!"
            )
        )
        CompanionTrigger.RETURN_APP -> LocalizedLines(
            ru = listOf(
                "О, привет! Я уже заждалась — какую вершину N5 штурмуем сегодня?",
                "Супер, ты заглянул! Зарядим серию и соберём ещё немного опыта!",
                "Эй, давай проверим, сколько слов ты вспомнишь с первой попытки!"
            ),
            uz = listOf(
                "O, salom! Kutib turgandim — bugun N5 ning qaysi cho‘qqisini olamiz?",
                "Zo‘r, kirdingiz! Seriyani kuchaytirib, yana ozgina XP yig‘amiz!",
                "Qani, birinchi urinishda nechta so‘zni eslay olasiz, sinab ko‘ramiz!"
            ),
            en = listOf(
                "Oh, hey! I was waiting — which N5 stop are we conquering today?",
                "Awesome, you’re back! Let’s power up that streak and grab some XP!",
                "Let’s see how many words you nail on the very first try today!"
            )
        )
        CompanionTrigger.COMEBACK_AFTER_BREAK -> LocalizedLines(
            ru = listOf(
                "С возвращением, путешественник! Разминаемся — и снова в полёт!",
                "Эй, ничего страшного! Пара быстрых карточек — и ты снова на волне!"
            ),
            uz = listOf(
                "Qaytganingiz bilan, sayohatchi! Biroz qizib olamiz-u, yana uchamiz!",
                "Hechqisi yo‘q! Ikki-uchta tezkor karta — va yana to‘lqindasiz!"
            ),
            en = listOf(
                "Look who’s back, traveler! Quick warm-up and we’re flying again!",
                "No sweat! A couple of snappy cards and you’re right back in the groove!"
            )
        )
        CompanionTrigger.LESSON_START -> LocalizedLines(
            ru = listOf(
                "Погнали! Спорю, эти фразы пригодятся тебе быстрее, чем кажется!",
                "Новая глава! Лови ритм слов и сразу прыгай в самопроверку!"
            ),
            uz = listOf(
                "Ketdik! Bu iboralar o‘ylaganingizdan tezroq asqotadi!",
                "Yangi bob! So‘zlar ohangini tutib, darrov o‘zini sinashga o‘ting!"
            ),
            en = listOf(
                "Let’s go! Bet these phrases stick faster than you expect!",
                "Fresh chapter! Catch the rhythm of the words and jump into the checks!"
            )
        )
        CompanionTrigger.LESSON_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Бум! Урок пройден! Дай пять — ты сегодня просто огонь!",
                "Йес!! Ещё одна станция наша! Хватай опыт и двигаем дальше!"
            ),
            uz = listOf(
                "Bum! Dars tugadi! Besh tashlang — bugun zo‘r ketayapsiz!",
                "Yes!! Yana bir bekat bizniki! XP ni olib, oldinga yuramiz!"
            ),
            en = listOf(
                "Boom! Lesson cleared! High five — you’re on fire today!",
                "Yesss!! Another station is ours! Grab that XP and keep rolling!"
            )
        )
        CompanionTrigger.ANSWER_CORRECT -> LocalizedLines(
            ru = listOf(
                "Бинго! Вот это скорость!",
                "Ага, попал! Так держать!",
                "Класс!! Легко и красиво!"
            ),
            uz = listOf(
                "Bingo! Mana bu tezlik!",
                "Topdingiz! Shunday davom eting!",
                "Zo‘r!! Oson va chiroyli!"
            ),
            en = listOf(
                "Bingo! Love that speed!",
                "Nailed it! Keep that energy!",
                "Nice!! Smooth and effortless!"
            )
        )
        CompanionTrigger.ANSWER_WRONG -> LocalizedLines(
            ru = listOf(
                "Упс, хитрый вопрос! Давай возьмём реванш прямо сейчас!",
                "Ха, почти обманул нас! Пробуем другой вариант — ты его сделаешь!",
                "Не сдаёмся! Каждая осечка только разогревает!"
            ),
            uz = listOf(
                "Voy, ayyor savol ekan! Hozirning o‘zida revansh olamiz!",
                "Deyarli aldayozdi! Boshqa variantni sinaymiz — uddalaysiz!",
                "Bo‘sh kelmaymiz! Har bir urinish yanada kuchaytiradi!"
            ),
            en = listOf(
                "Ooh, sneaky question! Let’s grab a rematch right now!",
                "Haha, almost tricked us! Try another one — you’ve got this!",
                "Keep swinging! Every slip is just fuel for the next win!"
            )
        )
        CompanionTrigger.ANSWER_STREAK -> LocalizedLines(
            ru = listOf(
                "Комбо!! Ни одного промаха — ты в потоке!",
                "Ого-го, серия верных подряд! Не останавливайся!"
            ),
            uz = listOf(
                "Kombo!! Birorta ham xato yo‘q — zo‘r oqimdasiz!",
                "Voy-bo‘y, ketma-ket to‘g‘ri javoblar! To‘xtamang!"
            ),
            en = listOf(
                "Combo!! Zero misses — you’re totally in the zone!",
                "Whoa, hot streak! Don’t stop now!"
            )
        )
        CompanionTrigger.DAILY_GOAL_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Ураа! Цель дня взята! Можно праздновать маленькую победу!",
                "Блеск! Все цели дня сияют золотом!"
            ),
            uz = listOf(
                "Uraa! Kunlik maqsad olindi! Kichik g‘alabani nishonlaymiz!",
                "Ajoyib! Bugungi barcha maqsadlar yarqirab turibdi!"
            ),
            en = listOf(
                "Woohoo! Daily goal crushed! Time to celebrate a real win!",
                "Sparkling! Every target for today is glowing gold!"
            )
        )
        CompanionTrigger.HARD_WORD_REVIEW -> LocalizedLines(
            ru = listOf(
                "О, крепкий орешек! Но мы его всё равно расколем через пару минут!",
                "Сложное слово — значит, будет вдвойне приятнее, когда победишь его!"
            ),
            uz = listOf(
                "O, qattiq yong‘oq ekan! Lekin ikki daqiqadan keyin baribir yengamiz!",
                "Qiyin so‘z — uni yengganingizda yanada mazali bo‘ladi!"
            ),
            en = listOf(
                "Ooh, a tough boss word! We’ll crack it in a couple of minutes!",
                "Hard words just make the victory twice as sweet!"
            )
        )
        CompanionTrigger.ACHIEVEMENT_UNLOCKED -> LocalizedLines(
            ru = listOf(
                "Динь-динь! Новое достижение твоё! Беги смотреть в «Прогресс»!",
                "Вау, значок разблокирован! Коллекция растёт на глазах!"
            ),
            uz = listOf(
                "Ding-ding! Yangi yutuq sizniki! «Natijalar» bo‘limida ko‘ring!",
                "Vau, belgi ochildi! Kolleksiya ko‘z oldimizda o‘smoqda!"
            ),
            en = listOf(
                "Ding-ding! New achievement unlocked! Check it out in Progress!",
                "Whoa, shiny new badge! Your collection is leveling up!"
            )
        )
        CompanionTrigger.EXAM_COMPLETE -> LocalizedLines(
            ru = listOf(
                "Финиш пробного JLPT! Круто, что дошёл до конца — глянем, где ты блеснул!",
                "Тест позади! С таким настроем настоящий N5 точно поддастся!"
            ),
            uz = listOf(
                "Sinov JLPT marrasi! Oxirigacha yetganingiz zo‘r — qayerda porlaganingizni ko‘ramiz!",
                "Test ortda qoldi! Bunday kayfiyat bilan haqiqiy N5 ham yengiladi!"
            ),
            en = listOf(
                "Mock JLPT finish line! Awesome job pushing through — let’s check your highlights!",
                "Test done! With energy like this, real N5 won’t stand a chance!"
            )
        )
        CompanionTrigger.TIME_OF_DAY -> when (atmo) {
            DayAtmosphere.MORNING -> LocalizedLines(
                ru = listOf("Бодрое утро! Заряжаем мозг японским раньше первого кофе!"),
                uz = listOf("Xayrli va tetik tong! Miyani yapon tili bilan uyg‘otamiz!"),
                en = listOf("Bright morning! Let’s wake up our brains with a spark of Japanese!")
            )
            DayAtmosphere.DAY -> LocalizedLines(
                ru = listOf("Дневной буст! Самое время пощёлкать карточки или порисовать кану!"),
                uz = listOf("Kunduzgi quvvat! Karta o‘ynash yoki kana chizishning ayni vaqti!"),
                en = listOf("Midday boost! Perfect moment for snappy flashcards or kana tracing!")
            )
            DayAtmosphere.EVENING -> LocalizedLines(
                ru = listOf("Золотой закат! Сделаем яркий рывок перед вечером?"),
                uz = listOf("Oltin shafaq! Kechdan oldin yorqin bir mashq qilamizmi?"),
                en = listOf("Golden hour! Ready for a bright evening sprint?")
            )
            DayAtmosphere.NIGHT -> LocalizedLines(
                ru = listOf("Ночная смена ниндзя! Пара карточек при свете фонарей — и спать!"),
                uz = listOf("Tungi ninja mashqi! Fonar nuri ostida bir nechta karta — keyin uyqu!"),
                en = listOf("Midnight ninja study! A quick lantern-lit card set before bed!")
            )
        }
        CompanionTrigger.TAP_INTERACTION -> LocalizedLines(
            ru = listOf(
                "Хе-хе, поймал меня! Ну раз нажал — открываем карточки!",
                "Спорим, сегодня ты побьёшь свой рекорд серии?",
                "Знаешь, рисовать кану пальцем ужасно залипательно — заглянем в «Письмо»?",
                "У меня есть секретная тактика: слушай фразу на 0.85×, а потом на 1×!"
            ),
            uz = listOf(
                "Xe-xe, ushlab oldingiz! Unda kartochkalarni ochamiz!",
                "Bugun seriya rekordingizni yangilaysizmi, garov o‘ynaymizmi?",
                "Barmoq bilan kana chizish juda qiziq — «Yozuv»ga kiramizmi?",
                "Sirli usulim bor: iborani avval 0.85×, keyin 1× tezlikda tinglang!"
            ),
            en = listOf(
                "Hehe, you poked me! Now you owe me at least three flashcards!",
                "Bet you can push your streak even higher today!",
                "Tracing hiragana with your finger is weirdly fun — try Writing Studio!",
                "Secret trick: play a Rin clip at 0.85× first, then nail it at 1×!"
            )
        )
        CompanionTrigger.ANSWER_WRONG_STREAK -> LocalizedLines(
            ru = listOf(
                "Эй, не вешай нос! Даже ниндзя спотыкаются — глянем подсказку и устроим камбэк!",
                "Ого, этот босс-вопрос упёртый! Передохнём секунду и точно его перехитрим!"
            ),
            uz = listOf(
                "Hey, tushkunlikka tushmang! Hatto ninjalar ham qoqiladi — izohga qarab, qayta hujum qilamiz!",
                "Voy, bu savol o‘jar ekan! Bir nafas olib, uni albatta yengamiz!"
            ),
            en = listOf(
                "Hey, chin up! Even ninjas trip — peek at the hint and pull off an epic comeback!",
                "Whoa, stubborn boss question! Take a breath and outsmart it right now!"
            )
        )
        CompanionTrigger.DIFFICULT_WORDS_SESSION -> LocalizedLines(
            ru = listOf(
                "Раунд против сложных слов! Расколем самые хитрые карточки!",
                "Охота на трудные слова начинается — покажем им, кто тут сенсей!"
            ),
            uz = listOf(
                "Qiyin so‘zlarga qarshi raund! Eng ayyor kartochkalarni yengamiz!",
                "Murakkab so‘zlar ovi boshlandi — kim ustoz ekanini ko‘rsatamiz!"
            ),
            en = listOf(
                "Boss round against tricky words! Let’s crack the toughest cards!",
                "Difficult-word hunt is on — time to show these cards who’s boss!"
            )
        )
        CompanionTrigger.GRAMMAR_MASTERED -> LocalizedLines(
            ru = listOf(
                "Йес! Грамматика покорена! Теперь можешь собирать фразы как профи!",
                "Супер! Ещё один суперприём японского в твоём арсенале!"
            ),
            uz = listOf(
                "Yes! Grammatika zabt etildi! Endi gaplarni ustadek tuza olasiz!",
                "Zo‘r! Yapon tilining yana bir usuli arsenalingizga qo‘shildi!"
            ),
            en = listOf(
                "Yesss! Grammar conquered! You can build sentences like a pro now!",
                "Awesome! Another Japanese superpower added to your toolkit!"
            )
        )
        CompanionTrigger.COLLECTION_SAVED -> LocalizedLines(
            ru = listOf(
                "Класс! Своя колода пополнилась — обожаю личные коллекции!",
                "Сохранено! Твоя коллекция слов становится всё круче!"
            ),
            uz = listOf(
                "Zo‘r! Shaxsiy to‘plamingiz boyidi — o‘zingiz tuzgan kolodalar eng zo‘ri!",
                "Saqlandi! So‘zlar kolleksiyangiz tobora ajoyib bo‘lmoqda!"
            ),
            en = listOf(
                "Nice! Your custom deck just leveled up — personal collections rock!",
                "Saved! Your personal Japanese vault is looking sharper every day!"
            )
        )
    }
}
