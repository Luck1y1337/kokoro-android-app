package com.example.data

import com.example.i18n.KokoroLocale

enum class WritingCategory(val key: String) {
    HIRAGANA("writingCatHiragana"),
    KATAKANA("writingCatKatakana"),
    DAKUTEN("writingCatDakuten"),
    KANJI("writingCatKanji")
}

data class WritingCharacter(
    val glyph: String,
    val romaji: String,
    val category: WritingCategory,
    val strokePaths: List<String>,
    val meaningRu: String = "",
    val meaningUz: String = "",
    val meaningEn: String = "",
    val readingHint: String = ""
) {
    val guides: List<List<StrokePoint>> by lazy {
        strokePaths.map { KanaStrokeMath.sampleSvgPath(it) }
    }

    fun meaning(locale: KokoroLocale): String = when (locale) {
        KokoroLocale.RU -> meaningRu
        KokoroLocale.UZ -> meaningUz
        KokoroLocale.EN -> meaningEn
    }
}

/**
 * Writing Studio 2.0 catalog:
 * - Full 46 basic Hiragana (preserving exact 10 original strokes from strokes.ts)
 * - Full 46 basic Katakana
 * - Dakuten / Handakuten & Yoon reference & tracing pack (20 core voiced/yoon characters)
 * - 30 Starter JLPT N5 Kanji with multi-stroke order guides on a 100x100 grid.
 */
object WritingCatalog {

    val hiragana46: List<WritingCharacter> = listOf(
        // a-row
        h("あ", "a", listOf("M24 28 Q50 25 76 26", "M48 14 Q45 50 47 82", "M66 40 C58 76 18 88 22 62 C26 42 78 40 78 68 Q78 84 56 88")),
        h("い", "i", listOf("M20 24 C17 58 29 91 40 61", "M63 27 Q79 41 82 62")),
        h("う", "u", listOf("M39 12 Q49 16 60 17", "M24 42 C85 11 82 69 42 88")),
        h("え", "e", listOf("M36 16 Q49 20 62 21", "M24 40 L70 36 L24 80 Q50 56 64 76 Q74 84 84 78")),
        h("お", "o", listOf("M20 30 Q44 27 64 28", "M40 14 L40 76 C22 86 18 60 44 52 C74 44 82 78 58 86", "M72 20 Q80 26 84 34")),
        // ka-row
        h("か", "ka", listOf("M20 40 C52 34 62 46 50 82 L40 72", "M44 16 Q36 52 20 82", "M72 28 Q82 40 86 56")),
        h("き", "ki", listOf("M24 30 Q50 26 76 24", "M22 48 Q50 44 78 42", "M44 14 Q52 44 62 66", "M28 70 Q44 88 72 82")),
        h("く", "ku", listOf("M65 12 Q49 32 29 47 Q27 50 31 53 Q52 69 67 88")),
        h("け", "ke", listOf("M24 18 Q18 52 24 82 L32 68", "M46 36 Q64 34 82 32", "M66 16 Q66 56 54 86")),
        h("こ", "ko", listOf("M28 26 Q50 23 72 25", "M23 61 Q14 81 80 73")),
        // sa-row
        h("さ", "sa", listOf("M22 36 Q52 32 80 28", "M46 16 Q54 42 64 62", "M28 68 Q46 88 74 82")),
        h("し", "shi", listOf("M32 14 C36 42 11 114 79 61")),
        h("す", "su", listOf("M18 30 Q50 27 84 26", "M58 14 L58 58 C46 72 34 52 50 46 C64 42 66 72 44 88")),
        h("せ", "se", listOf("M16 44 Q50 40 84 36", "M66 18 Q66 44 60 62", "M36 20 L36 70 Q36 84 74 82")),
        h("そ", "so", listOf("M32 22 L66 20 L26 52 L78 48 C46 56 40 86 72 86")),
        // ta-row
        h("た", "ta", listOf("M20 32 Q38 30 56 26", "M38 14 Q30 52 20 84", "M52 48 Q66 44 80 46", "M50 72 Q62 84 82 80")),
        h("ち", "chi", listOf("M22 32 Q48 28 74 26", "M44 14 Q38 38 32 58 C56 44 82 58 72 76 Q62 88 42 86")),
        h("つ", "tsu", listOf("M12 37 C95 4 116 66 39 78")),
        h("て", "te", listOf("M18 28 Q50 24 80 24 C44 42 36 84 72 82")),
        h("と", "to", listOf("M38 16 Q42 36 48 52", "M74 36 C32 48 26 84 78 80")),
        // na-row
        h("な", "na", listOf("M18 30 Q36 28 52 26", "M36 14 Q28 46 20 72", "M64 26 Q74 32 82 38", "M58 46 L58 78 C44 88 30 74 44 68 Q62 66 76 78")),
        h("に", "ni", listOf("M22 16 Q14 50 20 80 L27 65", "M43 32 Q60 27 78 29", "M42 59 Q36 77 82 71")),
        h("ぬ", "nu", listOf("M32 22 Q36 56 54 78", "M62 20 C50 68 18 82 22 58 C26 36 82 36 80 68 C78 86 58 84 62 72 Q70 68 82 80")),
        h("ね", "ne", listOf("M34 14 L34 86", "M16 36 L44 32 L18 68 C48 40 76 34 76 68 C76 86 56 84 62 72 Q70 68 84 78")),
        h("の", "no", listOf("M53 25 C47 54 26 95 17 64 C4 18 74 5 83 43 Q92 78 56 84")),
        // ha-row
        h("は", "ha", listOf("M22 18 Q16 50 22 82 L30 68", "M44 36 Q62 34 80 32", "M66 18 L66 76 C52 88 38 74 52 68 Q68 66 84 78")),
        h("ひ", "hi", listOf("M18 28 Q32 24 40 24 C20 56 28 84 52 82 C72 80 76 54 66 26 Q74 44 84 56")),
        h("ふ", "fu", listOf("M44 16 Q52 22 58 26", "M44 40 C66 48 64 78 44 82", "M22 62 Q18 72 24 80", "M74 58 Q82 66 86 76")),
        h("へ", "he", listOf("M10 54 Q20 47 36 30 Q40 27 46 33 Q68 56 90 67")),
        h("ほ", "ho", listOf("M22 18 Q16 50 22 82 L30 68", "M44 26 Q62 24 80 22", "M44 46 Q62 44 80 42", "M64 26 L64 76 C50 88 38 74 52 68 Q68 66 84 78")),
        // ma-row
        h("ま", "ma", listOf("M24 28 Q50 26 78 24", "M28 48 Q50 46 74 44", "M52 14 L52 76 C36 88 26 72 42 66 Q62 66 80 78")),
        h("み", "mi", listOf("M24 28 L52 24 L36 74 C20 82 18 62 36 60 Q64 58 84 72", "M76 42 Q74 68 62 86")),
        h("む", "mu", listOf("M20 30 Q38 28 56 26", "M38 14 L38 64 C24 72 22 52 36 52 L36 78 Q58 88 76 74", "M70 28 Q80 34 86 42")),
        h("め", "me", listOf("M32 22 Q36 56 54 78", "M62 20 C50 68 18 82 22 58 C26 36 82 36 80 68 Q78 86 58 86")),
        h("も", "mo", listOf("M46 14 L38 68 Q38 86 64 84 Q80 82 78 64", "M24 34 Q46 32 68 30", "M22 54 Q46 52 70 50")),
        // ya-row
        h("や", "ya", listOf("M18 46 C48 26 84 30 80 56 Q76 72 60 66", "M54 16 Q62 22 68 28", "M34 22 Q44 54 56 86")),
        h("ゆ", "yu", listOf("M24 24 Q20 56 28 76 C44 42 82 34 80 62 Q78 80 56 80", "M56 16 Q58 54 48 86")),
        h("よ", "yo", listOf("M50 32 Q66 30 80 28", "M50 16 L50 76 C34 88 22 72 40 66 Q60 66 80 78")),
        // ra-row
        h("ら", "ra", listOf("M38 14 Q50 20 62 24", "M32 34 L28 60 C54 42 82 54 74 74 Q64 88 40 86")),
        h("り", "ri", listOf("M32 15 Q27 38 33 53 L39 42", "M65 13 Q77 68 40 88")),
        h("る", "ru", listOf("M30 20 L64 18 L28 54 C54 40 82 50 78 72 C74 88 42 88 46 74 Q54 68 66 82")),
        h("れ", "re", listOf("M34 14 L34 86", "M16 36 L44 32 L18 68 C48 40 72 34 72 72 Q74 86 86 78")),
        h("ろ", "ro", listOf("M30 20 L66 18 L28 54 C56 40 82 52 76 74 Q66 88 40 86")),
        // wa-row + n
        h("わ", "wa", listOf("M34 14 L34 86", "M16 36 L44 32 L18 68 C50 38 82 40 80 68 Q78 86 56 86")),
        h("を", "wo", listOf("M24 28 Q50 26 76 24", "M48 14 Q42 36 32 54 Q52 46 66 56 L58 72", "M76 48 C34 56 26 84 78 84")),
        h("ん", "n", listOf("M50 16 Q36 52 22 82 Q44 50 56 64 Q64 84 82 76"))
    )

    val katakana46: List<WritingCharacter> = listOf(
        // a-row
        k("ア", "a", listOf("M20 26 L80 24 L58 48", "M50 40 Q48 68 28 86")),
        k("イ", "i", listOf("M68 18 Q48 42 22 58", "M54 40 L54 86")),
        k("ウ", "u", listOf("M50 14 L50 28", "M24 28 L24 48", "M24 30 L78 28 Q72 64 38 86")),
        k("エ", "e", listOf("M24 28 L76 28", "M50 28 L50 76", "M18 76 L82 76")),
        k("オ", "o", listOf("M20 34 L82 34", "M58 16 L58 84 L46 74", "M58 34 Q42 58 20 74")),
        // ka-row
        k("カ", "ka", listOf("M22 36 L76 34 Q72 72 62 84 L52 74", "M48 16 Q44 56 24 84")),
        k("キ", "ki", listOf("M22 34 L76 28", "M18 56 L82 50", "M44 14 L56 86")),
        k("ク", "ku", listOf("M46 16 Q36 38 22 52", "M42 28 L76 26 Q66 64 32 86")),
        k("ケ", "ke", listOf("M42 16 Q34 38 22 52", "M36 34 L82 32", "M58 34 Q56 66 36 86")),
        k("コ", "ko", listOf("M24 28 L76 28 L76 76", "M24 76 L76 76")),
        // sa-row
        k("サ", "sa", listOf("M18 38 L82 38", "M36 20 L36 58", "M64 16 Q64 62 42 86")),
        k("シ", "shi", listOf("M26 24 L38 32", "M20 44 L32 52", "M24 80 Q56 66 82 34")),
        k("ス", "su", listOf("M24 26 L74 26 Q56 62 22 84", "M56 54 L82 82")),
        k("セ", "se", listOf("M18 44 L80 34 L62 56", "M36 18 L36 74 Q36 82 78 80")),
        k("ソ", "so", listOf("M26 22 L38 42", "M76 22 Q64 60 32 84")),
        // ta-row
        k("タ", "ta", listOf("M46 16 Q36 36 22 52", "M42 28 L76 26 Q62 64 28 86", "M38 46 L58 60")),
        k("チ", "chi", listOf("M68 18 Q48 24 28 28", "M18 48 L82 48", "M52 24 Q52 64 34 86")),
        k("ツ", "tsu", listOf("M24 24 L32 42", "M46 20 L54 38", "M78 24 Q64 62 34 84")),
        k("テ", "te", listOf("M26 24 L74 24", "M18 46 L82 46", "M52 46 Q50 70 34 86")),
        k("ト", "to", listOf("M42 16 L42 86", "M42 42 L74 58")),
        // na-row
        k("ナ", "na", listOf("M18 38 L82 38", "M52 16 Q52 62 32 86")),
        k("ニ", "ni", listOf("M26 32 L74 32", "M18 72 L82 72")),
        k("ヌ", "nu", listOf("M24 26 L76 26 Q58 62 24 84", "M36 44 L74 74")),
        k("ネ", "ne", listOf("M50 14 L50 26", "M22 32 L76 30 Q52 54 20 72", "M50 48 L50 86", "M52 52 L80 70")),
        k("ノ", "no", listOf("M70 18 Q54 58 24 84")),
        // ha-row
        k("ハ", "ha", listOf("M38 28 Q30 58 18 80", "M60 28 Q70 58 84 80")),
        k("ヒ", "hi", listOf("M32 46 L76 36", "M32 18 L32 74 Q32 82 78 80")),
        k("フ", "fu", listOf("M22 28 L78 26 Q66 64 32 84")),
        k("ヘ", "he", listOf("M12 56 L38 30 L88 68")),
        k("ホ", "ho", listOf("M18 36 L82 36", "M50 16 L50 84 L40 74", "M32 52 Q24 68 18 78", "M68 52 Q76 68 82 78")),
        // ma-row
        k("マ", "ma", listOf("M20 28 L80 26 L54 58", "M38 50 L62 78")),
        k("ミ", "mi", listOf("M28 24 L70 32", "M26 48 L72 56", "M22 72 L78 82")),
        k("ム", "mu", listOf("M50 18 L24 76 L76 70", "M66 56 L82 82")),
        k("メ", "me", listOf("M68 18 Q52 56 24 84", "M32 38 L74 68")),
        k("モ", "mo", listOf("M24 28 L76 28", "M18 50 L82 50", "M48 28 L48 76 Q48 82 78 80")),
        // ya-row
        k("ヤ", "ya", listOf("M18 44 L82 32 L62 56", "M38 18 L54 86")),
        k("ユ", "yu", listOf("M24 30 L72 30 L64 74", "M16 74 L84 74")),
        k("ヨ", "yo", listOf("M24 26 L76 26 L76 78", "M26 52 L74 52", "M24 78 L76 78")),
        // ra-row
        k("ラ", "ra", listOf("M28 22 L72 22", "M20 42 L78 40 Q68 70 36 86")),
        k("リ", "ri", listOf("M32 20 L32 56", "M68 18 Q68 62 44 86")),
        k("ル", "ru", listOf("M34 22 Q32 60 18 82", "M56 18 L56 80 Q72 72 84 56")),
        k("レ", "re", listOf("M32 18 L32 82 Q60 72 82 48")),
        k("ロ", "ro", listOf("M24 26 L24 78", "M24 26 L76 26 L76 78", "M24 78 L76 78")),
        // wa-row + n
        k("ワ", "wa", listOf("M24 24 L24 52", "M24 26 L78 26 Q70 64 38 86")),
        k("ヲ", "wo", listOf("M22 26 L78 26 Q66 64 32 84", "M24 48 L70 48")),
        k("ン", "n", listOf("M24 26 L42 38", "M22 78 Q56 66 82 32"))
    )

    val dakutenAndYoon: List<WritingCharacter> = listOf(
        d("が", "ga", listOf("M20 42 C50 36 58 48 48 82 L38 72", "M42 18 Q34 52 20 82", "M66 30 Q74 42 78 56", "M74 16 L80 24", "M84 14 L90 22"), "か + ゛ (voiced)"),
        d("ぎ", "gi", listOf("M22 32 Q46 28 70 26", "M20 50 Q46 46 72 44", "M42 16 Q50 44 58 66", "M28 72 Q44 86 68 82", "M76 16 L82 24", "M84 14 L90 22"), "き + ゛"),
        d("ぐ", "gu", listOf("M60 14 Q44 34 26 48 Q24 50 28 54 Q48 70 62 86", "M74 18 L80 26", "M82 14 L88 22"), "く + ゛"),
        d("げ", "ge", listOf("M22 18 Q16 52 22 82 L28 68", "M42 38 Q58 36 74 34", "M60 18 Q60 56 48 86", "M76 16 L82 24", "M84 14 L90 22"), "け + ゛"),
        d("ご", "go", listOf("M24 28 Q46 25 68 27", "M22 62 Q16 80 76 74", "M74 14 L80 22", "M84 12 L90 20"), "こ + ゛"),
        d("ざ", "za", listOf("M20 38 Q48 34 74 30", "M42 18 Q50 44 60 62", "M26 70 Q44 86 70 82", "M76 16 L82 24", "M84 14 L90 22"), "さ + ゛"),
        d("じ", "ji", listOf("M30 16 C34 44 12 108 74 62", "M72 18 L78 26", "M82 14 L88 22"), "し + ゛"),
        d("ず", "zu", listOf("M18 32 Q46 28 76 28", "M54 16 L54 58 C44 70 32 52 46 46 C60 44 62 72 42 86", "M78 14 L84 22", "M86 12 L92 20"), "す + ゛"),
        d("だ", "da", listOf("M18 34 Q36 32 52 28", "M34 16 Q28 52 18 82", "M48 50 Q62 46 74 48", "M48 72 Q60 84 78 80", "M76 18 L82 26", "M84 16 L90 24"), "た + ゛"),
        d("で", "de", listOf("M18 30 Q48 26 74 26 C40 44 34 82 68 82", "M76 16 L82 24", "M84 14 L90 22"), "て + ゛"),
        d("ど", "do", listOf("M36 18 Q40 36 46 52", "M70 38 C30 50 24 84 74 80", "M74 16 L80 24", "M84 14 L90 22"), "と + ゛"),
        d("ば", "ba", listOf("M20 18 Q16 50 20 82 L28 68", "M40 38 Q56 36 74 34", "M60 18 L60 76 C48 86 36 74 48 68 Q62 66 78 78", "M76 16 L82 24", "M84 14 L90 22"), "は + ゛"),
        d("び", "bi", listOf("M18 30 Q30 26 38 26 C20 56 28 84 50 82 C68 80 72 54 62 28 Q70 46 78 56", "M74 16 L80 24", "M84 14 L90 22"), "ひ + ゛"),
        d("ぱ", "pa", listOf("M20 18 Q16 50 20 82 L28 68", "M40 38 Q56 36 74 34", "M60 18 L60 76 C48 86 36 74 48 68 Q62 66 78 78", "M82 14 C88 14 88 24 82 24 C76 24 76 14 82 14"), "は + ゜ (handakuten)"),
        d("ぴ", "pi", listOf("M18 30 Q30 26 38 26 C20 56 28 84 50 82 C68 80 72 54 62 28 Q70 46 78 56", "M82 14 C88 14 88 24 82 24 C76 24 76 14 82 14"), "ひ + ゜"),
        d("きゃ", "kya", listOf("M14 34 L48 30", "M12 52 L50 48", "M28 18 L38 66", "M18 72 Q30 86 48 80", "M56 58 C72 44 92 48 88 66", "M74 40 L82 48", "M64 46 L76 84"), "き + ゃ (yoon)"),
        d("しゃ", "sha", listOf("M24 18 C28 46 12 96 50 64", "M56 58 C72 44 92 48 88 66", "M74 40 L82 48", "M64 46 L76 84"), "し + ゃ (yoon)"),
        d("しゅ", "shu", listOf("M24 18 C28 46 12 96 50 64", "M58 46 Q56 68 62 80 C72 56 92 52 90 70", "M76 42 Q76 66 70 86"), "し + ゅ (yoon)"),
        d("しょ", "sho", listOf("M24 18 C28 46 12 96 50 64", "M74 52 L90 50", "M74 42 L74 80 C62 88 56 76 68 72 Q80 72 90 80"), "し + ょ (yoon)"),
        d("ちゃ", "cha", listOf("M14 34 L46 30", "M30 18 Q26 40 22 56 C38 46 52 58 46 76 Q38 86 24 84", "M56 58 C72 44 92 48 88 66", "M74 40 L82 48", "M64 46 L76 84"), "ち + ゃ (yoon)")
    )

    val starterKanji30: List<WritingCharacter> = listOf(
        kj("一", "ichi", listOf("M16 50 L84 50"), "один", "bir", "one", "いち / ひと"),
        kj("二", "ni", listOf("M26 32 L74 32", "M16 70 L84 70"), "два", "ikki", "two", "に / ふた"),
        kj("三", "san", listOf("M24 24 L76 24", "M30 50 L70 50", "M16 78 L84 78"), "три", "uch", "three", "さん / み"),
        kj("四", "yon", listOf("M20 26 L24 78", "M20 26 L80 26 L76 78", "M42 26 Q40 52 30 64", "M58 26 L58 54 L72 54", "M24 76 L76 76"), "четыре", "to‘rt", "four", "よん / し"),
        kj("五", "go", listOf("M24 22 L76 22", "M48 22 L42 78", "M26 48 L68 48 L64 78", "M16 78 L84 78"), "пять", "besh", "five", "ご / いつ"),
        kj("六", "roku", listOf("M50 16 L50 32", "M16 36 L84 36", "M38 52 Q28 70 18 82", "M62 52 Q72 70 82 82"), "шесть", "olti", "six", "ろく / む"),
        kj("七", "nana", listOf("M18 48 L82 36", "M44 16 L44 74 Q44 82 78 80"), "семь", "yetti", "seven", "なな / しち"),
        kj("八", "hachi", listOf("M38 24 Q30 60 16 82", "M58 20 Q70 58 84 82"), "восемь", "sakkiz", "eight", "はち / や"),
        kj("九", "kyū", listOf("M46 16 Q42 58 18 82", "M20 40 L64 34 Q58 68 62 78 Q68 84 84 80"), "девять", "to‘qqiz", "nine", "きゅう / く"),
        kj("十", "jū", listOf("M16 46 L84 46", "M50 16 L50 86"), "десять", "o‘n", "ten", "じゅう / とお"),
        kj("日", "nichi / hi", listOf("M26 20 L26 82", "M26 20 L74 20 L74 82", "M26 50 L74 50", "M26 80 L74 80"), "день, солнце", "kun, quyosh", "day, sun", "にち / ひ"),
        kj("月", "getsu / tsuki", listOf("M32 18 Q32 58 22 84", "M32 18 L72 18 L72 84 L62 74", "M32 42 L72 42", "M32 62 L72 62"), "месяц, луна", "oy", "month, moon", "げつ / つき"),
        kj("火", "ka / hi", listOf("M26 36 L34 50", "M76 34 L64 48", "M50 16 Q50 58 22 84", "M50 50 Q64 70 82 84"), "огонь", "olov", "fire", "か / ひ"),
        kj("水", "sui / mizu", listOf("M50 16 L50 84 L40 74", "M20 44 L40 42 Q32 66 18 80", "M78 34 L58 50", "M54 48 Q68 68 84 82"), "вода", "suv", "water", "すい / みず"),
        kj("木", "moku / ki", listOf("M20 38 L80 38", "M50 14 L50 86", "M50 38 Q36 64 18 80", "M50 38 Q64 64 82 80"), "дерево", "daraxt", "tree, wood", "もく / き"),
        kj("山", "yama", listOf("M50 18 L50 80", "M22 44 L22 80 L78 80", "M78 44 L78 84"), "гора", "tog‘", "mountain", "やま / さん"),
        kj("川", "kawa", listOf("M26 22 Q26 60 18 82", "M50 22 L50 76", "M76 18 L76 86"), "река", "daryo", "river", "かわ / せん"),
        kj("田", "ta", listOf("M22 24 L24 80", "M22 24 L78 24 L76 80", "M50 24 L50 78", "M24 52 L76 52", "M24 78 L76 78"), "рисовое поле", "sholipoya", "rice field", "た / でん"),
        kj("人", "hito", listOf("M52 18 Q44 58 18 84", "M46 42 Q62 66 84 84"), "человек", "odam", "person", "ひと / じん"),
        kj("口", "kuchi", listOf("M22 28 L26 78", "M22 28 L78 28 L74 78", "M26 76 L74 76"), "рот, вход", "og‘iz, kirish", "mouth, entrance", "くち / こう"),
        kj("目", "me", listOf("M30 18 L30 84", "M30 18 L70 18 L70 84", "M30 40 L70 40", "M30 60 L70 60", "M30 82 L70 82"), "глаз", "ko‘z", "eye", "め / もく"),
        kj("大", "ōkii", listOf("M18 42 L82 42", "M50 16 Q48 60 18 84", "M50 42 Q64 68 84 84"), "большой", "katta", "big, large", "おお / だい"),
        kj("小", "chiisai", listOf("M50 18 L50 84 L40 74", "M30 44 Q24 62 18 72", "M70 44 Q76 62 84 72"), "маленький", "kichik", "small", "ちい / しょう"),
        kj("中", "naka", listOf("M22 34 L26 62", "M22 34 L78 34 L74 62", "M26 60 L74 60", "M50 14 L50 86"), "внутри, середина", "ichida, o‘rta", "inside, middle", "なか / ちゅう"),
        kj("上", "ue", listOf("M50 18 L50 78", "M50 44 L76 44", "M18 78 L82 78"), "верх, над", "yuqori, ustida", "up, above", "うえ / じょう"),
        kj("下", "shita", listOf("M18 24 L82 24", "M50 24 L50 84", "M52 44 L76 58"), "низ, под", "past, ostida", "down, below", "した / か"),
        kj("本", "hon", listOf("M20 34 L80 34", "M50 14 L50 86", "M50 34 Q34 60 18 76", "M50 34 Q66 60 82 76", "M32 68 L68 68"), "книга, основа", "kitob", "book, origin", "ほん / もと"),
        kj("円", "en", listOf("M22 22 L22 84", "M22 22 L78 22 L78 84 L68 74", "M50 22 L50 52", "M22 52 L78 52"), "иена, круг", "iyena", "yen, circle", "えん"),
        kj("今", "ima", listOf("M50 16 Q34 38 16 52", "M50 16 Q66 38 84 52", "M36 44 L64 44", "M28 60 L70 60 L54 86"), "сейчас", "hozir", "now", "いま / こん"),
        kj("子", "ko", listOf("M28 24 L70 24 L50 42", "M50 42 Q56 66 50 84 L38 74", "M16 52 L84 52"), "ребёнок", "bola", "child", "こ / し")
    )

    fun itemsFor(category: WritingCategory): List<WritingCharacter> = when (category) {
        WritingCategory.HIRAGANA -> hiragana46
        WritingCategory.KATAKANA -> katakana46
        WritingCategory.DAKUTEN -> dakutenAndYoon
        WritingCategory.KANJI -> starterKanji30
    }

    val allCharacters: List<WritingCharacter> =
        hiragana46 + katakana46 + dakutenAndYoon + starterKanji30

    private fun h(glyph: String, romaji: String, paths: List<String>) =
        WritingCharacter(glyph, romaji, WritingCategory.HIRAGANA, paths)

    private fun k(glyph: String, romaji: String, paths: List<String>) =
        WritingCharacter(glyph, romaji, WritingCategory.KATAKANA, paths)

    private fun d(glyph: String, romaji: String, paths: List<String>, hint: String) =
        WritingCharacter(glyph, romaji, WritingCategory.DAKUTEN, paths, readingHint = hint)

    private fun kj(
        glyph: String,
        romaji: String,
        paths: List<String>,
        ru: String,
        uz: String,
        en: String,
        reading: String
    ) = WritingCharacter(glyph, romaji, WritingCategory.KANJI, paths, ru, uz, en, reading)
}
