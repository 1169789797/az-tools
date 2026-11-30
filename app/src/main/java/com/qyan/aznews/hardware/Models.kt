package com.qyan.aznews.hardware

/**
 * 数码硬件笔记：分类 → 文档。正文在 assets/hardware/ 下的 Markdown。
 */
data class HardwareDoc(
    val id: String,
    val title: String,
    /** 相对 assets/hardware/ 的路径，如 diy-台式机/01-CPU-处理器.md */
    val assetPath: String,
    val summary: String = "",
)

data class HardwareGroup(
    val title: String,
    val docs: List<HardwareDoc>,
)

data class HardwareCategory(
    val id: String,
    val title: String,
    val summary: String,
    val groups: List<HardwareGroup>,
)
