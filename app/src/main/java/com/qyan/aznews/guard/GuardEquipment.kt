package com.qyan.aznews.guard

import com.qyan.aznews.R

/**
 * 卫戍协议第三期 · 装备速查。
 *
 * 数据核对自参考项目 Stronghold-Protocol 的 act3autochess-v3_1_1（第三期最新补丁）items.json，
 * 以及 PRTS「卫戍协议·盟约/装备数据库」、233 乐园乘区攻略、NGA 实战帖（均为 2026-11~12）。
 *
 * 分四块：
 * ① 转职装：必须和「变形同构体」（玩家俗称转职球）一起装备，才能给干员开额外盟约户口；
 * ② 层数装：直接加盟约层数，不走转职球；
 * ③ 专武 / 两件组合装；
 * ④ 关键干员适配推荐。
 *
 * 每件普通装备最多 2 件/干员、同名 2 件自动合成进阶（金）；装备后被替换会销毁。
 */

/** 一条「转职装」：和转职球搭配时，可把携带者转为对应盟约户口。 */
data class BondEquip(
    val name: String,
    val tier: Int,
    val price: Int,
    /** 由转职球读取后获得的盟约。 */
    val bond: String,
    val effect: String,
    val icon: Int,
    /** 同一组只显示一张卡；所有维式重锤统一归到「维式重锤系列」。 */
    val group: String = "",
    val note: String = "",
)

/** 直接加盟约层数的装备：不靠转职球，不属于转职装。 */
data class BondLayerEquip(
    val name: String,
    val tier: Int,
    val price: Int,
    val bond: String,
    val effect: String,
    val icon: Int,
)

/** 专武 / 两件组合装。 */
data class SpecialEquip(
    val name: String,
    val tier: Int,
    val price: String,
    val kind: String,
    val effect: String,
    val note: String,
    val icon: Int,
)

/** 关键干员的适配装备推荐。 */
data class OperatorEquip(
    val operator: String,
    val role: String,
    val best: List<String>,
    val alt: List<String>,
    val avoid: List<String>,
    val note: String,
    /** 卡片左侧展示的首选装备图标。 */
    val icon: Int? = null,
)

object GuardEquipment {

    const val HAMMER_GROUP = "维式重锤系列"

    /** 变形同构体：6 阶，携带者获得由另一件携带装备决定的额外盟约。 */
    const val MORPH_NOTE =
        "「变形同构体」就是玩家常说的转职球（6 阶 / 3 费）。它本身不带盟约：" +
        "给干员同时装上【转职球 + 下面任意一件转职装】，干员就额外获得对应盟约户口，" +
        "可凑激活人数、可吃本家效果。" +
        "注意：转职装只是被转职球读取的对应关系，单独装不会开户口；" +
        "额外盟约与已有盟约重复时只显示多个同种、不会重复计数。"

    const val HAMMER_NOTE =
        "所有维式重锤都转维多利亚，包括 6 阶的「终极维式重锤」；" +
        "锤子单独装只是属性装备，配转职球才开维多利亚户口。"

    /**
     * 转职装：第三期 items.json 中 18 个 giveBondId 共对应 24 件装备（维锤占 7 件）。
     * 这里按盟约归并展示，维锤系列合成一张卡。
     */
    val bondEquips: List<BondEquip> = listOf(
        BondEquip("维式重锤", 1, 1, "维多利亚", "攻击力+15%（金+25%）", R.drawable.equip_trap_1041_acarm041, HAMMER_GROUP),
        BondEquip("坚守盾牌", 1, 1, "坚守", "防御力+20%（金+35%）", R.drawable.equip_trap_1047_acarm047),
        BondEquip("不屈弹射器", 2, 1, "不屈", "再部署-30%、生命上限-30%", R.drawable.equip_trap_1056_acarm056),
        BondEquip("战栗维式重锤", 2, 2, "维多利亚", "攻击+20%；地面干员攻击时10%概率战栗2秒", R.drawable.equip_trap_1045_acarm045, HAMMER_GROUP),
        BondEquip("萨尔贡浓茶", 2, 2, "萨尔贡", "技力自然回复+0.15/秒（金+0.25）", R.drawable.equip_trap_1050_acarm050),
        BondEquip("聚合急救箱", 2, 2, "聚合", "友方首次生命低于50%时立刻治疗35%最大生命", R.drawable.equip_trap_1136_acarm136),
        BondEquip("灵巧涡轮手套", 2, 2, "灵巧", "部署后每秒攻速+2（最多20次），受伤则失去", R.drawable.equip_trap_1132_acarm132),
        BondEquip("叙拉古正装", 3, 2, "叙拉古", "攻速+15，左右两侧友军攻速+10", R.drawable.equip_trap_1121_acarm121),
        BondEquip("精准狙击镜", 3, 2, "精准", "打3格及以上目标伤害+30%（金+50%）", R.drawable.equip_trap_1063_acarm063),
        BondEquip("炎国短刀", 3, 2, "炎", "每开一次技能攻击+5%（最多10层）", R.drawable.equip_trap_1040_acarm040),
        BondEquip("迅捷作战粮", 3, 2, "迅捷", "部署得3技力，每个同盟约干员再+3", R.drawable.equip_trap_1051_acarm051),
        BondEquip("阿戈尔重刃", 3, 2, "阿戈尔", "攻击力+40%，攻速-10（金攻击+60%）", R.drawable.equip_trap_1046_acarm046),
        BondEquip("奥术法阵", 3, 1, "奥术", "法抗+20，攻击使目标失去特殊能力5秒", R.drawable.equip_trap_1048_acarm048),
        BondEquip("坚固维式重锤", 3, 2, "维多利亚", "攻击+25%；首次受致命伤保底1血8秒", R.drawable.equip_trap_1043_acarm043, HAMMER_GROUP),
        BondEquip("加速维式重锤", 3, 2, "维多利亚", "攻击+25%、攻速+30", R.drawable.equip_trap_1044_acarm044, HAMMER_GROUP),
        BondEquip("突袭手雷", 3, 1, "突袭", "每次部署后10秒内攻击晕眩2秒", R.drawable.equip_trap_1064_acarm064),
        BondEquip("乌萨斯呼吸器", 3, 2, "乌萨斯", "阻挡+1、攻击+20%，每次再部署叠加（最多2次）", R.drawable.equip_trap_1138_acarm138),
        BondEquip("伊比利亚骨刺刀", 3, 2, "伊比利亚", "每次造成伤害额外造成一次25%攻击的法伤", R.drawable.equip_trap_1133_acarm133),
        BondEquip("卡西米尔竞技旗", 4, 2, "卡西米尔", "部署后15秒伤害提升至135%，随后衰减", R.drawable.equip_trap_1119_acarm119),
        BondEquip("灼燃维式重锤", 4, 2, "维多利亚", "攻击+30%；法伤附带10%灼燃损伤", R.drawable.equip_trap_1042_acarm042, HAMMER_GROUP),
        BondEquip("莱塔尼亚小鼓", 4, 2, "莱塔尼亚", "攻击范围内每次有单位被击倒回复2技力", R.drawable.equip_trap_1134_acarm134),
        BondEquip("谢拉格不融冰", 4, 2, "谢拉格", "造成伤害12%概率施加1.5秒寒冷", R.drawable.equip_trap_1062_acarm062),
        BondEquip("电流维式重锤", 5, 2, "维多利亚", "攻击+30%；5%概率麻痹，打麻痹敌人无视30%防抗", R.drawable.equip_trap_1140_acarm140, HAMMER_GROUP),
        BondEquip(
            "终极维式重锤", 6, 3, "维多利亚",
            "获得场上所有维锤特殊效果，每种带有特殊效果的维锤使自身攻击额外+20%",
            R.drawable.equip_trap_1155_acarm155, HAMMER_GROUP,
            "6 阶最强锤子，同样能配转职球转维多利亚；同时也是维锤流的终端专武。",
        ),
    )

    /** 直接加层数的装备：它们不是转职装，别和转职球混在一起。 */
    val bondLayerEquips: List<BondLayerEquip> = listOf(
        BondLayerEquip(
            "随身身份牌", 1, 1, "所属盟约",
            "装备时销毁，携带者所属盟约层数+3（无需激活盟约）",
            R.drawable.equip_trap_1124_acarm124,
        ),
        BondLayerEquip(
            "卫戍推荐信", 2, 2, "已激活盟约",
            "休整期结束时，携带者所属已激活盟约层数+1",
            R.drawable.equip_trap_1128_acarm128,
        ),
        BondLayerEquip(
            "多功能补剂", 3, 2, "已激活盟约",
            "每次造成伤害时，自身所属已激活盟约临时层数+1（每场最多12层）",
            R.drawable.equip_trap_1131_acarm131,
        ),
    )

    /** 专武 / 两件组合装（第三期实际存在的组合）。 */
    val specialEquips: List<SpecialEquip> = listOf(
        SpecialEquip(
            "变形同构体（转职球）", 6, "3", "转职核心",
            "携带者获得由另一件装备决定的额外盟约；与转职装搭配可给任意干员开盟约户口。",
            "任意转职流派的核心。额外盟约与已有重复不重复计数。",
            R.drawable.equip_trap_1073_acarm073,
        ),
        SpecialEquip(
            "天马之耀（天马之枪+天马之盔）", 6, "3+3", "组合·攻防一体",
            "天马之枪攻击+50%；天马之盔生命+60%；凑齐后额外伤害附带30%真实伤害、每秒回8%最大生命。",
            "卡西米尔系终端的顶级专武组合，撑血+真伤。",
            R.drawable.equip_trap_1156_acarm156,
        ),
        SpecialEquip(
            "动能轰击弩（动能加速器+动能单手弩）", 6, "3+2", "组合·攻速",
            "加速器每次攻击/治疗攻速+2（最高60层）；单手弩30%概率本次攻击力提升至130%；凑齐后组合。",
            "适合高频攻击/治疗的核心；大丑、阿戈尔可用。",
            R.drawable.equip_trap_1151_acarm151,
        ),
        SpecialEquip(
            "汲取者之镰（汲取者之心+汲取者之喙）", 6, "3+2", "组合·吸血爆发",
            "之心攻击+30%攻速+30、每秒流失1%血；之喙伤害5%吸血；凑齐后组合。",
            "地面 C 的续航爆发装，需注意掉血。",
            R.drawable.equip_trap_1154_acarm154,
        ),
        SpecialEquip(
            "驱逐者防暴装备（驱逐者警棍+驱逐者瓦斯）", 6, "2+3", "组合·控场增伤",
            "警棍对受异常影响敌人伤害+30%；瓦斯使范围内敌人异常状态时间+100%；凑齐后组合。",
            "配合晕眩/冻结/恐惧体系（如突袭手雷）很强。",
            R.drawable.equip_trap_1145_acarm145,
        ),
        SpecialEquip(
            "不退者卫护系统（不退者之盾+不退者力场）", 6, "2+3", "组合·免控阻挡",
            "之盾免疫晕眩/冻结；力场阻挡+2、每挡一个单位生命和防御+20%；凑齐后组合。",
            "对策晕锤、冰冻 Boss 与冲刺猪。",
            R.drawable.equip_trap_1148_acarm148,
        ),
        SpecialEquip(
            "可靠怀表", 4, "2", "回转专武",
            "携带者技能开启所需技力-20%，但技能期间攻击速度-25%。",
            "脱手技/火雨/旅骨的核心回转装；道中清怪关键是给旅骨。",
            R.drawable.equip_trap_1137_acarm137,
        ),
        SpecialEquip(
            "源石溶剂", 1, "1", "自残增伤",
            "携带者每秒流失60血，攻击力+40%（金+60%）；全场敌人类我方单位同样受影响。",
            "大丑、砾等自残流的核心增伤装。",
            R.drawable.equip_trap_1125_acarm125,
        ),
        SpecialEquip(
            "博士投影", 5, "5", "晋升专用",
            "任意干员可装备，下回合开始时销毁并使该干员晋升为精锐（金）。",
            "把关键卡一键升精锐；进阶版即时生效。",
            R.drawable.equip_trap_1071_acarm071,
        ),
        SpecialEquip(
            "寻呼模块", 4, "4", "筛牌专用",
            "装备时销毁，立即特殊刷新一次调度中心，出现至多3名与该干员第一盟约相同的干员，免费获取1名。",
            "定向找本盟约关键牌，版本答案级筛牌装。",
            R.drawable.equip_trap_1075_acarm075,
        ),
        SpecialEquip(
            "人事部文档", 6, "4", "部署位专用",
            "装备时销毁，最大可部署人数变为9。",
            "需要第9个部署位时（如 6 人盟约+外援）的决胜装。",
            R.drawable.equip_trap_1070_acarm070,
        ),
    )

    /** 关键干员适配装备（来自各攻略与实战帖的共识）。 */
    val operatorEquips: List<OperatorEquip> = listOf(
        OperatorEquip(
            "旅骨（伊比利亚）", "道中叠层核心",
            listOf("可靠怀表", "莱塔尼亚小鼓"),
            listOf("萨尔贡浓茶", "迅捷作战粮", "雪祀之衣", "伊比利亚骨刺刀 / 阿戈尔重刃"),
            listOf("灵巧涡轮手套（脱手技不吃攻速）"),
            "道中最关键是给旅骨回转：怀表+小金鼓（敌人倒下回2技力），5绝技+怀表可无限技能覆盖；" +
                "雪祀之衣阻挡-1可往前站，灵活站位。社区原话：旅骨配六伊减速基本能删除绝大部分道中。",
            R.drawable.equip_trap_1137_acarm137,
        ),
        OperatorEquip(
            "蓝毒（伊比利亚）", "Boss 主 C",
            listOf("灵巧涡轮手套", "动能加速器"),
            listOf("伊比利亚骨刺刀", "锤子 / 炎刀（攻击力）", "伪装服（远程/飞机波）"),
            listOf("精准狙击镜", "动能单手弩（增伤装对毒无效）"),
            "毒是持续法伤，只吃挂毒者攻击白值、不吃增伤乘区：攻速（挂毒频率）+攻击力优先，别带精准镜/弩；" +
                "她很脆，有远程/飞机补一件伪装服。",
            R.drawable.equip_trap_1132_acarm132,
        ),
        OperatorEquip(
            "涤火杰西卡 / 塞雷娅（维多利亚）", "叠层引擎",
            listOf("装备位尽量塞满（本家按带装备人数叠层）"),
            listOf("维式重锤系列", "加速维式重锤", "终极维式重锤"),
            listOf("—"),
            "维多利亚本家只看带装备的干员数量：1费装备看到就拿先囤，4本碰杰西卡后一次性给全场装上。" +
                "塞雷娅别合成金色（复制效果一样，金了浪费）。",
            R.drawable.equip_trap_1041_acarm041,
        ),
        OperatorEquip(
            "玛恩纳·叔叔（卡西米尔）", "吃层终端",
            listOf("动能单手弩 / 动能加速器", "卡西米尔竞技旗"),
            listOf("天马之枪（+天马之盔）", "精准狙击镜", "霸体/钢板保命装"),
            listOf("—"),
            "增伤+攻速+保命，极度推荐精锐（金叔叔）；卡西米尔旗社区称必抓；站位放蓝门附近别往后塞。" +
                "彩虹药/源石溶剂是给大丑/砾/耀骑士的，别都给叔叔。",
            R.drawable.equip_trap_1063_acarm063,
        ),
        OperatorEquip(
            "霍尔海雅·雅雅（精准/奥术）", "叠层+输出",
            listOf("精准狙击镜", "奥术法阵"),
            listOf("灵巧涡轮手套", "骨刺刀（cos 奥术层数）"),
            listOf("—"),
            "带1技能叠精准奥术；12-02 后雅雅被削，一派给雅雅转灵巧/精准。" +
                "莫菲丝玩法里金骨刺刀≈叠75层奥术、两把≈200层，可放弃奥术叠层全靠骨刺刀 cos。",
            R.drawable.equip_trap_1063_acarm063,
        ),
        OperatorEquip(
            "大丑·暴躁铁皮（森蚺）", "主 C",
            listOf("源石溶剂", "卡西米尔竞技旗 + 精准狙击镜（配转职球）"),
            listOf("骨刺刀（伊比利亚）", "动能加速器", "汲取者之镰"),
            listOf("—"),
            "莱塔尼亚转职(车尔尼送小鼓)+精准转职(格雷伊送狙击镜)买卡就送，最后听缪缪转职给大丑；" +
                "怕隐匿/远程怪就补回血或吸血装，白铁可不断让他原地练功维持技能。",
            R.drawable.equip_trap_1125_acarm125,
        ),
        OperatorEquip(
            "耀骑士临光（卡西米尔）", "不屈仰卧起坐砸 Boss",
            listOf("源石溶剂", "不屈弹射器"),
            listOf("突袭手雷（码头转突袭）", "骑士旗"),
            listOf("—"),
            "2技能部署不占人口、技能结束自动撤退→触发不屈复活→落地真伤+晕眩，反复跳砸。" +
                "上一位需是卡西米尔干员、要3不屈回转；原石溶剂后期给她能显著加快循环。",
            R.drawable.equip_trap_1125_acarm125,
        ),
        OperatorEquip(
            "塔露拉（乌萨斯）", "主 C",
            listOf("精准狙击镜（配转职球转精准，最高贵增伤）"),
            listOf("乌萨斯呼吸器", "伊比利亚骨刺刀等乘区装备"),
            listOf("—"),
            "狙击镜配转职球转精准是最强增伤；Boss 回合精锐奥尔加神鞭启动，优先给奥尔加伊比利亚刀等乘区装。",
            R.drawable.equip_trap_1063_acarm063,
        ),
        OperatorEquip(
            "克莱门莎 / 阿戈尔终端", "主 C",
            listOf("阿戈尔重刃", "M3茧甲"),
            listOf("动能单手弩", "精准狙击镜（第二个克莱门莎可带）"),
            listOf("—"),
            "4本后尽快找克莱门莎，「元素爆发期间增伤」的球优先给她；有两个克莱门莎时一个穿M3茧甲、一个带狙击镜。",
            R.drawable.equip_trap_1046_acarm046,
        ),
        OperatorEquip(
            "奶位通用（ff0/夜莺/瑰盐等）", "治疗/生存",
            listOf("迅捷作战粮 + 莱塔尼亚小鼓（一粮一鼓）"),
            listOf("护盾无人机", "聚合急救箱"),
            listOf("—"),
            "迅捷作战粮给初动慢、覆盖时间长的技能（如奶羊）；一粮一鼓是奶位常见配置。" +
                "瑰盐可带聚合剂补聚合层数。",
            R.drawable.equip_trap_1051_acarm051,
        ),
    )

    val sources: List<Pair<String, String>> = listOf(
        "参考项目 Stronghold-Protocol · act3autochess-v3_1_1/items.json（第三期装备数据）" to "",
        "装备图标：ArknightsAssets2 · shopitemicon（游戏内原图）" to "",
        "PRTS《卫戍协议·盟约/装备数据库》（装备基础/进阶效果）" to "https://prts.wiki/w/%E5%8D%AB%E6%88%8D%E5%8D%8F%E8%AE%AE%EF%BC%9A%E7%9B%9F%E7%BA%A6/PRTS%E7%9B%9F%E7%BA%A6%E8%AE%B0%E5%BD%95/%E8%A3%85%E5%A4%87%E6%95%B0%E6%8D%AE%E5%BA%93",
        "233 乐园《卫戍协议规程超详细攻略·乘区机制解析》（转职装/专武点评）" to "https://www.233leyuan.com/post-detail/2123106533306544128",
        "NGA《伊比利亚心得分享》（旅骨怀表/蓝毒攻速装）" to "https://bbs.nga.cn/read.php?tid=47990583",
        "NGA《发现很多人不会玩伊比利亚聚合坚守》（蓝毒别带精准镜弩）" to "https://bbs.nga.cn/read.php?tid=47911041",
        "VGTip《精准莱塔尼亚转大丑》（买卡送转职装/大丑出装）" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-wo-you-yan.html",
        "NGA《5000 字长文浅谈大盟约运营》（旅骨小鼓/温蒂转精准/维锤）" to "https://bbs.nga.cn/read.php?tid=47953257",
    )
}
