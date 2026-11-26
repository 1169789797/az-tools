package com.qyan.aznews.section

import com.qyan.aznews.theater.TheaterCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** 当月热门剧影综片单，可勾选类别画进每日要闻图。 */
object TheaterSection : InfoSection {
    override val id = "theater"
    override val title = "热门剧场"
    override val description = "当月电视剧、番剧、短视频、沙雕动画、电影与综艺片单（本地维护，无需联网）。"
    override val options = TheaterCatalog.categories.map {
        SectionOption(it.id, it.label)
    }
    override val defaultOptionIds = TheaterCatalog.categories.map { it.id }.toSet()

    override suspend fun load(selectedOptionIds: Set<String>): SectionPayload = withContext(Dispatchers.Default) {
        val pack = TheaterCatalog.resolve(LocalDate.now())
        val ym = pack.yearMonth
        val grouped = TheaterCatalog.picksFor(pack, selectedOptionIds)
        val lines = grouped.map { (cat, items) ->
            LineRow(
                name = cat.label,
                value = items.joinToString("、"),
                trailing = "${items.size}部",
            )
        }
        SectionPayload(
            banner = "热门剧场",
            heading = "热门剧场",
            kind = PayloadKind.Lines,
            lines = lines,
            note = "${ym.year}年${ym.monthValue}月片单；${pack.blurb}",
        )
    }
}