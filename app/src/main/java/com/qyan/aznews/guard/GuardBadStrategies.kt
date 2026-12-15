package com.qyan.aznews.guard

/**
 * 避坑指南：社区评价较差、或容易被误用的策略。
 *
 * 这是独立数据，不混入 [GuardGuides] 攻略与 [GuardGuideIndex] 速查索引。
 * 口径：2026-11 ~ 2026-12 的 NGA / VGTip / TapTap 等公开讨论，主观且版本敏感。
 * 特别注意：12-02 平衡补丁大幅加强了叙拉古与谢拉格，很多早期差评已过时，
 * 因此分为「补丁后仍成立」「补丁后已改善」「常见误区」三组，避免误导。
 */

/** verdict: 不推荐 / 慎玩 / 误区 */
data class BadStrategy(
    val id: String,
    val name: String,
    val verdict: String,
    val summary: String,
    val problems: List<String>,
    val alternative: String,
    /** 12-02 补丁后的变化说明，没有则为 null */
    val patchNote: String? = null,
    val sources: List<Pair<String, String>>,
)

object GuardBadStrategies {
    /** 不针对某套策略的通用劝退点。 */
    val generalNotes: List<String> = listOf(
        "本期策略之间差距很大：社区共识是「特定强势策略 + 3 大盟 + 3 大盟」才舒服，弱势策略、闷头凑单一大盟约都会被惩罚。",
        "发牌和 ban 位的影响被普遍吐槽远高于操作，开局缺关键户口时基本没有补救手段；别把「胡牌打赢了」当成套路稳定。",
        "能胡牌打赢不等于套路好。以下评价主要是功利强度视角，用厨力或极端胡牌打赢完全没问题。",
    )

    /** 12-02 补丁后仍然成立的差评。 */
    val stillBad: List<BadStrategy> = listOf(
        BadStrategy(
            id = "pure-sargosas",
            name = "硬凑纯六萨尔贡 / 围绕流沙做主输出",
            verdict = "不推荐",
            summary = "六萨整体被吐槽「像添头」：纯萨缺伤害、缺控制、不对空，补丁提高流沙数值也没解决机制问题。",
            problems = listOf(
                "流沙被吐槽「意义不明」，伤害低、控制差、还不对空；补丁只是提高了法伤数值。",
                "纯萨自身缺伤害，雅雅几乎必抓，还得再补精准，最后上场的往往都不是萨干员。",
                "自家小盟约各自为战，和老盟约的联动感弱；开局发到萨叠层却拿不到转职时特别容易卡死。",
            ),
            alternative = "把佩佩、鸿雪、卡涅利安当优质外援用，走精灵迅 + 转职补精准；别为了六羁绊硬凑，更别把流沙当主要输出计划。",
            patchNote = "12-02 提高了六萨流沙法伤与几名本家干员的叠层效率，但社区评价仍是「像添头」，机制短板未变。",
            sources = listOf(
                "NGA《大家觉得这次卫戍难度做烂了吗》（2026-11-15）" to "https://bbs.nga.cn/read.php?tid=47925357",
                "VGTip《12 月 2 日平衡补丁预览和吐槽》" to "https://vgtip.3loumao.org/article/12-yue-2-ri-wei-shu-xie.html",
                "VGTip《第一期补丁后各盟约和环境变化》" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-san-qi-de.html",
            ),
        ),
        BadStrategy(
            id = "pure-single-covenant",
            name = "闷头玩单一大盟约、拒绝转职和外援",
            verdict = "不推荐",
            summary = "本期最容易被惩罚的打法：只守本家往往既没经济又没战力，社区形容为「纯等队友发挥」。",
            problems = listOf(
                "精奥灵（精准/奥术/灵巧）几乎成了通用骨架，坚守、聚合也是常用外援；只守本家等于自废一半卡池。",
                "社区原话概括：「你敢玩弱策略，惩罚；你敢玩 6 大盟，惩罚；发给你大盟叠层你不转，惩罚。」",
                "大盟约效果需要小盟约外援支撑，但 ban 位常常把能联动的小盟约一起 ban 掉，导致开局就是等死局。",
                "绝境 / 终极高难里经常一整局纯等队友兜底，自己没有战斗力。",
            ),
            alternative = "本家 3 羁绊 + 外援小盟约（精奥灵/坚守/聚合）更实用；看发牌和 ban 位灵活转职，别开局就锁定六本家。",
            sources = listOf(
                "NGA《玩了 700 杯的体感》（2026-11-27）" to "https://bbs.nga.cn/read.php?tid=47992373",
                "NGA《B 站借鉴理解后的思路分享》（2026-11-24）" to "https://bbs.nga.cn/read.php?tid=47972744",
                "NGA《玩卫到现在，说说个人的意见吧》" to "https://ngabbs.com/read.php?tid=47928950",
            ),
        ),
        BadStrategy(
            id = "huge-stack-only",
            name = "强追传统暴力叠层 / 把叠层当唯一胜利路线",
            verdict = "慎玩",
            summary = "叠层上限、卡池深度和飞机波次都在惩罚慢启动，硬追上百层容易既没前期战力、又来不及叠起来。",
            problems = listOf(
                "本期删掉了暴力叠层最爽的点：卡池加深导致叠层卡更难找，叠层卡集中在高本且上限被压低。",
                "低本的叠层效果收益太低，不如直接给战力保前期；层数叠不高又打不出输出。",
                "地图路线不固定、飞机波次多，进一步压缩了能安心叠层的环境。",
            ),
            alternative = "低本优先保战力与血线，叠层顺手叠；走地 + 转职的收益通常高于硬堆层数，等核心叠层手到手再开叠。",
            sources = listOf(
                "NGA《这版卫戍协议真的一言难尽》（2026-11-09）" to "https://ngabbs.com/read.php?tid=47880407",
                "NGA《大家觉得这次卫戍难度做烂了吗》（2026-11-15）" to "https://bbs.nga.cn/read.php?tid=47925357",
            ),
        ),
        BadStrategy(
            id = "blind-100-investor",
            name = "无条件硬追 100 层投资人",
            verdict = "慎玩",
            summary = "100 投资人确实强，但门槛高、依赖发牌；把它当固定流程会把前期经济拖垮。",
            problems = listOf(
                "需要三投资人组件在手 + 可露希尔，且要到 100 层才有三倍收益；非天胡局到 Boss 战都叠不满。",
                "铃兰叙玩家实测共识：「投资人亮一下就够，不用叠」；多数时候点奥斯塔赚假钱或点忍冬叠层更实用。",
                "远见被 ban 的局钱非常紧，买卖人口叠投资人的成本很高，硬追会拖慢关键本。",
                "注意这只是主流打法的取舍：有炎提供经济、投资人又来得早时追百投上限极高，别理解成「百投没用」。",
            ),
            alternative = "先凑齐 3 投资人激活盟约即可，铃兰优先点忍冬/奥斯塔；确认有经济支撑再决定要不要冲 100。",
            sources = listOf(
                "NGA《铃兰叙到底咋玩》（2026-12-08，100 投是史 / 亮一下就够）" to "https://bbs.nga.cn/read.php?tid=48064617",
                "TapTap 官方论坛（2026-11-09，投资人非天胡叠不到 100）" to "https://www.taptap.cn/app/70253/topic?group_label_id=194874&page=139&sort=commented",
            ),
        ),
    )

    /** 12-02 补丁后明显改善：别再拿旧印象劝退或硬避坑。 */
    val improved: List<BadStrategy> = listOf(
        BadStrategy(
            id = "old-syracuse-hate",
            name = "「纯六叙拉古烂完了」（旧评价）",
            verdict = "已改善",
            summary = "开服期差评最集中的盟约，但 12-02 是最大受益者；旧版「无奶、高台暴毙」的结论已过时。",
            problems = listOf(
                "旧评价：无奶、缺正常低本叠层手、控制与不屈被削，输出终端高度依赖高费卡和外援，隐藏关尤其难受。",
                "补丁后仍有坑：六叙靠隐匿撑生存，但茧隐秘版本的毒是无视隐匿的地板伤害，没续航照样会死。",
                "约 400 层叙才能让隐匿覆盖开战到结束；没到层数或用裸装终端时依然会坐牢。",
            ),
            alternative = "别只看旧差评：现在贾维 2 本流已可行（奥斯塔与臭中杯特质互换），靠普拉独行打前期，靠小初雪/安姐开迅捷精准。玩时盯层数门槛和地板毒 Boss。",
            patchNote = "12-02：六叙改为隐匿 + 真伤 + 恐惧；普拉独行给初动和身材；奥斯塔与臭中杯互换特质让贾维二本流成立；安姐、蕾缪安开迅捷/精准户口。",
            sources = listOf(
                "VGTip《12-02 补丁后各盟约和环境变化》（叙拉古为最大受益者）" to "https://vgtip.3loumao.org/article/wei-shu-xie-yi-san-qi-de.html",
                "NGA《叙拉古真是设计师的癫疯之作》（2026-11-16，旧评价）" to "https://ngabbs.com/read.php?tid=47930532",
                "NGA《叙拉古与时间赛跑》（2026-12-02，旧版复盘）" to "https://bbs.nga.cn/read.php?tid=48019562",
            ),
        ),
        BadStrategy(
            id = "old-saria-hate",
            name = "「谢拉格是萨尔贡下位」（旧评价）",
            verdict = "已改善",
            summary = "开服期被骂「毫无生存、刚需转职球」，12-02 后实测是大加强，已经能独立成型。",
            problems = listOf(
                "旧评价：人类单位少、道中过渡极差、拿远见没战力拿精准没生存，叠冻结高度依赖大小雪。",
                "补丁后仍有问题：缺一击线和奶，考验生存的 Boss 还是容易被踢死；小初雪除叠层外依旧偏混子。",
            ),
            alternative = "可以走精灵迅谢拉格：小雪开迅捷提前起层，陨星新增灵巧户口白送灵巧，镜匠协防解决飞机/隐身/挡 3 红刀过渡。别再照旧印象直接跳过这个盟约。",
            patchNote = "12-02：凛冽寒风回归、六谢效果与耶拉策略互换，失去稳定的不融冰但开六谢前期兜底更强；迅捷开源，陨星加灵巧户口。",
            sources = listOf(
                "NGA《补丁前都在骂的谢拉格体验下来其实是大加强》（2026-12-06）" to "https://bbs.nga.cn/read.php?tid=48053262",
                "NGA《玩了 700 杯的体感》（2026-11-27，旧评价）" to "https://bbs.nga.cn/read.php?tid=47992373",
                "VGTip《12 月 2 日平衡补丁预览和吐槽》" to "https://vgtip.3loumao.org/article/12-yue-2-ri-wei-shu-xie.html",
            ),
        ),
    )

    /** 策略本身不差，但常见用法有误。 */
    val misuses: List<BadStrategy> = listOf(
        BadStrategy(
            id = "fuzou-cure-all",
            name = "把复奏当万能救场、照抄流程",
            verdict = "误区",
            summary = "复奏本身仍是强策略，但 12-02 被削；它强在双倍找 key 牌，不代表任何白板阵容套上都变强。",
            problems = listOf(
                "强势来自双倍找牌、后期找缪和转职成本低；没有合适大盟约、经济支撑或发牌配合，照抄流程照样暴毙。",
                "社区反感的是「低等白板策略套个复奏就宣称很强」的说法，而不是复奏本身。",
                "12-02 补丁中复奏被削弱，旧帖里「无脑复奏」的结论需要打个折扣。",
            ),
            alternative = "先看 ban 位和发牌，再定大盟约骨架；把复奏用来加速找 key 牌，而不是拿来救完全没成型的白板阵容。",
            patchNote = "12-02：复奏策略削弱；同期多数大盟约获得加强，开局选择比旧版更多。",
            sources = listOf(
                "NGA《B 站借鉴理解后的思路分享》（2026-11-24）" to "https://bbs.nga.cn/read.php?tid=47972744",
                "VGTip《12 月 2 日平衡补丁预览和吐槽》（复奏削弱）" to "https://vgtip.3loumao.org/article/12-yue-2-ri-wei-shu-xie.html",
                "NGA《大家觉得这次卫戍难度做烂了吗》（复奏对比）" to "https://bbs.nga.cn/read.php?tid=47925357",
            ),
        ),
        BadStrategy(
            id = "lily-syracuse-precision",
            name = "铃兰叙硬叠精准",
            verdict = "误区",
            summary = "铃兰叙玩家的主流结论：精准收益低、是陷阱；优先叙拉古层数 + 迅捷，投资人亮一下即可。",
            problems = listOf(
                "铃兰叙终端是斥罪和贝洛内，基本用不到精准；叠精准只在发牌烂时保一下道中。",
                "只靠叙拉古层数和迅捷层数，隐藏关也足够打播报；把资源投到精准上收益很低。",
                "铃兰只有 20 血，生死自负；该开六叙锁血时别为了叠小盟约拖着不开。",
            ),
            alternative = "铃兰优先点忍冬/奥斯塔，迅捷靠小初雪/小 W 叠；伺夜、雅雅顺手带出的精准够用，有远见时空弦可以边打钱边叠。",
            sources = listOf(
                "NGA《铃兰叙到底咋玩》（2026-12-08，叠精准陷阱 / 投资人亮一下）" to "https://bbs.nga.cn/read.php?tid=48064617",
            ),
        ),
    )

    val all: List<BadStrategy>
        get() = stillBad + improved + misuses
}
