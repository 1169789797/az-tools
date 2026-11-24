package com.qyan.aznews.section

/** 天气与空气质量共用的城市坐标。 */
internal data class SectionCity(
    val id: String,
    val label: String,
    val group: String,
    val latitude: Double,
    val longitude: Double,
)

internal object SectionCities {
    val all = listOf(
        SectionCity("guangzhou", "广州", "", 23.1291, 113.2644),
        SectionCity("shenzhen", "深圳", "", 22.5431, 114.0579),
        SectionCity("zhuhai", "珠海", "", 22.2707, 113.5767),
        SectionCity("beijing", "北京", "其他", 39.9042, 116.4074),
        SectionCity("shanghai", "上海", "其他", 31.2304, 121.4737),
        SectionCity("hangzhou", "杭州", "其他", 30.2741, 120.1551),
        SectionCity("chengdu", "成都", "其他", 30.5728, 104.0668),
    )

    fun options(pinnedGroups: Set<String> = setOf("")): List<SectionOption> =
        all.map {
            SectionOption(it.id, it.label, it.group, pinned = it.group in pinnedGroups)
        }
}