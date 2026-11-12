package com.qyan.aznews.wellness

/**
 * 广东、广西的应季蔬菜和水果。其他地区先不做。
 * 月份划分按给定的四季表，图上会标出地区。
 */
object SeasonalProduce {
    const val REGION = "广东 · 广西"

    data class Season(
        val season: String,
        val months: List<Int>,
        val vegetables: List<String>,
        val fruits: List<String>,
        val tip: String,
    ) {
        val vegetableText: String get() = vegetables.joinToString("、")
        val fruitText: String get() = fruits.joinToString("、")
    }

    private val seasons = listOf(
        Season(
            season = "春季",
            months = listOf(3, 4, 5),
            vegetables = listOf("春笋", "菠菜", "韭菜", "荠菜", "香椿", "豌豆苗"),
            fruits = listOf("草莓", "菠萝", "樱桃", "桑葚", "枇杷", "青枣"),
            tip = "春季养肝，宜多吃绿色蔬菜，少酸多甘。",
        ),
        Season(
            season = "夏季",
            months = listOf(6, 7, 8),
            vegetables = listOf("黄瓜", "西红柿", "苦瓜", "丝瓜", "茄子", "毛豆"),
            fruits = listOf("西瓜", "桃子", "葡萄", "荔枝", "哈密瓜", "芒果"),
            tip = "夏季消暑，多吃瓜类补水，苦味食物清热解暑。",
        ),
        Season(
            season = "秋季",
            months = listOf(9, 10, 11),
            vegetables = listOf("莲藕", "南瓜", "山药", "秋葵", "白萝卜", "茭白"),
            fruits = listOf("苹果", "梨", "柚子", "石榴", "柿子", "冬枣"),
            tip = "秋季润燥，多吃白色食物润肺，如梨、藕、百合。",
        ),
        Season(
            season = "冬季",
            months = listOf(12, 1, 2),
            vegetables = listOf("大白菜", "萝卜", "冬笋", "西兰花", "菠菜", "香菇"),
            fruits = listOf("橘子", "甘蔗", "车厘子", "猕猴桃", "苹果", "橙子"),
            tip = "冬季进补，多吃根茎类蔬菜，注意补充维生素C。",
        ),
    )

    fun of(month: Int): Season {
        require(month in 1..12) { "月份要在 1 到 12 之间" }
        return seasons.first { month in it.months }
    }
}
