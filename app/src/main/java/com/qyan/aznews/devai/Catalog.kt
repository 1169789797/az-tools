package com.qyan.aznews.devai

import com.qyan.aznews.hardware.HardwareCategory
import com.qyan.aznews.hardware.HardwareDoc
import com.qyan.aznews.hardware.HardwareGroup

/**
 * 编码 AI 笔记目录。增删文档时改本表，并同步 assets/dev-ai/。
 */
object DevAiCatalog {
    val introAssetPath = "README.md"

    val categories = listOf(
        HardwareCategory(
            id = "mine",
            title = "自用记录",
            summary = "在付或试用中的订阅：月费、强弱项、续费备忘。",
            groups = listOf(
                HardwareGroup(
                    title = "目录",
                    docs = listOf(
                        doc("mine-readme", "分类说明", "自用/README.md"),
                    ),
                ),
                HardwareGroup(
                    title = "当前",
                    docs = listOf(
                        doc(
                            "mine-cursor",
                            "Cursor 旧版 $60/月",
                            "自用/Cursor-旧版60美元.md",
                            "状态：在用",
                        ),
                    ),
                ),
            ),
        ),
        HardwareCategory(
            id = "compare",
            title = "选购对比",
            summary = "海内外套餐横评、$30 额度选型与搭配策略。",
            groups = listOf(
                HardwareGroup(
                    title = "目录",
                    docs = listOf(
                        doc("compare-readme", "分类说明", "对比/README.md"),
                    ),
                ),
                HardwareGroup(
                    title = "对比表",
                    docs = listOf(
                        doc("compare-overview", "套餐总览（海外）", "对比/套餐总览.md"),
                        doc("compare-cn", "国产套餐总览", "对比/国产套餐.md", "TRAE/Qoder/Comate 等"),
                        doc(
                            "compare-budget30",
                            "30 美元月额度选型",
                            "对比/30美元月额度选型.md",
                            "公司报销上限对照",
                        ),
                        doc("compare-overseas", "海外备选简表", "对比/海外备选.md"),
                    ),
                ),
            ),
        ),
        HardwareCategory(
            id = "research",
            title = "调研笔记",
            summary = "单产品深挖与试用计划。",
            groups = listOf(
                HardwareGroup(
                    title = "目录",
                    docs = listOf(
                        doc("research-readme", "分类说明", "调研/README.md"),
                    ),
                ),
                HardwareGroup(
                    title = "Google",
                    docs = listOf(
                        doc(
                            "research-antigravity",
                            "Google AI 与 Antigravity",
                            "调研/Google-AI与Antigravity.md",
                            "价档、能否替代 Cursor",
                        ),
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