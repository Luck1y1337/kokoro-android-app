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

/**
 * Exact 12-question Mock JLPT N5 practice from KOKORO-CONTENT.txt (apps/web/src/features/exam/questions.ts).
 */
object ExamCatalog {
    val sections: List<String> = listOf("lexicon", "grammar", "reading", "listen")
    const val DURATION_MS: Long = 600_000L // 10 minutes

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
}

data class RinClip(
    val key: String,
    val lessonSlug: String,
    val exampleIndex: Int,
    val text: String,
    val filename: String
)

/**
 * Exact 20 Rin audio clip index from KOKORO-CONTENT.txt (rin.json + docs/AUDIO-REVIEW.md).
 * Attribution: Rin · elevenlabs.io (free-plan noncommercial license only, unreviewed draft).
 * MP3 files are not embedded in this offline TXT/PNG package; playback is transparently deferred.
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
 * Exact 10 hiragana practice strokes (100x100 square) & follows() algorithm from strokes.ts.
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
     * Port of follows(points, guide) from strokes.ts (with slightly touch-friendly tolerance for fingers).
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
            if (best > 15f) return false
            cursor = index
        }
        val startDist = hypot((points.first().x - guide.first().x).toDouble(), (points.first().y - guide.first().y).toDouble()).toFloat()
        return cursor >= guide.size - 5 && startDist < 15f
    }
}
