package com.example.model

import androidx.annotation.StringRes
import com.example.R

data class NormPoint(
    val x: Float,
    val y: Float
)

data class LearningItem(
    val char: String,
    val word: String,
    val emoji: String,
    val langTag: String
)

enum class LearningCategory(
    @StringRes val tabLabelRes: Int,
    @StringRes val gridTitleRes: Int,
    val items: List<LearningItem>
) {
    SHORO(
        tabLabelRes = R.string.tab_shoro,
        gridTitleRes = R.string.grid_title_shoro,
        items = shorobornoList
    ),
    BENJON(
        tabLabelRes = R.string.tab_benjon,
        gridTitleRes = R.string.grid_title_benjon,
        items = benjonbornoList
    ),
    BN_NUM(
        tabLabelRes = R.string.tab_bn_num,
        gridTitleRes = R.string.grid_title_bn_num,
        items = bnNumbersList
    ),
    EN_UPPER(
        tabLabelRes = R.string.tab_en_upper,
        gridTitleRes = R.string.grid_title_en_upper,
        items = enUpperList
    ),
    EN_LOWER(
        tabLabelRes = R.string.tab_en_lower,
        gridTitleRes = R.string.grid_title_en_lower,
        items = enLowerList
    ),
    EN_NUM(
        tabLabelRes = R.string.tab_en_num,
        gridTitleRes = R.string.grid_title_en_num,
        items = enNumbersList
    )
}

fun Int.toBanglaDigit(): String {
    val bnDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return toString().map { ch ->
        if (ch in '0'..'9') bnDigits[ch - '0'] else ch
    }.joinToString("")
}

private val shorobornoList = listOf(
    LearningItem("অ", "অজগর", "🐍", "bn-BD"),
    LearningItem("আ", "আম", "🥭", "bn-BD"),
    LearningItem("ই", "ইঁদুর", "🐭", "bn-BD"),
    LearningItem("ঈ", "ঈগল", "🦅", "bn-BD"),
    LearningItem("উ", "উট", "🐪", "bn-BD"),
    LearningItem("ঊ", "ঊষা", "🌅", "bn-BD"),
    LearningItem("ঋ", "ঋষি", "🧘", "bn-BD"),
    LearningItem("এ", "একতারা", "🎸", "bn-BD"),
    LearningItem("ঐ", "ঐরাবত", "🐘", "bn-BD"),
    LearningItem("ও", "ওল", "🥔", "bn-BD"),
    LearningItem("ঔ", "ঔষধ", "💊", "bn-BD")
)

private val benjonbornoList = listOf(
    LearningItem("ক", "কলা", "🍌", "bn-BD"),
    LearningItem("খ", "খরগোশ", "🐰", "bn-BD"),
    LearningItem("গ", "গরু", "🐄", "bn-BD"),
    LearningItem("ঘ", "ঘোড়া", "🐴", "bn-BD"),
    LearningItem("ঙ", "ব্যাঙ", "🐸", "bn-BD"),
    LearningItem("চ", "চাঁদ", "🌙", "bn-BD"),
    LearningItem("ছ", "ছাতা", "☂️", "bn-BD"),
    LearningItem("জ", "জাহাজ", "🚢", "bn-BD"),
    LearningItem("ঝ", "ঝিনুক", "🐚", "bn-BD"),
    LearningItem("ঞ", "মিঞা", "🐱", "bn-BD"),
    LearningItem("ট", "টিয়া", "🦜", "bn-BD"),
    LearningItem("ঠ", "ঠোঁট", "👄", "bn-BD"),
    LearningItem("ড", "ডিম", "🥚", "bn-BD"),
    LearningItem("ঢ", "ঢোল", "🥁", "bn-BD"),
    LearningItem("ণ", "হরিণ", "🦌", "bn-BD"),
    LearningItem("ত", "তালা", "🔒", "bn-BD"),
    LearningItem("থ", "থালা", "🍽️", "bn-BD"),
    LearningItem("দ", "দোয়েল", "🐦", "bn-BD"),
    LearningItem("ধ", "ধনুক", "🏹", "bn-BD"),
    LearningItem("ন", "নৌকা", "⛵", "bn-BD"),
    LearningItem("প", "পাখি", "🐦", "bn-BD"),
    LearningItem("ফ", "ফল", "🍎", "bn-BD"),
    LearningItem("ব", "বই", "📚", "bn-BD"),
    LearningItem("ভ", "ভালুক", "🐻", "bn-BD"),
    LearningItem("ম", "মাছ", "🐟", "bn-BD"),
    LearningItem("য", "যাতা", "⚙️", "bn-BD"),
    LearningItem("র", "রথ", "🛺", "bn-BD"),
    LearningItem("ল", "লাটিম", "🪀", "bn-BD"),
    LearningItem("শ", "শাপলা", "🪷", "bn-BD"),
    LearningItem("ষ", "ষাঁড়", "🐂", "bn-BD"),
    LearningItem("স", "সূর্য", "☀️", "bn-BD"),
    LearningItem("হ", "হাঁস", "🦆", "bn-BD"),
    LearningItem("ড়", "গাড়ি", "🚗", "bn-BD"),
    LearningItem("ঢ়", "আষাঢ়", "🌧️", "bn-BD"),
    LearningItem("য়", "ময়ূর", "🦚", "bn-BD"),
    LearningItem("ৎ", "মৎস্য", "🐠", "bn-BD"),
    LearningItem("ং", "রং", "🎨", "bn-BD"),
    LearningItem("ঃ", "দুঃখ", "😢", "bn-BD"),
    LearningItem("ঁ", "চাঁদ", "🌙", "bn-BD")
)

private val bnNumbersList = (1..50).map { i ->
    val bn = i.toBanglaDigit()
    LearningItem(bn, "সংখ্যা $bn", "🔢", "bn-BD")
}

private val enWordMap = mapOf(
    'A' to ("Apple" to "🍎"), 'B' to ("Ball" to "⚽"), 'C' to ("Cat" to "🐱"),
    'D' to ("Dog" to "🐶"), 'E' to ("Elephant" to "🐘"), 'F' to ("Fish" to "🐟"),
    'G' to ("Grapes" to "🍇"), 'H' to ("Hat" to "🎩"), 'I' to ("Ice Cream" to "🍦"),
    'J' to ("Jug" to "🫗"), 'K' to ("Kite" to "🪁"), 'L' to ("Lion" to "🦁"),
    'M' to ("Mango" to "🥭"), 'N' to ("Nest" to "🪺"), 'O' to ("Orange" to "🍊"),
    'P' to ("Parrot" to "🦜"), 'Q' to ("Queen" to "👑"), 'R' to ("Rabbit" to "🐰"),
    'S' to ("Sun" to "☀️"), 'T' to ("Tiger" to "🐯"), 'U' to ("Umbrella" to "☂️"),
    'V' to ("Van" to "🚐"), 'W' to ("Watch" to "⌚"), 'X' to ("Xylophone" to "🎹"),
    'Y' to ("Yak" to "🐂"), 'Z' to ("Zebra" to "🦓")
)

private val enUpperList = ('A'..'Z').map { c ->
    val (word, emoji) = enWordMap.getValue(c)
    LearningItem(c.toString(), word, emoji, "en-US")
}

private val enLowerList = ('a'..'z').map { c ->
    val (word, emoji) = enWordMap.getValue(c.uppercaseChar())
    LearningItem(c.toString(), word, emoji, "en-US")
}

private val enNumbersList = (1..50).map { i ->
    LearningItem(i.toString(), "Number $i", "🔢", "en-US")
}

val PRAISE_MESSAGES = listOf(
    "সাবাশ! দারুণ হয়েছে!",
    "খুব সুন্দর লিখেছো!",
    "বাহ! চমৎকার!",
    "তুমি তো জাদুকর!"
)

val DEFAULT_DIRECTIONS: Map<String, List<List<NormPoint>>> = mapOf(
    "অ" to listOf(
        listOf(
            NormPoint(0.42f, 0.42f), NormPoint(0.47f, 0.37f), NormPoint(0.51f, 0.42f),
            NormPoint(0.47f, 0.49f), NormPoint(0.40f, 0.47f), NormPoint(0.39f, 0.38f),
            NormPoint(0.48f, 0.34f), NormPoint(0.55f, 0.40f), NormPoint(0.55f, 0.54f),
            NormPoint(0.48f, 0.65f), NormPoint(0.38f, 0.65f), NormPoint(0.31f, 0.53f),
            NormPoint(0.30f, 0.43f)
        ),
        listOf(
            NormPoint(0.54f, 0.60f), NormPoint(0.60f, 0.66f), NormPoint(0.63f, 0.60f),
            NormPoint(0.63f, 0.35f), NormPoint(0.63f, 0.72f)
        ),
        listOf(
            NormPoint(0.28f, 0.30f), NormPoint(0.68f, 0.30f)
        )
    ),
    "আ" to listOf(
        listOf(
            NormPoint(0.36f, 0.42f), NormPoint(0.41f, 0.37f), NormPoint(0.44f, 0.42f),
            NormPoint(0.40f, 0.48f), NormPoint(0.34f, 0.46f), NormPoint(0.34f, 0.38f),
            NormPoint(0.42f, 0.34f), NormPoint(0.48f, 0.42f), NormPoint(0.48f, 0.56f),
            NormPoint(0.41f, 0.66f), NormPoint(0.31f, 0.63f), NormPoint(0.27f, 0.46f)
        ),
        listOf(
            NormPoint(0.48f, 0.60f), NormPoint(0.54f, 0.66f), NormPoint(0.56f, 0.34f),
            NormPoint(0.56f, 0.72f)
        ),
        listOf(
            NormPoint(0.66f, 0.32f), NormPoint(0.66f, 0.72f)
        ),
        listOf(
            NormPoint(0.25f, 0.30f), NormPoint(0.72f, 0.30f)
        )
    ),
    "ক" to listOf(
        listOf(
            NormPoint(0.30f, 0.30f), NormPoint(0.68f, 0.30f)
        ),
        listOf(
            NormPoint(0.50f, 0.30f), NormPoint(0.36f, 0.48f), NormPoint(0.50f, 0.65f),
            NormPoint(0.50f, 0.30f), NormPoint(0.50f, 0.72f)
        ),
        listOf(
            NormPoint(0.50f, 0.45f), NormPoint(0.62f, 0.42f), NormPoint(0.66f, 0.52f),
            NormPoint(0.58f, 0.62f)
        )
    ),
    "A" to listOf(
        listOf(NormPoint(0.50f, 0.22f), NormPoint(0.32f, 0.76f)),
        listOf(NormPoint(0.50f, 0.22f), NormPoint(0.68f, 0.76f)),
        listOf(NormPoint(0.39f, 0.54f), NormPoint(0.61f, 0.54f))
    )
)

object StrokeCodec {
    fun encode(strokes: List<List<NormPoint>>): String =
        strokes.filter { it.size >= 2 }.joinToString("|") { stroke ->
            stroke.joinToString(";") { pt -> "${pt.x},${pt.y}" }
        }

    fun decode(raw: String): List<List<NormPoint>> {
        if (raw.isBlank()) return emptyList()
        return raw.split("|").mapNotNull { strokeStr ->
            val pts = strokeStr.split(";").mapNotNull { pairStr ->
                val parts = pairStr.split(",")
                if (parts.size != 2) return@mapNotNull null
                val x = parts[0].toFloatOrNull()
                val y = parts[1].toFloatOrNull()
                if (x != null && y != null) NormPoint(x, y) else null
            }
            if (pts.size >= 2) pts else null
        }
    }
}
