package com.qyan.aznews.guard

/**
 * 玩法攻略的两种速查索引：
 * - 按盟约：某个盟约怎么玩，最多推荐 3 套策略。
 * - 按策略：某个策略适合玩哪些盟约。
 *
 * 通用策略（复奏 / 大变 / 杰西卡）几乎哪些盟约都能配，不逐个塞进推荐，
 * 单独放在 [universalStrategies] 里说明。
 */

/** 按盟约看：盟约 + 玩法一句话 + 最多 3 套推荐攻略 ID */
data class CovenantGuideEntry(
    val covenant: String,
    val how: String,
    val guideIds: List<String>,
)

/** 按策略看：策略 + 适合的盟约 + 对应攻略 ID（可为空，表示通用策略） */
data class StrategyGuideEntry(
    val strategy: String,
    val covenants: String,
    val guideId: String?,
)

object GuardGuideIndex {
    /** 通用策略说明：不绑定盟约，多数玩法都能用，所以不列入逐个推荐。 */
    val universalStrategies: List<String> = listOf(
        "复奏 · 通用经济：刷新触发额外叠层、滚雪球，绝大多数玩法都能带，不绑定某个盟约。",
        "大变 · 通用上限：靠变形者外援 + 转职球冲上限，几乎任何盟约都能用来补终端。",
        "杰西卡 · 通用寻呼：定向找牌、稳成型，维多利亚系尤其契合，别的盟约也能用。",
    )

    /** 按盟约：10 大核心盟约的玩法与推荐策略（每个 ≤3）。 */
    val byCovenant: List<CovenantGuideEntry> = listOf(
        CovenantGuideEntry(
            covenant = "叙拉古",
            how = "6叙隐匿+真伤靠攻击段数吃饭；贾维4刷1叙，2本赖到7/8回合上4本后长期停4本。",
            guideIds = listOf("javier-four-bench", "lily-investor"),
        ),
        CovenantGuideEntry(
            covenant = "莱塔尼亚",
            how = "本期最强盟约之一，靠小节铺场；3莱+奥术+精准，羊/折光/雅雅叠层，轮椅成型快。",
            guideIds = listOf("leytania", "custom-random-cash"),
        ),
        CovenantGuideEntry(
            covenant = "乌萨斯",
            how = "临时层数转固定是核心；塔露拉开镜转精准吃镜子增伤，真理开奥术户口、初雪叠迅捷。",
            guideIds = listOf("ursus"),
        ),
        CovenantGuideEntry(
            covenant = "炎",
            how = "3炎提供攻击力，中后期强；风絮叠层+仇白终端，余已无坚守、拜松补丁后带坚守。",
            guideIds = listOf("yan", "susan-slo"),
        ),
        CovenantGuideEntry(
            covenant = "谢拉格",
            how = "凛冽寒风回归但失去稳定不融冰；初雪带迅捷、3本可叠；二本精迅谢可永久停2本双精锐雪猎。",
            guideIds = listOf("two-cost-saria"),
        ),
        CovenantGuideEntry(
            covenant = "萨尔贡",
            how = "本家卡强但盟约效果存在感弱，道中猛、Boss靠外援转职和3精准；佩佩/鸿雪/卡涅利安。",
            guideIds = listOf("custom-random-cash"),
        ),
        CovenantGuideEntry(
            covenant = "卡西米尔",
            how = "部署叠攻；砾反复仰卧起坐叠不屈+卡西米尔，3本找叔叔守线；焰尾两块嫖牌。",
            guideIds = listOf("mechanist-castle", "wildstrike"),
        ),
        CovenantGuideEntry(
            covenant = "维多利亚",
            how = "只看带装备干员数、不看维干员数；4本涤杰+5本塞雷娅双倍叠，9~10回合发力、方差大。",
            guideIds = listOf("victoria", "mephisto", "susan-slo"),
        ),
        CovenantGuideEntry(
            covenant = "阿戈尔",
            how = "吃鱼流，4本找克莱门莎，幽灵鲨/归鲨核心；Pith能定向找魔王，阿维可用蛋把克莱门莎转维。",
            guideIds = listOf("abyssal"),
        ),
        CovenantGuideEntry(
            covenant = "伊比利亚",
            how = "持续法术DOT+弹射，道中几乎不漏；蓝毒兜底，旅骨+海沫双精二每回合16层不屈。",
            guideIds = listOf("iberia", "susan-slo"),
        ),
    )

    /** 按策略：策略适合的盟约（通用策略见 [universalStrategies]，不在此列）。 */
    val byStrategy: List<StrategyGuideEntry> = listOf(
        StrategyGuideEntry("贾维 · 4刷1叙", "叙拉古 + 迅捷", "javier-four-bench"),
        StrategyGuideEntry("鹿哥 · 机械师", "卡西米尔 + 不屈 + 灵巧", "mechanist-castle"),
        StrategyGuideEntry("焰尾 · 骑士团长", "卡西米尔 + 突袭 + 不屈", "wildstrike"),
        StrategyGuideEntry("铃兰 · 获得时触发", "投资人 / 叙拉古 / 迅捷（通用叠层引擎）", "lily-investor"),
        StrategyGuideEntry("苏苏洛 · 结束叠层", "炎 / 维多利亚 / 伊比利亚", "susan-slo"),
        StrategyGuideEntry("杰西卡策略", "维多利亚为主", "victoria"),
        StrategyGuideEntry("涤杰叠层 / 坚守维", "维多利亚 + 坚守", "victoria"),
        StrategyGuideEntry("莫菲丝外援", "维多利亚变体", "mephisto"),
        StrategyGuideEntry("巫恋 · 替身娃娃", "通用换卡（不绑盟约，补卡用）", "wish-fulfilling"),
        StrategyGuideEntry("小贾 · 精灵迅混流", "精准 / 灵巧 / 奥术 / 迅捷等小盟约", "spirit-swift"),
        StrategyGuideEntry("Pith · 吃鱼", "阿戈尔（含阿戈尔维多利亚）", "abyssal"),
        StrategyGuideEntry("随机钱 · 自定义混搭", "莱塔尼亚 / 萨尔贡 / 迅捷 / 灵巧", "custom-random-cash"),
        StrategyGuideEntry("电表倒转 · 复奏经营", "奇迹 / 远见 / 投资人（经济通用）", "reversal"),
        StrategyGuideEntry("远见精灵奥", "精准 / 灵巧 / 奥术 + 远见", "precision-agility"),
        StrategyGuideEntry("二本精迅谢", "谢拉格 + 精准 + 迅捷", "two-cost-saria"),
        StrategyGuideEntry("二本流 · 通用运营", "不限盟约（二本停留运营）", "two-cost-basics"),
    )
}
