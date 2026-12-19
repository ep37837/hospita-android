package com.rongchengyishu.his.data.demo

import com.rongchengyishu.his.data.model.Appointment
import com.rongchengyishu.his.data.model.CheckInRecord
import com.rongchengyishu.his.data.model.Department
import com.rongchengyishu.his.data.model.Doctor
import com.rongchengyishu.his.data.model.MedicationPlan
import com.rongchengyishu.his.data.model.QueueTicket
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 小蓉助手的应答逻辑（离线、只读本地数据）。
 *
 * 两类能力：
 * 1. 信息查找：直接从当前登录患者的数据里取预约、排队、用药、处方、费用、消息；
 * 2. 智能分诊：复用 [TriageRules]，按症状给出建议科室，并给出去挂号的入口。
 *
 * 本地规则命中时直接回答；未命中（[replyLocal] 返回 null）时由界面层调用后端 AI 接口，
 * 后端不可用时再用 [reply] 的兜底文案。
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

    /** 当前患者在本地的数据快照，用于回答“我的预约/排队/用药/费用”这类问题。 */
    data class Context(
        val patientName: String = "",
        val appointments: List<Appointment> = emptyList(),
        val queue: QueueTicket? = null,
        val plans: List<MedicationPlan> = emptyList(),
        val checkIns: List<CheckInRecord> = emptyList(),
        val prescriptions: List<RxRecord> = emptyList(),
        val departments: List<Department> = emptyList(),
        val doctors: List<Doctor> = emptyList(),
        val unreadNotifications: Int = 0,
    )

    private val defaultChips = listOf("我的预约", "排队进度", "我的用药", "智能分诊")

    private val triageKeywords = listOf(
        "发烧", "发热", "咳嗽", "感冒", "头痛", "腹痛", "腹泻", "恶心",
        "皮疹", "红疹", "瘙痒", "湿疹", "咽痛", "喉咙", "鼻塞", "耳鸣",
        "月经", "痛经", "关节", "腰痛", "腿痛", "扭伤", "焦虑", "失眠",
        "尿频", "尿急", "外伤", "伤口", "宝宝", "孩子", "儿童",
    )

    fun opening(ctx: Context, pageLabel: String): Reply {
        val who = if (ctx.patientName.isBlank()) "" else "，${ctx.patientName}"
        return Reply(
            text = "你好$who，我是小蓉。已经读到当前「$pageLabel」，可以帮你查预约、排队、用药、费用和消息，也可以直接描述症状做智能分诊。",
            chips = listOf("我的预约", "排队进度", "智能分诊", "发烧咳嗽三天"),
        )
    }

    /** 本地规则应答：命中返回 Reply；未命中返回 null，交给调用方去问后端 AI。 */
    fun replyLocal(input: String, ctx: Context): Reply? {
        val q = input.trim()
        if (q.isEmpty()) return Reply("你可以说“我的预约”“还要等多久”“下次吃药”，或者直接描述症状。", defaultChips)

        // 1. 急症优先
        if (q.containsAny("胸痛", "呼吸困难", "意识不清", "昏迷", "大出血", "抽搐")) {
            return Reply(
                "这些情况可能危及生命，请不要在 App 里排队等号。立即拨打 120，或直接到最近的急诊科；如果身边有人，请让对方陪同并带上身份证、医保卡。",
                chips = listOf("急诊怎么走", "挂号流程"),
            )
        }

        // 2. 消息
        if (q.containsAny("消息", "通知", "未读", "提醒")) {
            return if (ctx.unreadNotifications > 0) {
                Reply(
                    "你有 ${ctx.unreadNotifications} 条未读消息，通常是医生回复或药房配药提醒。点进消息中心可以逐条查看，点医生回复会直接打开对应会话。",
                    chips = listOf("查看消息", "我的预约"),
                    card = Card("当前页面入口", "消息中心", "医生回复与配药提醒", "notifications"),
                )
            } else {
                Reply(
                    "目前没有未读消息。医生回复咨询、药房配好药时，我都会在首页铃铛和消息中心提醒你。",
                    chips = listOf("我的预约", "用药提醒"),
                )
            }
        }

        // 3. 排队/候诊
        if (q.containsAny("排队", "候诊", "还要等", "等多久", "叫到几号", "前面还有")) {
            val queue = ctx.queue
            return if (queue != null) {
                Reply(
                    "你现在在「${queue.departmentName} · ${queue.doctorName}」候诊，排队号 ${queue.number}，前面还有 ${queue.ahead} 位，预计等待约 ${queue.estimateMinutes} 分钟。到号前保持在院，留意叫号屏。",
                    chips = listOf("查看候诊", "我的预约"),
                    card = Card("当前页面入口", "候诊查询", "排队号与预计等待时间", "queue"),
                )
            } else {
                Reply(
                    "你现在没有正在候诊的号。先挂号后，就诊当天签到才会进入候诊队列；已经挂号的话，可以在「我的预约」里查看状态。",
                    chips = listOf("挂号流程", "我的预约"),
                    card = Card("当前页面入口", "我的预约", "查看就诊状态与退号", "appointments"),
                )
            }
        }

        // 4. 用药
        if (q.containsAny("用药", "吃药", "服药", "打卡", "漏服", "下次吃")) {
            if (ctx.plans.isEmpty()) {
                return Reply(
                    "你目前还没有用药计划。药房配好药后，用药计划才会出现；如果医生已经开方但还没配药，可以先看消息中心的配药提醒。",
                    chips = listOf("查看消息", "我的预约"),
                    card = Card("当前页面入口", "消息中心", "查看配药进度", "notifications"),
                )
            }
            val names = ctx.plans.take(3).joinToString("、") { it.name }
            val total = ctx.plans.sumOf { it.timesPerDay }
            val done = ctx.checkIns.count { it.date == LocalDate.now().format(DateTimeFormatter.ofPattern("MM-dd")) }
            return Reply(
                "你有 ${ctx.plans.size} 个用药计划：$names。今天应服 $total 次，已打卡 $done 次。漏服一次不要自行加倍补服；出现皮疹、呼吸困难等不适请立即停药并联系医生。",
                chips = listOf("查看用药", "在线咨询"),
                card = Card("当前页面入口", "用药打卡", "按计划服药，记录每次打卡", "medication"),
            )
        }

        // 5. 处方/配药/取药
        if (q.containsAny("处方", "配药", "取药", "药好了", "药房")) {
            val rx = ctx.prescriptions.firstOrNull()
            return if (rx == null) {
                Reply(
                    "你还没有处方记录。医生接诊开方后，处方会送到药房；药房配好药会给你发通知，并在用药页生成计划。",
                    chips = listOf("我的预约", "查看消息"),
                )
            } else {
                val statusText = when (rx.status) {
                    "已配药" -> "已配药，可以在用药页查看计划；到院取药时带好就诊卡。"
                    "待配药" -> "药房正在配药，配好后消息中心会提醒你。"
                    else -> "已挂号，等待医生接诊开方。"
                }
                val drugs = if (rx.drugs.isEmpty()) "" else "，药品：${rx.drugs.joinToString("、")}"
                Reply(
                    "最近一条处方：${rx.doctorName}医生（${rx.createdAt}）$statusText$drugs",
                    chips = listOf("查看用药", "查看消息"),
                    card = Card("当前页面入口", "用药打卡", "已配药后可查看计划", "medication"),
                )
            }
        }

        // 6. 预约与费用
        if (q.containsAny("我的预约", "预约记录", "挂的号", "挂号记录", "查预约")) {
            val active = ctx.appointments.filter { it.status != "已取消" && it.status != "已退号" && it.status != "已过期" }
            return if (active.isEmpty()) {
                Reply(
                    "你目前没有预约记录。需要就诊的话，我可以帮你走挂号流程：选科室 → 选医生 → 选时段。",
                    chips = listOf("挂号流程", "智能分诊"),
                    card = Card("当前页面入口", "预约挂号", "选择科室、医生与就诊时间", "register"),
                )
            } else {
                val lines = active.take(3).joinToString("；") {
                    "${it.date} ${it.period} ${it.departmentName} ${it.doctorName}（${it.status}）"
                }
                Reply(
                    "你有 ${active.size} 个预约：$lines。需要改约或退号，可以在「我的预约」里操作。",
                    chips = listOf("查看我的预约", "退号规则"),
                    card = Card("当前页面入口", "我的预约", "查看状态、候诊进度与退号", "appointments"),
                )
            }
        }

        if (q.containsAny("费用", "多少钱", "花了", "缴费", "挂号费", "药费")) {
            val fees = ctx.appointments.filter { it.status != "已取消" }.sumOf { it.fee }
            return Reply(
                if (ctx.appointments.isEmpty()) {
                    "你还没有挂号记录，所以暂时没有费用。挂号费和药费会在结算页显示，医保报销范围按当地政策执行。"
                } else {
                    "你已挂号的费用合计约 $fees 元（不含药费，药费以药房结算为准）。需要明细可以在「我的预约」里查看对应就诊记录。"
                },
                chips = listOf("我的预约", "医保能报销吗"),
            )
        }

        // 7. 科室/医生查询
        if (q.containsAny("有哪些科室", "科室列表", "什么科室", "有哪些医生", "医生列表", "哪个医生")) {
            val deptText = if (ctx.departments.isEmpty()) "内科、外科、儿科、皮肤科、耳鼻喉科、妇科等"
            else ctx.departments.take(6).joinToString("、") { it.name }
            val doctorText = if (ctx.doctors.isEmpty()) "" else "，当前可约医生 ${ctx.doctors.size} 位"
            return Reply(
                "本院开设：$deptText$doctorText。挂号页可以按科室筛选医生和时段；不确定挂哪个科，可以直接描述症状让我分诊。",
                chips = listOf("智能分诊", "挂号流程"),
                card = Card("当前页面入口", "预约挂号", "按科室查看医生与号源", "register"),
            )
        }

        if (q.containsAny("智能分诊", "分诊", "挂哪个科") && !symptomLike(q)) {
            return Reply(
                "好，我来分诊。直接告诉我：哪里不舒服、持续多久，有没有发烧、咳嗽、皮疹、腹泻这些情况。例如「发烧咳嗽三天」。",
                chips = listOf("发烧咳嗽三天", "孩子起红疹很痒", "头痛伴恶心"),
            )
        }

        // 8. 智能分诊（放在普通关键词之前，症状描述优先走分诊）
        val symptomHit = triageKeywords.any { q.contains(it) } || q.containsAny("不舒服", "疼", "痛", "痒")
        if (symptomHit) {
            val (code, reason) = TriageRules.classify(30, q)
            val deptName = ctx.departments.firstOrNull { it.code == code }?.name
                ?: departmentName(code)
            val urgent = q.containsAny("剧烈", "高烧", "39", "40", "喘不上", "一直吐", "反复")
            val advice = if (urgent) {
                "症状描述里有需要尽快处理的信息：建议今天尽快到院，必要时直接走急诊；如果出现呼吸困难、意识不清，请立即拨打 120。"
            } else {
                "建议先挂「$deptName」。如果症状持续加重或出现新的不适，及时复诊或到急诊。"
            }
            return Reply(
                "按你描述的情况，推荐科室：$deptName（依据：$reason）。$advice",
                chips = listOf("去挂号", "我的预约"),
                card = Card("分诊结果", "预约挂号", "选择 $deptName 的医生与时段", "register"),
            )
        }

        // 9. 通用流程
        if (q.containsAny("挂号", "预约", "怎么挂", "挂什么")) {
            return Reply(
                "挂号流程：首页「挂号预约」→ 选科室 → 选医生 → 选日期与时段 → 确认预约。就诊当天提前 15 分钟到院，在自助机或分诊台签到取号。",
                chips = listOf("退号规则", "科室怎么选"),
                card = Card("当前页面入口", "预约挂号", "选择科室、医生与就诊时间", "register"),
            )
        }

        if (q.containsAny("退号", "取消", "退费", "改约")) {
            return Reply(
                "已预约的号可以在「我的预约」里取消：就诊日前一天 20:00 前可自助退号，之后需要到院处理。退号后号源会释放，费用按原渠道退回。",
                chips = listOf("查看我的预约", "挂号流程"),
                card = Card("当前页面入口", "我的预约", "查看状态、候诊进度与退号", "appointments"),
            )
        }

        if (q.containsAny("报告", "结果", "化验", "检查单", "取报告")) {
            return Reply(
                "报告出结果后，可以在「我的预约」里查看对应就诊记录；需要打印纸质报告时，到门诊大厅自助机刷就诊卡打印。",
                chips = listOf("我的预约"),
                card = Card("当前页面入口", "我的预约", "就诊记录与报告入口", "appointments"),
            )
        }

        if (q.containsAny("咨询", "问医生", "联系医生", "在线问")) {
            return Reply(
                "在「在线咨询」里选择科室和医生后就可以提问，医生回复后消息中心会提醒你；紧急情况不要依赖在线咨询。",
                chips = listOf("在线咨询"),
                card = Card("当前页面入口", "在线咨询", "选科室、选医生，图文提问", "consult"),
            )
        }

        if (q.containsAny("带什么", "准备", "空腹", "身份证", "医保卡", "就诊卡")) {
            return Reply(
                "就诊当天带好身份证或医保卡、就诊卡；需要抽血、腹部超声等检查时按医嘱空腹（一般禁食 8 小时，可少量饮水）。提前 15 分钟到院签到。",
                chips = listOf("挂号流程", "报告什么时候出"),
            )
        }

        if (q.containsAny("医保", "报销")) {
            return Reply(
                "医保报销范围按当地政策执行，挂号费和药费会在结算页显示；自费部分可以在 App 内查看费用明细，发票到院自助机打印。",
                chips = listOf("我的预约", "费用明细"),
            )
        }

        if (q.containsAny("时间", "几点", "上班", "门诊时间", "营业")) {
            return Reply(
                "门诊时间一般为 8:00–12:00、13:30–17:30，节假日以医院公告为准。具体医生的出诊时间在挂号页选择医生后可以看到。",
                chips = listOf("挂号流程"),
            )
        }

        if (q.containsAny("你好", "在吗", "谢谢", "你是谁")) {
            return Reply("我在的。我是小蓉，可以帮你查预约、排队、用药、费用和消息，也可以描述症状让我做智能分诊。", defaultChips)
        }

        return null
    }

    /** 兜底应答：本地规则未命中且后端 AI 不可用（离线 / 失败）时使用。 */
    fun reply(input: String, ctx: Context): Reply = replyLocal(input, ctx) ?: Reply(
        "这个问题我还没有把握。你可以问我“我的预约”“还要等多久”“下次吃药”“有哪些科室”，或者直接说哪里不舒服，我来分诊。",
        chips = defaultChips,
    )

    private fun String.containsAny(vararg keys: String): Boolean = keys.any { contains(it) }

    private fun symptomLike(text: String): Boolean =
        triageKeywords.any { text.contains(it) } || text.containsAny("不舒服", "疼", "痛", "痒")

    private fun departmentName(code: String): String = when (code) {
        "internal_medicine" -> "内科"
        "surgery" -> "外科"
        "pediatrics" -> "儿科"
        "dermatology" -> "皮肤科"
        "ent" -> "耳鼻喉科"
        "gynecology" -> "妇科"
        "orthopedics" -> "骨科"
        "psychology" -> "心理科"
        "andrology" -> "男科"
        else -> "全科门诊"
    }
}