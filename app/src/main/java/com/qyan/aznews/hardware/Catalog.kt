package com.qyan.aznews.hardware

/**
 * 从 az-pc 迁入的硬件调研目录。增删文档时改本表，并同步 assets/hardware/。
 */
object HardwareCatalog {
    val introAssetPath = "README.md"

    val categories = listOf(
        HardwareCategory(
            id = "diy",
            title = "DIY 台式机",
            summary = "装机配件、整机方案、现有库存与采购清单。",
            groups = listOf(
                HardwareGroup(
                    title = "目录与平台",
                    docs = listOf(
                        doc("diy-readme", "分类说明", "diy-台式机/README.md", "文档结构与使用建议"),
                        doc("diy-00", "DDR4 / DDR5 平台", "diy-台式机/00-平台-DDR4与DDR5.md"),
                        doc("diy-13", "现有硬件库存", "diy-台式机/13-现有硬件库存.md"),
                    ),
                ),
                HardwareGroup(
                    title = "核心配件",
                    docs = listOf(
                        doc("diy-01", "CPU 处理器", "diy-台式机/01-CPU-处理器.md"),
                        doc("diy-14", "CPU 升级与换平台", "diy-台式机/14-CPU升级与换平台对比.md"),
                        doc("diy-02", "主板", "diy-台式机/02-主板.md"),
                        doc("diy-03", "内存", "diy-台式机/03-内存.md"),
                        doc("diy-04", "显卡", "diy-台式机/04-显卡.md"),
                        doc("diy-05", "存储", "diy-台式机/05-存储.md"),
                    ),
                ),
                HardwareGroup(
                    title = "机箱与供电散热",
                    docs = listOf(
                        doc("diy-06", "电源", "diy-台式机/06-电源.md"),
                        doc("diy-07", "机箱", "diy-台式机/07-机箱.md"),
                        doc("diy-08", "散热", "diy-台式机/08-散热.md"),
                        doc("diy-09", "显示器与外设", "diy-台式机/09-显示器与外设.md"),
                    ),
                ),
                HardwareGroup(
                    title = "方案与采购",
                    docs = listOf(
                        doc("diy-10", "整机方案对比", "diy-台式机/10-整机方案对比.md"),
                        doc("diy-11", "采购清单", "diy-台式机/11-采购清单.md"),
                        doc("diy-12", "品牌与渠道", "diy-台式机/12-品牌与渠道.md"),
                    ),
                ),
            ),
        ),
        HardwareCategory(
            id = "tablet",
            title = "平板",
            summary = "多轮选购：需求、对比与结论；定案后归档保留。",
            groups = listOf(
                HardwareGroup(
                    title = "总览",
                    docs = listOf(
                        doc("tablet-readme", "分类说明", "平板/README.md", "多轮需求怎么用"),
                        doc("tablet-index", "需求轮次索引", "平板/索引.md"),
                        doc("tablet-template", "新轮模板说明", "平板/_模板/README.md"),
                    ),
                ),
                HardwareGroup(
                    title = "进行中 · 苹果 iPad",
                    docs = listOf(
                        doc("tablet-ipad-need", "需求", "平板/进行中/20261026-苹果iPad入门与中端/需求.md"),
                        doc("tablet-ipad-cmp", "对比", "平板/进行中/20261026-苹果iPad入门与中端/对比.md"),
                        doc("tablet-ipad-end", "结论", "平板/进行中/20261026-苹果iPad入门与中端/结论.md"),
                    ),
                ),
                HardwareGroup(
                    title = "进行中 · Redmi 与 Y700",
                    docs = listOf(
                        doc("tablet-redmi-need", "需求", "平板/进行中/20261023-Redmi与Y700/需求.md"),
                        doc("tablet-redmi-cmp", "对比", "平板/进行中/20261023-Redmi与Y700/对比.md"),
                        doc("tablet-redmi-end", "结论", "平板/进行中/20261023-Redmi与Y700/结论.md"),
                    ),
                ),
                HardwareGroup(
                    title = "进行中 · 游戏平板 2k～3k3",
                    docs = listOf(
                        doc("tablet-game-need", "需求", "平板/进行中/20261023-游戏平板2k-3k3/需求.md"),
                        doc("tablet-game-cmp", "对比", "平板/进行中/20261023-游戏平板2k-3k3/对比.md"),
                        doc("tablet-game-end", "结论", "平板/进行中/20261023-游戏平板2k-3k3/结论.md"),
                    ),
                ),
            ),
        ),
        HardwareCategory(
            id = "soc",
            title = "芯片与 SoC",
            summary = "手机 / 平板共用：CPU 分级、持续表现、火龙 / 冰龙口碑。",
            groups = listOf(
                HardwareGroup(
                    title = "文档",
                    docs = listOf(
                        doc("soc-readme", "分类说明", "芯片与SoC/README.md"),
                        doc("soc-01", "手机平板 CPU 分级对比", "芯片与SoC/01-手机平板CPU分级对比.md"),
                    ),
                ),
            ),
        ),
        HardwareCategory(
            id = "phone",
            title = "手机",
            summary = "安卓偏游戏散热、小窗挂机、分屏；芯片先看 SoC 文档。",
            groups = listOf(
                HardwareGroup(
                    title = "总览",
                    docs = listOf(
                        doc("phone-readme", "分类说明", "手机/README.md", "安卓选机习惯"),
                        doc("phone-index", "需求轮次索引", "手机/索引.md"),
                        doc("phone-template", "新轮模板说明", "手机/_模板/README.md"),
                    ),
                ),
                HardwareGroup(
                    title = "进行中 · 安卓游戏向多任务",
                    docs = listOf(
                        doc("phone-game-need", "需求", "手机/进行中/20261028-安卓游戏向多任务/需求.md"),
                        doc("phone-game-cmp", "对比", "手机/进行中/20261028-安卓游戏向多任务/对比.md"),
                    ),
                ),
            ),
        ),
    )

    private val byId: Map<String, HardwareDoc> =
        categories.flatMap { it.groups }.flatMap { it.docs }.associateBy { it.id }

    private val byAssetPath: Map<String, HardwareDoc> =
        byId.values.associateBy { normalizeAssetPath(it.assetPath) }

    fun category(id: String): HardwareCategory? = categories.find { it.id == id }

    fun doc(id: String): HardwareDoc? = byId[id]

    fun docByAssetPath(path: String): HardwareDoc? = byAssetPath[normalizeAssetPath(path)]

    fun resolveRelative(fromAssetPath: String, href: String): HardwareDoc? {
        val cleaned = href.substringBefore('#').substringBefore('?').trim()
        if (cleaned.isEmpty() || cleaned.startsWith("http://") || cleaned.startsWith("https://")) {
            return null
        }
        val fromDir = fromAssetPath.substringBeforeLast('/', missingDelimiterValue = "")
        val joined = when {
            cleaned.startsWith("/") -> cleaned.trimStart('/')
            fromDir.isEmpty() -> cleaned
            else -> "$fromDir/$cleaned"
        }
        val normalized = normalizeAssetPath(joined)
        return byAssetPath[normalized]
    }

    private fun doc(
        id: String,
        title: String,
        assetPath: String,
        summary: String = "",
    ) = HardwareDoc(id = id, title = title, assetPath = assetPath, summary = summary)

    private fun normalizeAssetPath(path: String): String {
        val parts = path.replace('\\', '/').split('/').filter { it.isNotEmpty() && it != "." }
        val stack = ArrayDeque<String>()
        for (part in parts) {
            when (part) {
                ".." -> if (stack.isNotEmpty()) stack.removeLast()
                else -> stack.addLast(part)
            }
        }
        return stack.joinToString("/")
    }
}
