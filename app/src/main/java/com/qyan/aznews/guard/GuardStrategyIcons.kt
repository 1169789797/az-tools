package com.qyan.aznews.guard

import com.qyan.aznews.R

/**
 * 策略（band）图标映射。图标来自游戏内官方 bandicon 资源，文件名即 iconId。
 * 用于攻略卡片 / 按策略列表左侧展示，帮助新手把社区俗称和游戏内头像对上。
 *
 * 俗称对照（第三期）：
 * - 贾维 = 团伙行动(chiave)；鹿哥/机械师 = 精巧设计(acfend)
 * - 大变 = 变形同构(damaztic)；杰西卡 = 集结指示(jesica)
 * - 复奏 = 二重奏(liesel)；铃兰 = 御守之力(lisa)；苏苏洛 = 强制休整(susuro)
 * - 小贾斯汀 = 私募基金(justin)；巫恋 = 替身娃娃(vodfox)
 * - 焰尾 = 骑士团长(flamtl)；Pith = 优等生(pith)
 * - 各盟约策略：车尔尼/莱塔尼亚(pianst)、凛冬/乌萨斯(headb2)、棘刺/伊比利亚(thorn2)、
 *   杜遥夜/炎(duyaoy)、休露丝/谢拉格(sciurus)、耶拉(kjera)、娜仁图亚/萨尔贡(narant)、
 *   洛洛/维多利亚(rockr)、歌蕾蒂娅/阿戈尔(glady)、裁度/叙拉古(talr) 等。
 */

/** 攻略 id → 主策略图标 */
private val guideIcons: Map<String, Int> = mapOf(
    "reversal" to R.drawable.icon_liesel,             // 电表倒转 · 复奏
    "precision-agility" to R.drawable.icon_liesel,    // 远见精灵奥 · 复奏/大变
    "leytania" to R.drawable.icon_pianst,             // 莱塔尼亚 · 车尔尼
    "ursus" to R.drawable.icon_headb2,                // 乌萨斯 · 凛冬
    "iberia" to R.drawable.icon_thorn2,               // 伊比利亚 · 引星棘刺
    "victoria" to R.drawable.icon_jesica,             // 坚守维 · 杰西卡策略
    "abyssal" to R.drawable.icon_pith,                // 阿戈尔 · Pith 吃鱼
    "yan" to R.drawable.icon_duyaoy,                  // 灵巧炎 · 杜遥夜
    "mephisto" to R.drawable.icon_damaztic,           // 完美之莫 · 大变
    "spirit-swift" to R.drawable.icon_justin,         // 精灵迅 · 小贾斯汀
    "two-cost-saria" to R.drawable.icon_durnar,       // 二本精迅谢 · 坚雷
    "two-cost-basics" to R.drawable.icon_zumama,      // 二本流通用 · 森蚺/暴躁铁皮
    "wish-fulfilling" to R.drawable.icon_vodfox,      // 巫恋 · 替身娃娃
    "susan-slo" to R.drawable.icon_susuro,            // 苏苏洛 · 结束叠层
    "wildstrike" to R.drawable.icon_flamtl,           // 焰尾 · 骑士团长
    "javier-four-bench" to R.drawable.icon_chiave,    // 贾维 · 四刷一叙
    "custom-random-cash" to R.drawable.icon_ayaji,    // 随机钱 · 追随者随机指令
    "mechanist-castle" to R.drawable.icon_acfend,     // 鹿哥 · 机械师
)

/**
 * 策略名关键词 → 图标。按策略视图里的条目名做模糊匹配，命中靠前的规则优先。
 * 顺序讲究：先匹配更具体的俗称（如「涤杰」先于「杰西卡」通用词）。
 */
private val strategyRules: List<Pair<String, Int>> = listOf(
    "贾维" to R.drawable.icon_chiave,
    "鹿哥" to R.drawable.icon_acfend,
    "机械师" to R.drawable.icon_acfend,
    "精巧设计" to R.drawable.icon_acfend,
    "焰尾" to R.drawable.icon_flamtl,
    "骑士团长" to R.drawable.icon_flamtl,
    "铃兰" to R.drawable.icon_lisa,
    "苏苏洛" to R.drawable.icon_susuro,
    "涤杰" to R.drawable.icon_jesica,
    "坚守维" to R.drawable.icon_jesica,
    "杰西卡" to R.drawable.icon_jesica,
    "莫菲丝" to R.drawable.icon_damaztic,
    "大变" to R.drawable.icon_damaztic,
    "变形" to R.drawable.icon_damaztic,
    "巫恋" to R.drawable.icon_vodfox,
    "精灵迅" to R.drawable.icon_justin,
    "小贾" to R.drawable.icon_justin,
    "私募基金" to R.drawable.icon_justin,
    "随机钱" to R.drawable.icon_ayaji,
    "Pith" to R.drawable.icon_pith,
    "吃鱼" to R.drawable.icon_pith,
    "复奏" to R.drawable.icon_liesel,
    "电表倒转" to R.drawable.icon_liesel,
    "远见精灵奥" to R.drawable.icon_liesel,
    "二本精迅谢" to R.drawable.icon_sciurus,
    "谢拉格" to R.drawable.icon_sciurus,
    "耶拉" to R.drawable.icon_kjera,
    "二本流" to R.drawable.icon_zumama,
    "大丑" to R.drawable.icon_zumama,
    "莱塔尼亚" to R.drawable.icon_pianst,
    "车尔尼" to R.drawable.icon_pianst,
    "乌萨斯" to R.drawable.icon_headb2,
    "凛冬" to R.drawable.icon_headb2,
    "伊比利亚" to R.drawable.icon_thorn2,
    "棘刺" to R.drawable.icon_thorn2,
    "炎" to R.drawable.icon_duyaoy,
    "杜遥夜" to R.drawable.icon_duyaoy,
    "萨尔贡" to R.drawable.icon_narant,
    "维多利亚" to R.drawable.icon_rockr,
    "阿戈尔" to R.drawable.icon_glady,
    "叙拉古" to R.drawable.icon_talr,
    "坚雷" to R.drawable.icon_durnar,
    "缪尔赛思" to R.drawable.icon_mlyss,
    "诗怀雅" to R.drawable.icon_swire2,
    "坎诺特" to R.drawable.icon_cannot,
    "渡桥" to R.drawable.icon_mitm,
    "克莱门莎" to R.drawable.icon_clementia,
    "玛恩纳" to R.drawable.icon_mlynar,
    "佩佩" to R.drawable.icon_pepe,
    "望" to R.drawable.icon_wang,
)

object GuardStrategyIcons {
    /** 取攻略主策略图标；没有映射返回 null。 */
    fun forGuide(id: String): Int? = guideIcons[id]

    /** 按策略名关键词取图标；匹配不到返回 null。 */
    fun forStrategy(name: String): Int? =
        strategyRules.firstOrNull { name.contains(it.first, ignoreCase = true) }?.second
}
