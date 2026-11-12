package com.qyan.aznews.poster

enum class PosterDisclaimerVariant(val label: String, val text: String) {
    A(
        "A",
        "本图资讯、行情、天气等数据均来自互联网公开免费接口，仅供参考，不构成任何建议。" +
            "若内容有误或不当，请勿传播，并请联系作者或原数据提供方核实。\n" +
            "为人民服务 · 共同富裕 · 为共产主义理想而奋斗。严禁任何损害国家利益与形象的内容。",
    ),
    B(
        "B",
        "数据来源于网络公开接口，仅供参考；有误请勿转载，请联系作者或数据方。" +
            "为人民服务，共同富裕，严禁损害国家利益的内容。",
    ),
    ;

    companion object {
        fun fromOrdinal(ordinal: Int): PosterDisclaimerVariant =
            entries.getOrElse(ordinal) { B }
    }
}
