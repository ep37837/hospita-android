package com.rongchengyishu.his.data.demo

/**
 * 离线分诊规则（纯 Kotlin，可被单元测试直接覆盖）：
 * 与后端 `AiService` 的 rule 降级保持同一套关键词思路，儿童强制走儿科。
 */
object TriageRules {

    private val rules: List<Pair<String, List<String>>> = listOf(
        "pediatrics" to listOf("宝宝", "孩子", "儿童", "小儿", "婴儿", "幼儿"),
        "dermatology" to listOf("皮疹", "红疹", "瘙痒", "湿疹", "痘", "荨麻疹", "皮肤"),
        "ent" to listOf("咽痛", "喉咙", "鼻塞", "耳鸣", "耳痛", "扁桃体"),
        "gynecology" to listOf("月经", "白带", "孕期", "痛经"),
        "orthopedics" to listOf("关节", "腰", "腿痛", "骨折", "扭伤", "颈椎"),
        "psychology" to listOf("焦虑", "失眠", "情绪", "抑郁", "睡不着"),
        "andrology" to listOf("前列腺", "男科", "尿频", "尿急"),
        "surgery" to listOf("外伤", "伤口", "术后", "肿块", "阑尾"),
        "internal_medicine" to listOf("发热", "发烧", "咳嗽", "感冒", "头痛", "腹痛", "腹泻", "恶心"),
    )

    const val CHILD_AGE_LIMIT = 14

    /** 返回科室 code；年龄 < 14 岁优先儿科，其余按关键词首次命中，未命中走全科。 */
    fun classify(age: Int, symptom: String): Pair<String, String> {
        if (age in 0 until CHILD_AGE_LIMIT) return "pediatrics" to "儿童年龄段优先儿科"
        val hit = rules.firstOrNull { (_, keys) -> keys.any { symptom.contains(it) } }
        return if (hit != null) hit.first to "命中关键词「${hit.second.first { symptom.contains(it) }}」"
        else "general" to "症状未匹配到明确科室，建议全科首诊"
    }
}