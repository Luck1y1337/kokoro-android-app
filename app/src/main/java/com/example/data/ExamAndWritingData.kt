package com.example.data

import com.example.i18n.KokoroLocale
import kotlin.math.hypot

data class ExamQuestion(
    val section: String, // "lexicon" | "grammar" | "reading" | "listen"
    val prompt: String,
    val choices: List<String>,
    val answer: Int,
    val whyRu: String,
    val whyUz: String,
    val whyEn: String,
    val audioKey: String? = null,
    val transcript: String? = null
) {
    fun explanation(locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> whyRu
        KokoroLocale.UZ -> whyUz
        KokoroLocale.EN -> whyEn
    }
}

enum class ExamSetKind { FULL_MOCK, TOPIC_DRILL }

data class ExamSet(
    val id: String,
    val titleKey: String,
    val kind: ExamSetKind,
    val durationMs: Long,
    val questions: List<ExamQuestion>
)

/**
 * JLPT N5 Practice Center catalog:
 * - Mock #1 preserves the exact 12-question Mock JLPT N5 practice from KOKORO-CONTENT.txt.
 * - Mock #2 and Mock #3 add full 12-question N5 practice variants (all Listening clips map to real bundled Rin MP3s).
 * - Topic Drills allow focused practice per section (Vocabulary, Grammar, Reading, Listening).
 * Unofficial practice format for study preparation; not affiliated with Japan Foundation / JEES.
 */
object ExamCatalog {
    val sections: List<String> = listOf("lexicon", "grammar", "reading", "listen")
    const val DURATION_MS: Long = 600_000L // 10 minutes
    const val DRILL_DURATION_MS: Long = 300_000L // 5 minutes

    // Mock #1 — exact original 12 questions preserved untouched
    val questions: List<ExamQuestion> = listOf(
        ExamQuestion(
            section = "lexicon",
            prompt = "山 → ？",
            choices = listOf("かわ", "やま", "うみ", "そら"),
            answer = 1,
            whyRu = "山 читается やま и означает «гора».",
            whyUz = "山 «tog‘» degani, やま deb o‘qiladi.",
            whyEn = "山 means mountain and is read やま."
        ),
        ExamQuestion(
            section = "lexicon",
            prompt = "きのう → きょう → （　）",
            choices = listOf("あさ", "らいねん", "おととい", "あした"),
            answer = 3,
            whyRu = "Вчера, сегодня, завтра. Завтра — あした.",
            whyUz = "Kecha, bugun, ertaga. Ertaga — あした.",
            whyEn = "Yesterday, today, tomorrow. あした means tomorrow."
        ),
        ExamQuestion(
            section = "lexicon",
            prompt = "あついです。まどを（　）ください。",
            choices = listOf("あけて", "たべて", "よんで", "のんで"),
            answer = 0,
            whyRu = "Жарко. Просьба открыть окно — まどをあけてください。",
            whyUz = "Issiq. Derazani ochishni so‘rash uchun あけてください deyiladi.",
            whyEn = "It’s hot. あけてください asks someone to open the window."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "まいにち バス（　）学校へ 行きます。",
            choices = listOf("を", "が", "で", "に"),
            answer = 2,
            whyRu = "で обозначает способ передвижения. バスで — на автобусе.",
            whyUz = "で transport vositasini bildiradi. バスで — avtobusda.",
            whyEn = "で marks the means of transport. バスで means by bus."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "きのうは とても（　）。",
            choices = listOf("さむいです", "さむかったです", "さむくです", "さむいでした"),
            answer = 1,
            whyRu = "きのう означает «вчера». В прошедшем времени さむい становится さむかった.",
            whyUz = "きのう — kecha. さむい ning o‘tgan zamon shakli さむかった.",
            whyEn = "きのう means yesterday. The past form of さむい is さむかった."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "へやに ねこが 二ひき（　）。",
            choices = listOf("あります", "です", "します", "います"),
            answer = 3,
            whyRu = "Для живых существ используют います. В комнате две кошки.",
            whyUz = "Jonivorlar uchun います ishlatiladi. Xonada ikkita mushuk bor.",
            whyEn = "Use います for living creatures. There are two cats in the room."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "店は 十時に あきます。六時に しまります。何時に あきますか。",
            choices = listOf("十時", "六時", "八時", "四時"),
            answer = 0,
            whyRu = "あきます — открывается. Магазин открывается в десять.",
            whyUz = "あきます — ochiladi. Do‘kon soat o‘nda ochiladi.",
            whyEn = "あきます means opens. The shop opens at ten."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "月曜日に 本を 買いました。火曜日に 読みました。いつ 読みましたか。",
            choices = listOf("日曜日", "月曜日", "火曜日", "水曜日"),
            answer = 2,
            whyRu = "Книгу купили в понедельник, а прочитали во вторник (火曜日).",
            whyUz = "Kitob dushanba kuni sotib olindi va seshanba (火曜日) kuni o‘qildi.",
            whyEn = "The book was bought on Monday and read on Tuesday (火曜日)."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "りんごが 五つ あります。二つ 食べました。いま いくつ ありますか。",
            choices = listOf("二つ", "三つ", "四つ", "五つ"),
            answer = 1,
            whyRu = "Из пяти яблок съели два. Осталось три — 三つ.",
            whyUz = "Beshta olmadan ikkitasi yeyildi. Uchtasi (三つ) qoldi.",
            whyEn = "Two of five apples were eaten. Three (三つ) remain."
        ),
        ExamQuestion(
            section = "listen",
            prompt = "この人は 何を していますか。",
            choices = listOf("先生", "学生", "医者", "会社員"),
            answer = 1,
            whyRu = "Говорящий представляется студентом (学生).",
            whyUz = "Gapiruvchi o‘zini talaba (学生) deb tanishtiradi.",
            whyEn = "The speaker identifies as a student (学生).",
            audioKey = "introductions-0",
            transcript = "私は学生です。"
        ),
        ExamQuestion(
            section = "listen",
            prompt = "これは だれの 本ですか。",
            choices = listOf("先生の本", "友だちの本", "森さんの本", "話している人の本"),
            answer = 3,
            whyRu = "私の本 — «моя книга». Она принадлежит говорящему.",
            whyUz = "私の本 — «mening kitobim». Kitob gapiruvchiga tegishli.",
            whyEn = "私の本 means my book. It belongs to the speaker.",
            audioKey = "things-0",
            transcript = "これは私の本です。"
        ),
        ExamQuestion(
            section = "listen",
            prompt = "何を たのみましたか。",
            choices = listOf("水とパン", "お茶とパン", "水とごはん", "お茶とごはん"),
            answer = 0,
            whyRu = "と соединяет два предмета заказа — воду и хлеб.",
            whyUz = "と ikkita buyurtmani bog‘laydi — suv va non.",
            whyEn = "と links the two items ordered, water and bread.",
            audioKey = "cafe-1",
            transcript = "水とパンをください。"
        )
    )

    val mock2Questions: List<ExamQuestion> = listOf(
        ExamQuestion(
            section = "lexicon",
            prompt = "電車 → ？",
            choices = listOf("じどうしゃ", "でんしゃ", "じてんしゃ", "ひこうき"),
            answer = 1,
            whyRu = "電車 читается でんしゃ и означает «поезд / электричка».",
            whyUz = "電車 — でんしゃ deb o‘qiladi, «poyezd» degani.",
            whyEn = "電車 is read でんしゃ and means train."
        ),
        ExamQuestion(
            section = "lexicon",
            prompt = "あしたは 雨が（　）でしょう。",
            choices = listOf("ふります", "のみます", "みます", "よみます"),
            answer = 0,
            whyRu = "Для дождя и снега используют глагол ふります (идти — об осадках).",
            whyUz = "Yomg‘ir va qor yog‘ishi uchun ふります ishlatiladi.",
            whyEn = "ふります is used for rain or snow falling."
        ),
        ExamQuestion(
            section = "lexicon",
            prompt = "図書館で 本を（　）。",
            choices = listOf("かいます", "かります", "たべます", "あけます"),
            answer = 1,
            whyRu = "В библиотеке книги берут на время — かります.",
            whyUz = "Kutubxonadan kitob qarzga olinadi — かります.",
            whyEn = "At a library you borrow books — かります."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "写真を とって（　）いいですか。",
            choices = listOf("は", "が", "も", "を"),
            answer = 2,
            whyRu = "Конструкция разрешения: ～ても いいですか («можно ли...»).",
            whyUz = "Ruxsat so‘rash qolipi: ～ても いいですか («mumkinmi?»).",
            whyEn = "Permission pattern is ～ても いいですか (May I...?)."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "日本へ（　）ことが あります。",
            choices = listOf("行く", "行った", "行って", "行かない"),
            answer = 1,
            whyRu = "Опыт выражается через форму прошедшего времени た + ことがあります.",
            whyUz = "Tajriba た-shakl + ことがあります orqali ifodalanadi.",
            whyEn = "Past experience uses the た-form + ことがあります."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "あした 雨が ふったら、家に（　）。",
            choices = listOf("います", "あります", "いきました", "いました"),
            answer = 0,
            whyRu = "Будущее действие при условии «если пойдёт дождь» — останусь дома (います).",
            whyUz = "«Agar yomg‘ir yog‘sa» sharti bilan kelajakdagi holat — uyda qolaman (います).",
            whyEn = "Future result of a conditional ('if it rains tomorrow'): I will stay home (います)."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "田中さんは 毎朝 六時に 起きます。七時に 電車で 会社へ 行きます。何時に 会社へ 行きますか。",
            choices = listOf("六時", "七時", "八時", "九時"),
            answer = 1,
            whyRu = "В тексте сказано: 七時に 電車で 会社へ 行きます — в семь часов.",
            whyUz = "Matnda 七時に 会社へ 行きます — soat yettida deyilgan.",
            whyEn = "The text says 七時に 会社へ 行きます — at seven o’clock."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "この カメラは 軽くて 使いやすいです。でも、すこし 高いです。カメラは どうですか。",
            choices = listOf("重いです", "安いです", "軽くて 高いです", "使いにくいです"),
            answer = 2,
            whyRu = "Камера лёгкая (軽い), удобная, но немного дорогая (高い).",
            whyUz = "Kamera yengil (軽い) va qulay, ammo biroz qimmat (高い).",
            whyEn = "The camera is light (軽い) and easy to use, yet a bit expensive (高い)."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "日曜日に 友だちと 映画を 見たり、買い物を したり しました。日曜日に 何を しましたか。",
            choices = listOf("仕事だけ", "映画と 買い物", "旅行", "テスト"),
            answer = 1,
            whyRu = "～たり～たりしました перечисляет занятия: смотрели фильм (映画) и ходили за покупками (買い物).",
            whyUz = "～たり～たりしました: kino ko‘rish (映画) va xarid qilish (買い物).",
            whyEn = "～たり～たりしました lists activities: watching a movie and shopping."
        ),
        ExamQuestion(
            section = "listen",
            prompt = "この人は 何時に 起きますか。",
            choices = listOf("六時", "七時", "八時", "十時"),
            answer = 1,
            whyRu = "七時に起きます — «Встаю в семь часов».",
            whyUz = "七時に起きます — «Soat yettida uyg‘onaman».",
            whyEn = "七時に起きます means 'I wake up at seven.'",
            audioKey = "hours-0",
            transcript = "七時に起きます。"
        ),
        ExamQuestion(
            section = "listen",
            prompt = "何で 学校へ 行きますか。",
            choices = listOf("バス", "自転車", "電車", "車"),
            answer = 2,
            whyRu = "電車で学校へ行きます — «Еду в школу на поезде».",
            whyUz = "電車で学校へ行きます — «Maktabga poyezdda boraman».",
            whyEn = "電車で学校へ行きます means 'I go to school by train.'",
            audioKey = "travel-1",
            transcript = "電車で学校へ行きます。"
        ),
        ExamQuestion(
            section = "listen",
            prompt = "公園に 何が いますか。",
            choices = listOf("犬", "猫", "鳥", "人"),
            answer = 1,
            whyRu = "公園に猫がいます — «В парке есть кошка».",
            whyUz = "公園に猫がいます — «Bog‘da mushuk bor».",
            whyEn = "公園に猫がいます means 'There is a cat in the park.'",
            audioKey = "location-0",
            transcript = "公園に猫がいます。"
        )
    )

    val mock3Questions: List<ExamQuestion> = listOf(
        ExamQuestion(
            section = "lexicon",
            prompt = "病院 → ？",
            choices = listOf("びょういん", "びよういん", "ぎんこう", "ゆうびんきょく"),
            answer = 0,
            whyRu = "病院 читается びょういん («больница»). Не путайте с びよういん (салон красоты).",
            whyUz = "病院 — びょういん («kasalxona»). びよういん (go‘zallik saloni) bilan adashtirmang.",
            whyEn = "病院 is read びょういん (hospital), distinct from びよういん (hair salon)."
        ),
        ExamQuestion(
            section = "lexicon",
            prompt = "ここで たばこを（　）は いけません。",
            choices = listOf("すって", "のんで", "きて", "かいて"),
            answer = 0,
            whyRu = "Курить — たばこを すいます (て-форма: すって).",
            whyUz = "Chekish — たばこを すいます (て-shakl: すって).",
            whyEn = "To smoke is たばこを すいます (て-form: すって)."
        ),
        ExamQuestion(
            section = "lexicon",
            prompt = "しゅみは ピアノを（　）ことです。",
            choices = listOf("ひく", "きく", "みる", "あるく"),
            answer = 0,
            whyRu = "Играть на пианино/гитаре — ひく (弾く).",
            whyUz = "Pianino/gitara chalish — ひく.",
            whyEn = "To play piano or stringed instruments is ひく."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "私は 日本語を 話す（　）が できます。",
            choices = listOf("もの", "こと", "とき", "ひと"),
            answer = 1,
            whyRu = "Способность: словарная форма глагола + ことができます.",
            whyUz = "Qobiliyat: lug‘at shaklidagi fe’l + ことができます.",
            whyEn = "Ability pattern: dictionary-form verb + ことができます."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "あしたは テストですから、勉強（　）なければなりません。",
            choices = listOf("し", "す", "して", "した"),
            answer = 0,
            whyRu = "От основы ない-формы しない убираем い → しなければなりません («нужно учиться»).",
            whyUz = "しない dan い tushirilib しなければなりません («o‘qish shart») yasaladi.",
            whyEn = "From ない-form しない, drop い → しなければなりません (must study)."
        ),
        ExamQuestion(
            section = "grammar",
            prompt = "コーヒーと お茶と どちら（　）好きですか。",
            choices = listOf("を", "に", "が", "で"),
            answer = 2,
            whyRu = "При сравнении двух вещей перед 好き/いい ставится частица が.",
            whyUz = "Ikki narsani taqqoslaganda 好き/いい oldidan が qo‘yiladi.",
            whyEn = "When comparing two items with どちら, mark the choice with が."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "あしたは 友達の たんじょうびです。花と ケーキを 買いました。だれに あげますか。",
            choices = listOf("先生", "友達", "家族", "医者"),
            answer = 1,
            whyRu = "День рождения у друга (友達のたんじょうび), значит подарок для друга.",
            whyUz = "Do‘stining tug‘ilgan kuni (友達のたんじょうび), demak sovg‘a do‘sti uchun.",
            whyEn = "Tomorrow is a friend’s birthday (友達), so the gift is for the friend."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "図書館では 静かに してください。食べ物を 食べては いけません。図書館で しても いいことは 何ですか。",
            choices = listOf("パンを食べる", "大きい声で話す", "静かに本を読む", "電話をかける"),
            answer = 2,
            whyRu = "В библиотеке нужно соблюдать тишину (静かに) и нельзя есть — можно тихо читать книги.",
            whyUz = "Kutubxonada jim bo‘lish kerak va ovqatlanish mumkin emas — jim kitob o‘qish mumkin.",
            whyEn = "You must be quiet and not eat — reading quietly is allowed."
        ),
        ExamQuestion(
            section = "reading",
            prompt = "きのう 雨が 降りましたから、公園へ 行きませんでした。うちで 音楽を 聞きました。きのう 何を しましたか。",
            choices = listOf("公園へ 行った", "うちで 音楽を 聞いた", "海へ 行った", "映画を 見た"),
            answer = 1,
            whyRu = "Из-за дождя в парк не пошли, а слушали музыку дома (うちで音楽を聞きました).",
            whyUz = "Yomg‘ir sababli bog‘ga bormay, uyda musiqa tingladi (うちで音楽を聞きました).",
            whyEn = "Because it rained, they didn’t go to the park and listened to music at home."
        ),
        ExamQuestion(
            section = "listen",
            prompt = "どこで 朝ご飯を 食べますか。",
            choices = listOf("うち", "公園", "学校", "駅"),
            answer = 2,
            whyRu = "学校で朝ご飯を食べます — «Завтракаю в школе».",
            whyUz = "学校で朝ご飯を食べます — «Maktabda nonushta qilaman».",
            whyEn = "学校で朝ご飯を食べます means 'I eat breakfast at school.'",
            audioKey = "meals-1",
            transcript = "学校で朝ご飯を食べます。"
        ),
        ExamQuestion(
            section = "listen",
            prompt = "友達に 何を あげますか。",
            choices = listOf("本", "花", "お茶", "パン"),
            answer = 1,
            whyRu = "友達に花をあげます — «Дарю другу цветы».",
            whyUz = "友達に花をあげます — «Do‘stimga gul sovg‘a qilaman».",
            whyEn = "友達に花をあげます means 'I give flowers to a friend.'",
            audioKey = "gifts-0",
            transcript = "友達に花をあげます。"
        ),
        ExamQuestion(
            section = "listen",
            prompt = "この人は 何が 好きですか。",
            choices = listOf("料理", "スポーツ", "音楽", "映画"),
            answer = 2,
            whyRu = "音楽が好きです — «Люблю музыку».",
            whyUz = "音楽が好きです — «Musiqani yaxshi ko‘raman».",
            whyEn = "音楽が好きです means 'I like music.'",
            audioKey = "hobbies-0",
            transcript = "音楽が好きです。"
        )
    )

    val sets: List<ExamSet> by lazy {
        val allPool = questions + mock2Questions + mock3Questions
        listOf(
            ExamSet("mock-1", "examMock1", ExamSetKind.FULL_MOCK, DURATION_MS, questions),
            ExamSet("mock-2", "examMock2", ExamSetKind.FULL_MOCK, DURATION_MS, mock2Questions),
            ExamSet("mock-3", "examMock3", ExamSetKind.FULL_MOCK, DURATION_MS, mock3Questions),
            ExamSet("drill-lexicon", "examDrillLexicon", ExamSetKind.TOPIC_DRILL, DRILL_DURATION_MS, allPool.filter { it.section == "lexicon" }),
            ExamSet("drill-grammar", "examDrillGrammar", ExamSetKind.TOPIC_DRILL, DRILL_DURATION_MS, allPool.filter { it.section == "grammar" }),
            ExamSet("drill-reading", "examDrillReading", ExamSetKind.TOPIC_DRILL, DRILL_DURATION_MS, allPool.filter { it.section == "reading" }),
            ExamSet("drill-listen", "examDrillListen", ExamSetKind.TOPIC_DRILL, DRILL_DURATION_MS, allPool.filter { it.section == "listen" })
        )
    }

    fun setById(id: String): ExamSet = sets.firstOrNull { it.id == id } ?: sets.first()
}

data class RinClip(
    val key: String,
    val lessonSlug: String,
    val exampleIndex: Int,
    val text: String,
    val filename: String
)

/**
 * Exact 20 Rin audio clip index from KOKORO-CONTENT.txt (rin.json).
 * Attribution: Rin · elevenlabs.io (free-plan noncommercial license only).
 * All 20 MP3 files are bundled offline in res/raw/voice_*.mp3 and played natively via RinAudioPlayer.
 */
object RinAudioCatalog {
    val clips: List<RinClip> = listOf(
        RinClip("introductions-0", "introductions", 0, "私は学生です。", "introductions-0.mp3"),
        RinClip("introductions-1", "introductions", 1, "森さんは医者ですか。", "introductions-1.mp3"),
        RinClip("things-0", "things", 0, "これは私の本です。", "things-0.mp3"),
        RinClip("things-1", "things", 1, "これは誰のかばんですか。", "things-1.mp3"),
        RinClip("cafe-0", "cafe", 0, "お茶をください。", "cafe-0.mp3"),
        RinClip("cafe-1", "cafe", 1, "水とパンをください。", "cafe-1.mp3"),
        RinClip("hours-0", "hours", 0, "七時に起きます。", "hours-0.mp3"),
        RinClip("hours-1", "hours", 1, "十時に寝ます。", "hours-1.mp3"),
        RinClip("travel-0", "travel", 0, "学校へ行きます。", "travel-0.mp3"),
        RinClip("travel-1", "travel", 1, "電車で学校へ行きます。", "travel-1.mp3"),
        RinClip("meals-0", "meals", 0, "牛乳を飲みます。", "meals-0.mp3"),
        RinClip("meals-1", "meals", 1, "学校で朝ご飯を食べます。", "meals-1.mp3"),
        RinClip("gifts-0", "gifts", 0, "友達に花をあげます。", "gifts-0.mp3"),
        RinClip("gifts-1", "gifts", 1, "友達に本をもらいます。", "gifts-1.mp3"),
        RinClip("town-0", "town", 0, "静かな町です。", "town-0.mp3"),
        RinClip("town-1", "town", 1, "広い公園です。", "town-1.mp3"),
        RinClip("hobbies-0", "hobbies", 0, "音楽が好きです。", "hobbies-0.mp3"),
        RinClip("hobbies-1", "hobbies", 1, "友達は料理が上手です。", "hobbies-1.mp3"),
        RinClip("location-0", "location", 0, "公園に猫がいます。", "location-0.mp3"),
        RinClip("location-1", "location", 1, "学校に机があります。", "location-1.mp3")
    )
}

data class StrokePoint(val x: Float, val y: Float)

data class KanaItem(
    val glyph: String,
    val romaji: String,
    val strokePaths: List<String>
) {
    val guides: List<List<StrokePoint>> by lazy {
        strokePaths.map { KanaStrokeMath.sampleSvgPath(it) }
    }
}

/**
 * Exact 10 original hiragana practice strokes (100x100 square) & follows() algorithm from strokes.ts.
 * Preserved for backward compatibility; Writing Studio 2.0 uses WritingCatalog (full 46+46+20+30).
 */
object KanaWritingCatalog {
    val items: List<KanaItem> = listOf(
        KanaItem("い", "i", listOf("M20 24 C17 58 29 91 40 61", "M63 27 Q79 41 82 62")),
        KanaItem("う", "u", listOf("M39 12 Q49 16 60 17", "M24 42 C85 11 82 69 42 88")),
        KanaItem("く", "ku", listOf("M65 12 Q49 32 29 47 Q27 50 31 53 Q52 69 67 88")),
        KanaItem("こ", "ko", listOf("M28 26 Q50 23 72 25", "M23 61 Q14 81 80 73")),
        KanaItem("し", "shi", listOf("M32 14 C36 42 11 114 79 61")),
        KanaItem("つ", "tsu", listOf("M12 37 C95 4 116 66 39 78")),
        KanaItem(
            "に",
            "ni",
            listOf(
                "M22 16 Q14 50 20 80 L27 65",
                "M43 32 Q60 27 78 29",
                "M42 59 Q36 77 82 71"
            )
        ),
        KanaItem("の", "no", listOf("M53 25 C47 54 26 95 17 64 C4 18 74 5 83 43 Q92 78 56 84")),
        KanaItem("へ", "he", listOf("M10 54 Q20 47 36 30 Q40 27 46 33 Q68 56 90 67")),
        KanaItem("り", "ri", listOf("M32 15 Q27 38 33 53 L39 42", "M65 13 Q77 68 40 88"))
    )
}

object KanaStrokeMath {
    private val tokenRegex = Regex("[MLQC]|-?\\d+(?:\\.\\d+)?")

    /**
     * Samples M/L/Q/C SVG path commands into evenly-distributed 100x100 guide points.
     */
    fun sampleSvgPath(pathData: String, samplesPerSegment: Int = 24): List<StrokePoint> {
        val tokens = tokenRegex.findAll(pathData).map { it.value }.toList()
        val points = mutableListOf<StrokePoint>()
        var i = 0
        var cx = 0f
        var cy = 0f
        while (i < tokens.size) {
            when (val cmd = tokens[i++]) {
                "M" -> {
                    cx = tokens[i++].toFloat()
                    cy = tokens[i++].toFloat()
                    points.add(StrokePoint(cx, cy))
                }
                "L" -> {
                    val x1 = tokens[i++].toFloat()
                    val y1 = tokens[i++].toFloat()
                    for (s in 1..samplesPerSegment) {
                        val t = s.toFloat() / samplesPerSegment
                        points.add(StrokePoint(cx + (x1 - cx) * t, cy + (y1 - cy) * t))
                    }
                    cx = x1
                    cy = y1
                }
                "Q" -> {
                    val x1 = tokens[i++].toFloat()
                    val y1 = tokens[i++].toFloat()
                    val x2 = tokens[i++].toFloat()
                    val y2 = tokens[i++].toFloat()
                    for (s in 1..samplesPerSegment) {
                        val t = s.toFloat() / samplesPerSegment
                        val mt = 1f - t
                        val x = mt * mt * cx + 2f * mt * t * x1 + t * t * x2
                        val y = mt * mt * cy + 2f * mt * t * y1 + t * t * y2
                        points.add(StrokePoint(x, y))
                    }
                    cx = x2
                    cy = y2
                }
                "C" -> {
                    val x1 = tokens[i++].toFloat()
                    val y1 = tokens[i++].toFloat()
                    val x2 = tokens[i++].toFloat()
                    val y2 = tokens[i++].toFloat()
                    val x3 = tokens[i++].toFloat()
                    val y3 = tokens[i++].toFloat()
                    for (s in 1..samplesPerSegment) {
                        val t = s.toFloat() / samplesPerSegment
                        val mt = 1f - t
                        val x = mt * mt * mt * cx + 3f * mt * mt * t * x1 + 3f * mt * t * t * x2 + t * t * t * x3
                        val y = mt * mt * mt * cy + 3f * mt * mt * t * y1 + 3f * mt * t * t * y2 + t * t * t * y3
                        points.add(StrokePoint(x, y))
                    }
                    cx = x3
                    cy = y3
                }
                else -> Unit
            }
        }
        return points
    }

    /**
     * Port of follows(points, guide) from strokes.ts (with touch-friendly tolerance for fingers).
     */
    fun follows(points: List<StrokePoint>, guide: List<StrokePoint>): Boolean {
        if (points.size < 3 || guide.size < 2) return false
        var cursor = 0
        for (point in points) {
            var best = Float.POSITIVE_INFINITY
            var index = cursor
            val limit = minOf(cursor + 12, guide.size)
            for (i in cursor until limit) {
                val dist = hypot((point.x - guide[i].x).toDouble(), (point.y - guide[i].y).toDouble()).toFloat()
                if (dist < best) {
                    index = i
                    best = dist
                }
            }
            if (best > 16f) return false
            cursor = index
        }
        val startDist = hypot((points.first().x - guide.first().x).toDouble(), (points.first().y - guide.first().y).toDouble()).toFloat()
        return cursor >= guide.size - 5 && startDist < 16f
    }
}
