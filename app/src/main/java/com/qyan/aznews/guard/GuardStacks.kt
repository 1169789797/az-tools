package com.qyan.aznews.guard

/**
 * 卫戍协议第三期「盟约叠层」速查。
 *
 * 整理各核心盟约的叠层手法：核心叠层干员（阶数 + 效果）、分阶段操作、无需专门堆叠的干员。
 * 干员名与效果以本地第三期数据（GuardData.kt / Stronghold-Protocol act3autochess-v3_1）为准，
 * 手法逻辑参考 2026-11~12 社区攻略（见每条 sources）。数值随版本变动，以游戏内为准。
 */

/** 单个叠层干员 */
data class StackOperator(
    val name: String,
    /** 等阶 1~6 */
    val tier: Int,
    /** 效果概述（本家/协同盟约、层数与触发条件） */
    val effect: String,
    /** 是否核心叠层手 */
    val core: Boolean = false,
)

/** 一个阶段的手法说明 */
data class StackPhase(
    val title: String,
    val detail: String,
)

/** 一个盟约的叠层速查 */
data class CovenantStack(
    val id: String,
    val name: String,
    /** 定位标签，如「T0 · 刷新多倍」 */
    val tag: String,
    /** 叠层机制一句话概括 */
    val mechanic: String,
    /** 叠层特点说明 */
    val summary: String,
    val operators: List<StackOperator>,
    /** 分阶段手法 */
    val phases: List<StackPhase>,
    /** 不需要专门堆叠 / 注意点 */
    val skip: List<String>,
    /** 标题 -> 链接 */
    val sources: List<Pair<String, String>>,
)

object GuardStacks {
    val all: List<CovenantStack> = listOf(
        CovenantStack(
            id = "syracuse",
            name = "叙拉古",
            tag = "T0 · 刷新多倍获得",
            mechanic = "靠「刷新」与「获得时」反复触发叠层，战斗期单靠击杀太慢，核心是多倍获得。",
            summary = "叙拉古层数的本质是「免费/主动刷新 + 获得时多倍触发」。复奏把每次首次主动刷新变成层数，奥斯塔、忍冬提供免费刷新当燃料，安洁莉娜（与铃兰）把「获得时」类效果翻倍数次。投资人只作为获得时倍率放大器，正常玩法不必硬憋 100 层。",
            operators = listOf(
                StackOperator("复奏", 2, "Ⅱ阶·持续叠加：每回合首次主动刷新使【莱塔尼亚】【叙拉古】层数+2，整备区也生效。最便宜的叙拉古层数引擎。", core = true),
                StackOperator("奥斯塔", 2, "Ⅱ阶·整备能力：〈获得时〉获得一次免费刷新（贾维策略下二本一张约给 3 刷）。刷新链的燃料。", core = true),
                StackOperator("忍冬", 3, "Ⅲ阶·整备能力：〈获得时〉获得数次免费刷新，触发后升级至多 3 次；新版还会增加叙拉古+迅捷层数。主要一次性来源。", core = true),
                StackOperator("安洁莉娜", 4, "Ⅳ阶·持续叠加：〈休整期结束时〉本回合每刷新 1 次使【叙拉古】+2（上限8）、【奇迹】+1（上限4）。多倍获得的关键开关。", core = true),
                StackOperator("拉普兰德", 1, "Ⅰ阶·单次叠加：〈获得时〉【叙拉古】层数+2；六阶荒芜拉普兰德晋升精锐后使全体叙拉古干员击倒时+2层，保底与滚雪球。", core = true),
                StackOperator("铃兰", 5, "Ⅴ阶·特异化：〈进入休整期时〉触发身前一格干员的「获得时」类效果——把忍冬/拉狗/投资人的获得时反复滚动。", core = true),
                StackOperator("伺夜", 3, "Ⅲ阶·持续叠加：战斗中每击倒一名敌人使【叙拉古】【精准】+2（每回合至多8层），兼任清杂。"),
            ),
            phases = listOf(
                StackPhase("① 前期 · 起手叠层", "主要靠复奏刷新、奥斯塔免费刷新、忍冬获得，以及拉普兰德等其他本家。1~3 回合出复奏、凑云迹开奇迹，前期别速本。"),
                StackPhase("② 中期 · 安洁莉娜放大", "安洁莉娜（Ⅳ阶刷新手）进场，把本回合的刷新次数转成大量叙拉古层数；奥斯塔、忍冬继续供刷新。"),
                StackPhase("③ 后期 · 铃兰 + 投资人多倍", "Ⅴ阶铃兰 + 投资人 3，靠「获得时」多倍触发放大层数；铃兰技能点忍冬同叠叙+迅捷。投资人到 100 层后获得时额外触发，但正常玩法不必硬憋。"),
            ),
            skip = listOf(
                "叙拉古一般不需要空弦、佩佩、折光来叠层——它们属通用/其他体系叠层手。",
                "铃兰叙不建议硬憋 100 投资人：叙拉古自身缺经济，憋投人前期打不过、回本难；100 投更适合铃兰炎/倒转。",
                "斥罪、贝洛内不负责叠层，是吃层数的输出终端。",
                "道中清杂靠复奏+奥斯塔，大怪靠伺夜+忍冬；一般不上贝洛内/斥罪（除非凑 6 羁绊）。",
            ),
            sources = listOf(
                "VGTip《三期第一个补丁后各盟约与环境变化》（12-02）" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-san-qi-de.html",
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
                "NGA《铃兰叙到底咋玩》" to "https://bbs.nga.cn/read.php?tid=48064617",
                "NGA《铃兰叙没必要叠100投资人》（2026-12-09）" to "https://ngabbs.com/read.php?tid=48067506",
            ),
        ),
        CovenantStack(
            id = "leytania",
            name = "莱塔尼亚",
            tag = "T0 · 精准+奥术双线",
            mechanic = "层数靠「击倒敌人」持续叠加，需要清杂；同时吃精准、奥术两条小盟约线。",
            summary = "本期最值得叠的新核心之一。折光在休整期稳定给层，复奏补刷新层；战斗中靠黑键、小羊击倒叠层，华法琳对着霍尔海雅协助叠。成型是 3 莱 3 奥 3 精准 + 2~3 聚合。道中只开 3 莱留位置给叠层，打 Boss 再考虑 6 莱。",
            operators = listOf(
                StackOperator("折光", 2, "Ⅱ阶·持续叠加：〈休整期结束时〉使【莱塔尼亚】层数+4。最稳定的局外叠层手。", core = true),
                StackOperator("复奏", 2, "Ⅱ阶·持续叠加：每回合首次主动刷新使【莱塔尼亚】【叙拉古】+2，整备区也生效。", core = true),
                StackOperator("黑键", 4, "Ⅳ阶·持续叠加：战斗中击倒敌人使【莱塔尼亚】【精准】+1（每回合至多8层）。精英主力（注意版本对叠层的削弱）。", core = true),
                StackOperator("艾雅法拉", 4, "Ⅳ阶·作战能力：战斗中【莱塔尼亚】【奥术】每叠 2 层，自身技力回复+0.02/秒、攻击+1%。吃层终端。", core = true),
                StackOperator("纯烬艾雅法拉", 5, "Ⅴ阶·持续叠加：战斗中击倒敌人使【莱塔尼亚】【聚合】+2（每场至多20层），推高上限。"),
                StackOperator("薇薇安娜", 5, "Ⅴ阶·持续叠加：使场上同盟约干员本回合战斗期叠层上限+7，是叠层上限放大器。"),
                StackOperator("地灵", 1, "Ⅰ阶·持续叠加：战斗中击倒敌人使【莱塔尼亚】+1（每回合至多1层），前期兜底。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "二本靠折光、复奏打底；道中只开 3 莱，把位置留给叠层手。"),
                StackPhase("② 中期 · 三线同开", "Ⅳ阶凑齐黑键、小羊、霍尔海雅，让华法琳对着霍尔海雅协助叠层，精准/奥术/莱塔尼亚三线同开。"),
                StackPhase("③ 后期 · 推上限", "Ⅴ阶补纯烬艾雅法拉、M3、薇薇安娜推高上限；打 Boss 时小羊吃攻速，可上 6 莱。"),
            ),
            skip = listOf(
                "精准和奥术同时被 ban 时非常难受。",
                "黑键近期被削（叠层降到 1 层），不要按旧版数值估算。",
                "地灵上限低，仅作前期过渡。",
            ),
            sources = listOf(
                "VGTip《从夯到拉强度榜+运营技巧》" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-gong-lve-cong.html",
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
            ),
        ),
        CovenantStack(
            id = "ursus",
            name = "乌萨斯",
            tag = "T0 · 击倒叠临时层",
            mechanic = "所有乌萨斯干员击倒单位即叠「临时层数」，关键是「临时转固定」。",
            summary = "机制特殊：击倒就给临时层数（2 层起，塔露拉在场翻倍到 4 层、6 人时更高），所以核心不是单一输出，而是「转化手」把临时层转成固定层。也可以作为 3 人外挂给别的大盟约补强。",
            operators = listOf(
                StackOperator("折桠", 1, "Ⅰ阶·持续叠加：〈进入休整期时〉转化 2 层【乌萨斯】临时层为固定层。", core = true),
                StackOperator("乌啾", 3, "Ⅲ阶·持续叠加：〈进入休整期时〉场上每有一名乌萨斯干员，转化 1 层临时层为固定层。", core = true),
                StackOperator("塔露拉", 6, "Ⅵ阶·持续叠加：战斗中乌萨斯强化，击倒叠的临时层提升至 4 层，6 名不同乌萨斯时 6 层。主 C 兼叠层核心。", core = true),
                StackOperator("烈夏", 1, "Ⅰ阶·持续叠加：〈战斗开始时〉使【乌萨斯】临时层数+4，前期过渡。"),
                StackOperator("冻河", 5, "Ⅴ阶·持续叠加：战斗中击倒敌人使【乌萨斯】【迅捷】+1（每场至多16层），负责叠层。", core = true),
                StackOperator("赫拉格", 4, "Ⅳ阶·持续叠加：战斗中部署使【乌萨斯】【突袭】+4（每场至多12层）。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "折桠、真理、烈夏过渡，3 乌吃基础白值打悬赏或高危波次。"),
                StackPhase("② 中期 · 转化", "靠折桠/乌啾把击倒产出的临时层数转成固定层；上 4 碰 5，赫拉格、维伊开盟约。"),
                StackPhase("③ 后期", "有皇帝就上 5，找转职球给通用叠层手凑金皇帝；塔露拉做主 C 同时叠临时层。"),
            ),
            skip = listOf(
                "主打法术伤害，怕减法伤和隐匿怪，对空一般。",
                "中后期刚需东可和塔露拉；联机三人抢乌萨斯内耗严重。",
                "乌萨斯很适合当外挂：3 乌给别的大盟约补强很好用。",
            ),
            sources = listOf(
                "VGTip《从夯到拉强度榜+运营技巧》" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-gong-lve-cong.html",
                "TapTap《新版卫戍协议全阵营一览》" to "https://www.taptap.cn/moment/866678319976809434",
            ),
        ),
        CovenantStack(
            id = "yan",
            name = "炎",
            tag = "T0 · 获得时多倍",
            mechanic = "「多倍获得」最典型的盟约：靠大量「获得时」效果一回合叠满。",
            summary = "炎是本期唯一值得认真追 100 投资人的体系，因为经济能自洽。诗怀雅给钱、奥斯塔免费刷新，风絮按本回合获得干员数叠层；配合铃兰/华法琳把「获得时」反复触发，一回合能叠几十上百层。",
            operators = listOf(
                StackOperator("拜松", 1, "Ⅰ阶·单次叠加：〈获得时〉【炎】层数+2，兼理财（8 块得 5 人还能卖）。", core = true),
                StackOperator("风絮", 3, "Ⅲ阶·持续叠加：〈休整期结束时〉本回合每获得 1 名干员使【炎】【聚合】+2（每回合至多16层）。", core = true),
                StackOperator("仇白", 4, "Ⅳ阶·单次叠加：〈获得时〉【炎】【灵巧】+6。", core = true),
                StackOperator("黍", 5, "Ⅴ阶·单次叠加：〈获得时〉【炎】+8、【远见】+4，一次性大额叠层。", core = true),
                StackOperator("夕", 6, "Ⅵ阶·持续叠加：〈休整期结束时〉本回合每获得 1 名干员使【炎】【奥术】+2（每回合至多24层）。", core = true),
                StackOperator("烛煌", 6, "Ⅵ阶·持续叠加：战斗中敌人触发元素损伤爆发使【炎】【维多利亚】+1（每回合至多12层）。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "拜松拿聚合和对子，碰风絮开 3 炎或聚合启动；炎不要开 6，本家垃圾牌多。"),
                StackPhase("② 中期", "凑仇白、黍等「获得时」叠层手；每回合尽量多拿干员喂风絮。"),
                StackPhase("③ 后期 · 多倍获得", "铃兰 + 投资人 + 诗怀雅经济自洽，靠获得时多倍触发冲上限；可追 100 投资人博倒转。"),
            ),
            skip = listOf(
                "6 炎是陷阱：本家垃圾牌太多，道中不要开 6 炎；奥术炎同样是陷阱。",
                "炎基本不上 5、6 本：叠层和风絮没本质差距，不如多找塞雷娅、黍。",
                "矩、乌有已移出卡池，旧攻略里「凑 3 炎」的说法过时。",
            ),
            sources = listOf(
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
                "NGA《到底谁教的铃兰叙要叠100投资人》" to "https://ngabbs.com/read.php?tid=48067506",
            ),
        ),
        CovenantStack(
            id = "kjerag",
            name = "谢拉格",
            tag = "T2 · 需配迅捷",
            mechanic = "叠层靠「冻结」，现在必须同时叠迅捷才叠得快。",
            summary = "三期被削最狠的核心盟约：失去不融冰神力、锏削弱、灵巧削弱。叠层必须伴随迅捷体系，否则层数起不来；Key 牌多且高本，迅捷成型前战力接近没有，但保留上限。",
            operators = listOf(
                StackOperator("雪猎", 2, "Ⅱ阶·单次叠加：〈获得时〉【谢拉格】【精准】+4。", core = true),
                StackOperator("初雪", 3, "Ⅲ阶·持续叠加：战斗中敌人进入冻结使【谢拉格】+1（每回合至多16层）。", core = true),
                StackOperator("灵知", 4, "Ⅳ阶·整备能力：〈获得时〉获得一次特殊刷新，下次刷新至少出现一名谢拉格干员。", core = true),
                StackOperator("圣聆初雪", 5, "Ⅴ阶·持续叠加：战斗中敌人陷入冻结使【谢拉格】+1（每回合至多24层）并回技力。", core = true),
                StackOperator("凛御银灰", 5, "Ⅴ阶·持续叠加：身前一格【谢拉格】【灵巧】干员本场叠层上限+75%，上限放大器。", core = true),
                StackOperator("锏", 6, "Ⅵ阶·作战能力：战斗中【卡西米尔】【谢拉格】【莱塔尼亚】每叠 6 层，技力回复+0.01/秒、生命上限+1%。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "雪猎、极光等低本牌叠层；记得配迅捷，别单堆谢拉格。"),
                StackPhase("② 中期", "初雪、灵知进场，冻结体系 + 特殊刷新保证谢拉格牌与层数同步。"),
                StackPhase("③ 后期", "圣聆初雪、凛御银灰推高叠层上限；大初雪带 1、贝贝带 1 站桩。"),
            ),
            skip = listOf(
                "失去不融冰神力、锏/灵巧被削，三期强度从上期 T0 跌到 T2。",
                "不专门叠迅捷的谢拉格基本别玩。",
                "Key 牌多且高本，迅捷成型前战力很弱。",
            ),
            sources = listOf(
                "VGTip《三期第一个补丁后各盟约与环境变化》" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-san-qi-de.html",
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
            ),
        ),
        CovenantStack(
            id = "sargon",
            name = "萨尔贡",
            tag = "T3 · 开技能爆发",
            mechanic = "靠「开技能」触发的持续叠层，单点爆发式。",
            summary = "精准削弱的最大受害者，失去三精准伟力后上限偏低。层数靠少数几张开技能叠层的卡（鸿雪、泡泡、艾丝黛尔），主力输出与上限依赖精准体系，等修复。",
            operators = listOf(
                StackOperator("艾丝黛尔", 1, "Ⅰ阶·持续叠加：战斗中每开一次技能使【萨尔贡】+1（每回合至多2层），兜底。"),
                StackOperator("泡泡", 2, "Ⅱ阶·持续叠加：战斗中每开一次技能使【萨尔贡】【坚守】+2（每回合至多4层）。", core = true),
                StackOperator("森蚺", 4, "Ⅳ阶·持续叠加：战斗中部署使【萨尔贡】【不屈】+4（每回合至多12层）。"),
                StackOperator("佩佩", 5, "Ⅴ阶·持续叠加：周围八格每有单位沉睡/眩晕，使自身及身后一格干员层数+1（每回合至多9层）。"),
                StackOperator("鸿雪", 5, "Ⅴ阶·持续叠加：战斗中每开一次技能使【萨尔贡】【精准】+4（每回合至多16层），核心上限叠层手。", core = true),
                StackOperator("卡涅利安", 3, "Ⅲ阶·整备能力：〈获得时〉获得一件「迅捷作战粮」（装备/转职向）。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "艾丝黛尔、泡泡开技能叠层；至简可配华法琳快速叠。"),
                StackPhase("② 中期", "森蚺、卡涅利安等补盟约与装备；优先保精准线。"),
                StackPhase("③ 后期", "鸿雪（开技能 +4 精准层）是主要上限，配三精准体系打爆发。"),
            ),
            skip = listOf(
                "精准被削后上限极低，整体刮痧；道中失去狮蝎后也偏弱。",
                "等三精准修复后再考虑作为主盟约。",
            ),
            sources = listOf(
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
                "NGA《盟约玩法强度排行》" to "https://ngabbs.com/read.php?page=1&tid=46389769",
            ),
        ),
        CovenantStack(
            id = "kazimierz",
            name = "卡西米尔",
            tag = "T1 · 部署即叠",
            mechanic = "层数靠「部署/被击倒」触发，成型快、不吃经济。",
            summary = "卡西米尔本来就是靠道中兜底 + 下限高的 T1，远牙、砾天生就够叠，不需要专门堆叠层手。 Flint/瑕光按部署叠层，玛恩纳、锏是吃层终端。",
            operators = listOf(
                StackOperator("野鬃", 1, "Ⅰ阶·持续叠加：战斗中部署使【卡西米尔】+1（每回合至多2层）。"),
                StackOperator("砾", 2, "Ⅱ阶·持续叠加：战斗中部署使【卡西米尔】【不屈】+2（每场至多12层），放最前面多次部署反复叠。", core = true),
                StackOperator("瑕光", 3, "Ⅲ阶·持续叠加：战斗中部署使自身已激活盟约+3（每场至多9层）。", core = true),
                StackOperator("远牙", 4, "Ⅳ阶·作战能力：击倒敌人使范围内及整备区干员再部署时间-3秒，加速反复部署叠层。", core = true),
                StackOperator("焰尾", 4, "Ⅳ阶·持续叠加：〈休整期结束时〉整备区每有一名干员使【卡西米尔】【迅捷】+1。"),
                StackOperator("玛恩纳", 4, "Ⅳ阶·作战能力：战斗中【卡西米尔】每叠 5 层，部署后 100 秒内攻击+10、生命+50。吃层终端。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "砾、瑕光部署叠层，早成型、不吃经济。"),
                StackPhase("② 中期", "3 本找玛恩纳（叔叔）守线，4 本找薇薇安娜/临光。"),
                StackPhase("③ 后期", "玛恩纳吃层输出；可走迅捷锏爆发或突袭不屈持续输出。"),
            ),
            skip = listOf(
                "远牙、砾已经天生够叠，不用再专门堆叠层手。",
                "突袭容易内鬼（移动 Boss 会同时影响不屈/突袭），少用。",
            ),
            sources = listOf(
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
                "NGA《盟约玩法强度排行》" to "https://ngabbs.com/read.php?page=1&tid=46389769",
            ),
        ),
        CovenantStack(
            id = "victoria",
            name = "维多利亚",
            tag = "T1 · 局外挂机叠",
            mechanic = "层数在「休整期（局外）」结算，叠层手基本是挂机型。",
            summary = "本期强在局外叠层，让 Boss 回合仍有发育能力。维娜·维多利亚、涤火杰西卡等按场上有装备/不同阶干员数量叠层，叠层速度快，是抢播报的好手。多数层数也来自奥术/灵巧等其他线。",
            operators = listOf(
                StackOperator("慕斯", 1, "Ⅰ阶·持续叠加：〈休整期结束时〉使【维多利亚】+1。"),
                StackOperator("Miss.Christine", 2, "Ⅱ阶·持续叠加：〈休整期结束时〉使【维多利亚】【奥术】+3。", core = true),
                StackOperator("涤火杰西卡", 4, "Ⅳ阶·持续叠加：〈休整期结束时〉场上每有一名携带装备的干员使【维多利亚】【坚守】+2。", core = true),
                StackOperator("维娜·维多利亚", 5, "Ⅴ阶·持续叠加：〈休整期结束时〉场上每有一名不同阶的维多利亚干员使【维多利亚】【奇迹】+2。", core = true),
                StackOperator("烛煌", 6, "Ⅵ阶·持续叠加：战斗中敌人触发元素损伤爆发使【炎】【维多利亚】+1（每回合至多12层）。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "慕斯、小女妖等挂机叠层；顺手补装备喂涤火杰西卡。"),
                StackPhase("② 中期", "涤火杰西卡按装备数叠层，配塞雷娅可双倍；多带不同阶维多利亚干员。"),
                StackPhase("③ 后期", "维娜·维多利亚按不同阶干员数大量叠层，Boss 回合抢播报。"),
            ),
            skip = listOf(
                "本家专门的叠层手优先级不高，多数层数来自奥术/灵巧等其他线。",
                "主流是「大变形」——任何干员转维。",
            ),
            sources = listOf(
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
                "NGA《盟约玩法强度排行》" to "https://ngabbs.com/read.php?page=1&tid=46389769",
            ),
        ),
        CovenantStack(
            id = "abyssal",
            name = "阿戈尔",
            tag = "T2 · 兜底不吃叠",
            mechanic = "层数本质是「盟约本身（吞噬）」产出，不靠干员特质专门叠。",
            summary = "兜底分队，成型快、下限极高，不吃叠层正常打 Boss 也难死人，靠盟约出伤和生存慢慢磨。归溟幽灵鲨只是锦上添花；六阶阿戈尔（部署/击倒）才是层数放大器。",
            operators = listOf(
                StackOperator("幽灵鲨", 1, "Ⅰ阶·持续叠加：战斗中部署使【阿戈尔】+1（每回合至多1层）。"),
                StackOperator("安哲拉", 2, "Ⅱ阶·持续叠加：战斗中每击倒一名敌人或我方干员使【阿戈尔】【助力】+3（每回合至多9层）。", core = true),
                StackOperator("斯卡蒂", 3, "Ⅲ阶·持续叠加：战斗中部署使【阿戈尔】+4（每场至多8层）。", core = true),
                StackOperator("浊心斯卡蒂", 6, "Ⅵ阶·持续叠加：战斗中每有一名我方干员部署使【阿戈尔】+2（每场至多20层），层数放大器。", core = true),
                StackOperator("克莱门莎", 6, "Ⅵ阶·作战能力：〈战斗开始时〉【阿戈尔】每叠 20 层使全场敌人侵蚀损伤冷却恢复+1%，吃层终端。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "幽灵鲨、斯卡蒂部署叠层；阿戈尔约 60% 强度在克莱门莎这张卡。"),
                StackPhase("② 中期", "安哲拉击倒叠层；吃鱼流摆位，四本后速本找克莱门莎。"),
                StackPhase("③ 后期", "六阶浊心斯卡蒂按部署放大层数；推荐 8 叙或 7 叙+42 作为最终成型。"),
            ),
            skip = listOf(
                "阿戈尔是兜底队，下限极高、不吃叠层，专门叠收益一般。",
                "归溟幽灵鲨只是锦上添花，不是核心。",
                "四阶/五阶的「每20层→增益」是阈值类效果，不算叠层手。",
            ),
            sources = listOf(
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
                "NGA《盟约玩法强度排行》" to "https://ngabbs.com/read.php?page=1&tid=46389769",
            ),
        ),
        CovenantStack(
            id = "iberia",
            name = "伊比利亚",
            tag = "T1 · 售价叠层",
            mechanic = "层数靠「出售价格」与存活人数结算，比较容易被忽略。",
            summary = "强减速 + 弹射的功能队，蓝毒做主 C。真正叠伊比利亚层的是六阶引星棘刺（一次性 +12）和「售价体系」（旅骨、棘刺按售出价格叠）；一般不必专门配叠层手，主叠伊比利亚+精准即可。",
            operators = listOf(
                StackOperator("深靛", 1, "Ⅰ阶·持续叠加：〈休整期结束时〉使【伊比利亚】+2。"),
                StackOperator("旅骨", 3, "Ⅲ阶·持续叠加：〈休整期结束时〉使自身及身前一格干员叠加等同其售出价格的层数。", core = true),
                StackOperator("流明", 4, "Ⅳ阶·持续叠加：〈战斗结束时〉每有一名存活我方干员使【伊比利亚】【聚合】+1。"),
                StackOperator("棘刺", 5, "Ⅴ阶·持续叠加：〈休整期结束时〉叠加等同场上所有干员售出价格的层数（每回合至多12层）。", core = true),
                StackOperator("引星棘刺", 6, "Ⅵ阶·持续叠加：〈休整期结束时〉使【伊比利亚】【迅捷】+12，最暴力的一张。", core = true),
                StackOperator("海沫", 3, "Ⅲ阶·整备能力：售出价格随叠层上涨（至多4），配合旅骨/棘刺滚雪球。"),
            ),
            phases = listOf(
                StackPhase("① 前期", "深靛打底；蓝毒做主 C，靠减速+弹射稳道中。"),
                StackPhase("② 中期", "海沫抬售价，旅骨、棘刺把售价转成层数，滚雪球。"),
                StackPhase("③ 后期", "引星棘刺一次性 +12 层；主叠伊比利亚 + 精准。"),
            ),
            skip = listOf(
                "主叠伊比利亚和精准即可，迅捷/奥术难叠就直接放弃。",
                "星棘（引星棘刺）打不出输出，别当核心输出看。",
                "一般玩家不需要为它专门配叠层手。",
            ),
            sources = listOf(
                "VGTip《从夯到拉强度榜+运营技巧》" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-gong-lve-cong.html",
                "TapTap《以盟约为导向的基础叠层攻略》" to "https://m.taptap.cn/moment/790365001285108711",
            ),
        ),
    )
}
