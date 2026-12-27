package com.example.domain

data class ReadingPart(
    val base: String,
    val sound: String,
    val latin: String
)

data class ReadingResult(
    val parts: List<ReadingPart>,
    val latin: String
)

/**
 * Exact Kotlin port of KOKORO 4.5 readings.ts for curated N5 kanji furigana and romaji.
 */
object ReadingsEngine {
    private val words: Map<String, Pair<String, String>> = mapOf(
        "朝" to ("あさ" to "asa"),
        "夜" to ("よる" to "yoru"),
        "毎日" to ("まいにち" to "mainichi"),
        "働きます" to ("はたらきます" to "hatarakimasu"),
        "自転車" to ("じてんしゃ" to "jitensha"),
        "車" to ("くるま" to "kuruma"),
        "家" to ("いえ" to "ie"),
        "帰ります" to ("かえります" to "kaerimasu"),
        "昼ご飯" to ("ひるごはん" to "hirugohan"),
        "晩ご飯" to ("ばんごはん" to "bangohan"),
        "魚" to ("さかな" to "sakana"),
        "肉" to ("にく" to "niku"),
        "母" to ("はは" to "haha"),
        "父" to ("ちち" to "chichi"),
        "手紙" to ("てがみ" to "tegami"),
        "書きます" to ("かきます" to "kakimasu"),
        "図書館" to ("としょかん" to "toshokan"),
        "病院" to ("びょういん" to "byōin"),
        "新しい" to ("あたらしい" to "atarashii"),
        "古い" to ("ふるい" to "furui"),
        "映画" to ("えいが" to "eiga"),
        "歌" to ("うた" to "uta"),
        "見ます" to ("みます" to "mimasu"),
        "聞きます" to ("ききます" to "kikimasu"),
        "犬" to ("いぬ" to "inu"),
        "椅子" to ("いす" to "isu"),
        "上" to ("うえ" to "ue"),
        "下" to ("した" to "shita"),
        "机" to ("つくえ" to "tsukue"),
        "猫" to ("ねこ" to "neko"),
        "上手" to ("じょうず" to "jōzu"),
        "料理" to ("りょうり" to "ryōri"),
        "音楽" to ("おんがく" to "ongaku"),
        "広い" to ("ひろい" to "hiroi"),
        "静か" to ("しずか" to "shizuka"),
        "公園" to ("こうえん" to "kōen"),
        "町" to ("まち" to "machi"),
        "花" to ("はな" to "hana"),
        "友達" to ("ともだち" to "tomodachi"),
        "飲みます" to ("のみます" to "nomimasu"),
        "食べます" to ("たべます" to "tabemasu"),
        "牛乳" to ("ぎゅうにゅう" to "gyūnyū"),
        "朝ご飯" to ("あさごはん" to "asagohan"),
        "行きます" to ("いきます" to "ikimasu"),
        "電車" to ("でんしゃ" to "densha"),
        "駅" to ("えき" to "eki"),
        "学校" to ("がっこう" to "gakkō"),
        "寝ます" to ("ねます" to "nemasu"),
        "起きます" to ("おきます" to "okimasu"),
        "十時" to ("じゅうじ" to "jūji"),
        "七時" to ("しちじ" to "shichiji"),
        "好き" to ("すき" to "suki"),
        "教師" to ("きょうし" to "kyōshi"),
        "日本人" to ("にほんじん" to "Nihonjin"),
        "人" to ("じん" to "jin"),
        "二十歳" to ("はたち" to "hatachi"),
        "歳" to ("さい" to "sai"),
        "何" to ("なん" to "nan"),
        "日本語" to ("にほんご" to "nihongo"),
        "違" to ("ちが" to "chiga"),
        "食堂" to ("しょくどう" to "shokudō"),
        "国" to ("くに" to "kuni"),
        "百" to ("ひゃく" to "hyaku"),
        "私" to ("わたし" to "watashi"),
        "森" to ("もり" to "Mori"),
        "学生" to ("がくせい" to "gakusei"),
        "先生" to ("せんせい" to "sensei"),
        "医者" to ("いしゃ" to "isha"),
        "大学" to ("だいがく" to "daigaku"),
        "会社員" to ("かいしゃいん" to "kaishain"),
        "何歳" to ("なんさい" to "nansai"),
        "本" to ("ほん" to "hon"),
        "誰" to ("だれ" to "dare"),
        "鍵" to ("かぎ" to "kagi"),
        "水" to ("みず" to "mizu"),
        "茶" to ("ちゃ" to "cha"),
        "日本" to ("にほん" to "Nihon"),
        "受付" to ("うけつけ" to "uketsuke"),
        "喫茶店" to ("きっさてん" to "kissaten"),
        "何階" to ("なんがい" to "nangai"),
        "二階" to ("にかい" to "nikai"),
        "三百円" to ("さんびゃくえん" to "sanbyaku en"),
        "円" to ("えん" to "en")
    )

    private val kana: Map<String, String> = mapOf(
        "あります" to "arimasu",
        "もらいます" to "moraimasu",
        "あげます" to "agemasu",
        "い" to "i",
        "が" to "ga",
        "で" to "de",
        "へ" to "e",
        "に" to "ni",
        "ます" to "masu",
        "な" to "na",
        "はじめまして" to "hajimemashite",
        "さくら" to "Sakura",
        "はい、" to "hai,",
        "そう" to "sō",
        "いいえ" to "iie",
        "います" to "imasu",
        "は" to "wa",
        "を" to "o",
        "か" to "ka",
        "の" to "no",
        "も" to "mo",
        "と" to "to",
        "さん" to "-san",
        "です" to "desu",
        "じゃありません" to "ja arimasen",
        "これ" to "kore",
        "それ" to "sore",
        "あれ" to "are",
        "この" to "kono",
        "その" to "sono",
        "あの" to "ano",
        "かばん" to "kaban",
        "ノート" to "nōto",
        "ここ" to "koko",
        "そこ" to "soko",
        "あそこ" to "asoko",
        "どこ" to "doko",
        "こちら" to "kochira",
        "そちら" to "sochira",
        "あちら" to "achira",
        "どちら" to "dochira",
        "いくら" to "ikura",
        "ください" to "kudasai",
        "パン" to "pan",
        "お" to "o",
        "。" to ".",
        "、" to ",",
        "／" to "/"
    )

    private val units: List<String> = (words.keys + kana.keys).sortedByDescending { it.length }
    private val multiSpace = Regex("\\s+")
    private val punctSpace = Regex(" ([.,-])")
    private val honorificO = Regex("\\bo (cha|kuni)\\b")

    fun analyze(text: String): ReadingResult {
        val parts = mutableListOf<ReadingPart>()
        var rest = text
        while (rest.isNotEmpty()) {
            val base = units.firstOrNull { rest.startsWith(it) } ?: rest.substring(0, 1)
            val wordEntry = words[base]
            val sound = wordEntry?.first ?: base
            val latin = wordEntry?.second ?: kana[base] ?: base
            parts.add(ReadingPart(base = base, sound = sound, latin = latin))
            rest = rest.substring(base.length)
        }
        val latin = parts.joinToString(" ") { it.latin }
            .replace(multiSpace, " ")
            .replace(punctSpace, "$1")
            .replace(honorificO, "o$1")
            .replace("chiga imasu", "chigaimasu")
            .trim()
        return ReadingResult(parts = parts, latin = latin)
    }

    fun toKanaOnly(text: String): String = analyze(text).parts.joinToString("") { it.sound }
}
