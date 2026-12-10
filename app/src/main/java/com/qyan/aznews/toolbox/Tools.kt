package com.qyan.aznews.toolbox

import com.qyan.aznews.R

/**
 * 工具箱名单。新工具加在这里，并在 [com.qyan.aznews.MainActivity] 里接上打开方式。
 */
data class Tool(
    val id: String,
    val title: String,
    val summary: String,
    val iconRes: Int,
)

object Toolbox {

    /** 默认对普通用户隐藏，管理员模式才显示。 */
    val hiddenUnlessAdmin = setOf("wellness", "commune", "dev-ai")

    val tools = listOf(
        Tool(
            id = "news",
            title = "每日要闻",
            summary = "勾选新闻、金价、汇率、油价、股票和天气，生成一张可以保存的资讯图。",
            iconRes = R.drawable.tool_news,
        ),
        Tool(
            id = "wellness",
            title = "每日养生",
            summary = "按广东、广西的时令，生成一张应季蔬果养生图，可以保存和分享。",
            iconRes = R.drawable.tool_wellness,
        ),
        Tool(
            id = "obfuscate",
            title = "图片处理",
            summary = "本地图片混淆、还原，或压缩改尺寸，不会上传。",
            iconRes = R.drawable.tool_obfuscate,
        ),
        Tool(
            id = "commune",
            title = "共产主义, 共同富裕",
            summary = "从零开始，按篇章顺序读。先把词讲明白，再看原句。",
            iconRes = R.drawable.tool_commune,
        ),
        Tool(
            id = "rogue",
            title = "肉鸽攻略",
            summary = "明日方舟集成战略：主题机制、多结局解锁与稳定通关选择。",
            iconRes = R.drawable.tool_rogue,
        ),
        Tool(
            id = "guard",
            title = "卫戍协议",
            summary = "明日方舟卫戍协议第三期干员数据：按盟约、等阶筛选，查看特质详情。",
            iconRes = R.drawable.tool_guard,
        ),
        Tool(
            id = "theater",
            title = "热门剧场",
            summary = "每月电视剧、番剧、短视频、沙雕动画、电影与综艺片单，生成分享图。",
            iconRes = R.drawable.tool_theater,
        ),
        Tool(
            id = "hardware",
            title = "数码硬件",
            summary = "台式机、平板、手机与 SoC 选购对比笔记，表格可左右滑动查看。",
            iconRes = R.drawable.tool_hardware,
        ),
        Tool(
            id = "dev-ai",
            title = "编码 AI",
            summary = "编程 AI 海内外套餐对比、自用记录与 $30 额度选型（表格可横滑）。",
            iconRes = R.drawable.tool_dev_ai,
        ),
        Tool(
            id = "wechat-grab",
            title = "公众号拉图",
            summary = "粘贴文章链接，预览勾选后保存到相册，不上传云端。",
            iconRes = R.drawable.tool_wechat_grab,
        ),
        // 暂时不开放：聊天模拟（实现仍在，恢复时取消注释并确认 MainActivity 路由）
        // Tool(
        //     id = "chatmock",
        //     title = "聊天模拟",
        //     summary = "编辑单聊对话，生成 QQ 风格假截图，可保存和分享。",
        //     iconRes = R.drawable.tool_chatmock,
        // ),
    )

    fun visibleTools(adminMode: Boolean): List<Tool> =
        if (adminMode) tools else tools.filter { it.id !in hiddenUnlessAdmin }
}
