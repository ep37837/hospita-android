package com.rongchengyishu.his.data.demo

/**
 * 小蓉助手的离线应答逻辑。
 *
 * 不依赖网络：按关键词给出就医指引，并尽量给出一张「当前页面入口」卡片，
 * 让对话可以直接落到 App 的具体页面。正式环境可替换为后端 AI 接口。
 */
object XiaorongBrain {

    data class Card(
        val label: String,
        val title: String,
        val subtitle: String,
        val route: String,
    )

    data class Reply(
        val text: String,
        val chips: List<String> = emptyList(),
        val card: Card? = null,
    )

    private val defaultChips = listOf("挂号流程", "科室怎么选", "退号规则", "就诊要带什么")

    fun opening(pageLabel: String): Reply = Reply(
        text = "你好，我是小蓉。已经读到当前「$pageLabel」，挂号、选科室、就诊准备都可以问我。",
        chips = listOf("挂号流程", "科室怎么选", "就诊要带什么"),
        card = null,
    )

    fun reply(input: String): Reply {
        val q = input.trim()
        return when {
            q.isEmpty() -> Reply("你可以直接说哪里不舒服，或者问我挂号、选科室、就诊流程。", defaultChips)

            listOf("胸痛", "呼吸困难", "意识不清", "昏迷", "大出血", "抽搐").any { q.contains(it) } ->
                Reply(
                    "这些情况可能危及生命，请不要在 App 里排队等号。立即拨打 120，或直接到最近的急诊科；如果身边有人，请让对方陪同并带上身份证、医保卡。",
                    chips = listOf("急诊怎么走", "挂号流程"),
                )

            listOf("挂号", "预约", "怎么挂", "挂什么").any { q.contains(it) } ->
                Reply(
                    "挂号流程：首页「挂号预约」→ 选科室 → 选医生 → 选日期与时段 → 确认预约。就诊当天提前 15 分钟到院，在自助机或分诊台签到取号。",
                    chips = listOf("退号规则", "科室怎么选"),
                    card = Card("当前页面入口", "预约挂号", "选择科室、医生与就诊时间", "register"),
                )

            listOf("退号", "取消", "退费", "改约").any { q.contains(it) } ->
                Reply(
                    "已预约的号可以在「我的预约」里取消：就诊日前一天 20:00 前可自助退号，之后需要到院处理。退号后号源会释放，费用按原渠道退回。",
                    chips = listOf("查看我的预约", "挂号流程"),
                    card = Card("当前页面入口", "我的预约", "查看状态、候诊进度与退号", "appointments"),
                )

            listOf("报告", "结果", "化验", "检查单", "取报告").any { q.contains(it) } ->
                Reply(
                    "报告出结果后，可以在「我的预约」里查看对应就诊记录；需要打印纸质报告时，到门诊大厅自助机刷就诊卡打印。",
                    chips = listOf("查看我的预约"),
                    card = Card("当前页面入口", "我的预约", "就诊记录与报告入口", "appointments"),
                )

            listOf("用药", "吃药", "漏服", "副作用", "药怎么吃").any { q.contains(it) } ->
                Reply(
                    "在「用药」页可以看到医生开的用药计划，按时间打卡即可。漏服一次不要自行加倍补服；出现皮疹、呼吸困难等不适，请立即停药并联系医生或到院就诊。",
                    chips = listOf("查看用药计划", "在线咨询"),
                    card = Card("当前页面入口", "用药打卡", "按计划服药，记录每次打卡", "medication"),
                )

            listOf("科室", "挂哪科", "什么科", "分诊", "看什么科").any { q.contains(it) } ->
                Reply(
                    "不确定挂哪个科时，用「智能分诊」描述症状，会按部位和持续时间推荐科室；拿不准也可以先挂全科门诊，由医生分诊转诊。",
                    chips = listOf("智能分诊", "挂号流程"),
                    card = Card("当前页面入口", "智能分诊", "描述症状，推荐科室与医生", "triage"),
                )

            listOf("咨询", "问医生", "联系医生", "在线问").any { q.contains(it) } ->
                Reply(
                    "在「在线咨询」里选择科室和医生后就可以提问，医生回复后消息中心会提醒你；紧急情况不要依赖在线咨询。",
                    chips = listOf("在线咨询"),
                    card = Card("当前页面入口", "在线咨询", "选科室、选医生，图文提问", "consult"),
                )

            listOf("带什么", "准备", "空腹", "身份证", "医保卡", "就诊卡").any { q.contains(it) } ->
                Reply(
                    "就诊当天带好身份证或医保卡、就诊卡；需要抽血、腹部超声等检查时按医嘱空腹（一般禁食 8 小时，可少量饮水）。提前 15 分钟到院签到。",
                    chips = listOf("挂号流程", "报告什么时候出"),
                )

            listOf("医保", "报销", "费用", "多少钱", "缴费").any { q.contains(it) } ->
                Reply(
                    "挂号费与药费以结算页为准，医保报销范围按当地政策执行。自费部分可以在 App 内查看费用明细，发票到院自助机打印。",
                    chips = listOf("查看我的预约"),
                )

            listOf("时间", "几点", "上班", "门诊时间", "营业").any { q.contains(it) } ->
                Reply(
                    "门诊时间一般为 8:00–12:00、13:30–17:30，节假日以医院公告为准。具体医生的出诊时间在挂号页选择医生后可以看到。",
                    chips = listOf("挂号流程"),
                )

            listOf("你好", "在吗", "谢谢", "你是谁").any { q.contains(it) } ->
                Reply("我在的。我是小蓉，可以帮你挂号、选科室、看就诊流程，也可以陪你理清就诊前要准备什么。", defaultChips)

            else -> Reply(
                "这个问题我还没有把握。你可以换个说法，或者从下面选一个常见问题；需要专业判断时，建议直接挂号或在线咨询医生。",
                chips = defaultChips,
            )
        }
    }
}