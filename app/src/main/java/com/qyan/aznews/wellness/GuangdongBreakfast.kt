package com.qyan.aznews.wellness

/**
 * 广东常见早餐。先按品类列全，海报与预览共用这份表，以后在这里继续补。
 */
object GuangdongBreakfast {
    data class Group(
        val label: String,
        val items: List<String>,
    ) {
        val text: String get() = items.joinToString("、")
    }

    val tip = "广东早餐宜温热、清爽，粥粉面点心轮着来，别空肚喝凉的。"

    val groups: List<Group> = listOf(
        Group(
            label = "粥品",
            items = listOf(
                "皮蛋瘦肉粥",
                "及第粥",
                "艇仔粥",
                "猪红粥",
                "鱼片粥",
                "菜心肉丝粥",
                "白粥配咸菜",
            ),
        ),
        Group(
            label = "粉面",
            items = listOf(
                "猪杂汤粉",
                "牛腩粉",
                "猪脚粉",
                "濑粉",
                "炒粉",
                "湿炒牛河",
                "云吞面",
                "陈村粉",
            ),
        ),
        Group(
            label = "肠粉",
            items = listOf(
                "肠粉（加蛋）",
                "鲜虾肠粉",
                "叉烧肠粉",
                "斋肠",
                "布拉肠",
            ),
        ),
        Group(
            label = "点心蒸笼",
            items = listOf(
                "糯米鸡",
                "荷叶饭",
                "叉烧包",
                "流沙包",
                "奶黄包",
                "叉烧餐包",
                "豆沙包",
                "莲蓉包",
                "菜包",
                "鲜肉包",
                "小笼包",
                "生煎包",
                "大包子",
                "烧卖",
                "虾饺",
                "干蒸",
                "凤爪",
                "萝卜糕",
                "马蹄糕",
                "马拉糕",
            ),
        ),
        Group(
            label = "油炸早点",
            items = listOf(
                "油条豆浆",
                "煎堆",
                "煎饺",
                "炸两",
                "咸煎饼",
                "糖不甩",
            ),
        ),
        Group(
            label = "清淡搭配",
            items = listOf(
                "水煮蛋",
                "茶叶蛋",
                "蒸玉米",
                "白馒头",
                "花卷",
                "牛奶馒头",
                "双皮奶",
                "姜撞奶",
            ),
        ),
    )

    /** 按公历日轮换几样，作「今日可点」。 */
    fun picksOfDay(dayOfYear: Int, count: Int = 5): List<String> {
        val all = groups.flatMap { it.items }
        if (all.isEmpty()) return emptyList()
        val start = dayOfYear % all.size
        return List(count) { all[(start + it) % all.size] }
    }
}
