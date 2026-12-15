# 蓉城医枢 · 智慧医院 Android 客户端

`hospita-android` 是把 Web 版「蓉城医枢」医院信息系统（React + Spring Boot + 医疗分诊模型）用 **Kotlin + Jetpack Compose** 重构整合后的 Android 客户端。

一套 App 覆盖 **患者 / 医生 / 药房 / 管理员** 四种角色：患者挂号、分诊、候诊、咨询、看用药计划；医生接诊开方；药房核对配药；管理员维护用户与角色、查看运营数据。登录、注册、找回密码、发号走真实 Spring Boot 后端 + MySQL，与后端共用邮箱验证码通道；业务演示数据（预约、处方流转、咨询、消息）持久化在本地 DataStore，后端不可用时仍可通过「演示模式」完整演示，但**不会静默降级**。

![界面总览](docs/screens-overview.png)

---

## 1. 功能概览

| 角色 | 能做什么 |
| --- | --- |
| 患者 | 邮箱验证码注册、手机号/邮箱登录、忘记密码、AI 智能分诊、三步挂号、预约管理/退号、候诊叫号、在线咨询（先选科室再选医生，WebSocket 实时对话）、消息中心（后端真实咨询消息 + 未读角标，点条目直达会话）、用药打卡（到点通知栏提醒 + 前台弹框）、修改密码 |
| 医生 | 接诊候诊队列、开方（可增删药品、写诊断医嘱）、今日已完成、实时接收并回复患者咨询（WebSocket） |
| 药房 | 待配药 / 已配药列表，医生开方后核对配药，配药后患者才生成用药计划 |
| 管理员 | 用户与角色（开通医生/药房账号，邮箱登录）、运营统计，不参与看病流程 |

**实时通信**：在线咨询走后端 WebSocket（`/ws/consult`，一次性 ticket 鉴权），登录后连接常驻，患者与医生的消息双向秒级到达；会话与消息持久化在 MySQL。

**咨询提醒**：对方发来消息时，若你不在该会话页，走通知栏提醒（`consult_message` 渠道，标题带对方姓名），点通知直达对应会话；停留在会话页时不打扰、直接显示在聊天流里，离开后恢复提醒。消息中心与未读角标都读后端数据。

**就医闭环**：患者挂号 → 医生候诊队列出现该患者 → 医生开方 → 药房「待配药」→ 药房配药 → 患者收到「药品已配好」通知并生成用药计划。

## 2. 技术栈

| 领域 | 选型 |
| --- | --- |
| UI | Jetpack Compose（BOM 1.8.2）、Material 3、Material Icons |
| 架构 | 单 Activity + Navigation Compose、`ViewModel` + `StateFlow` 单向数据流 |
| 持久化 | DataStore Preferences（Gson 序列化 JSON） |
| 后台任务 | WorkManager（用药提醒，6 小时检查一次，8:00–21:00 通知） |
| 网络 | Retrofit 2.11 + Gson + OkHttp 4.12（2s 连接 / 8s 读取） |
| 并发 | Kotlin Coroutines |
| 构建 | AGP 8.9.2、Kotlin 2.1.21、Gradle 8.11.1、JDK 17、compileSdk 36 / minSdk 26 |

## 3. 快速开始

### Android Studio

1. `File → Open` 选择本目录 `hospita-android`（不是外层目录）。
2. 等待 Gradle Sync（首次下载 Gradle 8.11.1 与依赖；工程已把分发包指向华为云镜像，并带 SHA-256 校验）。
3. 选择 API 35+ 模拟器或真机，点 Run。

### 命令行

```powershell
cd "D:\android qimo homework\hospita-android"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\gradlew.bat :app:assembleDebug        # 输出 app\build\outputs\apk\debug\app-debug.apk
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## 4. 账号与登录

登录页用「患者登录 / 员工登录」页签显式决定入口（`portal=patient|staff`），切换页签会清空账号密码，避免工号拼到手机号后面。

| 账号 | 角色 | 登录后进入 |
| --- | --- | --- |
| `13800000012` / `123456` | 患者（刘小明） | 首页、预约、用药、我的 |
| `K001` / `123456` | 医生（张三） | 接诊台、咨询、我的 |
| `Y001` / `123456` | 药房（周建华） | 药房配药、我的 |
| `A001` / `123456` | 管理员 | 管理工作台、我的 |
| `H001` / `123456` | 患者（仅演示模式） | 离线演示数据 |

- **注册**：登录页「还没有账号？注册患者账号」→ 姓名、邮箱、性别、出生日期、年龄、地址、密码 + **邮箱验证码**（后端下发，5 分钟有效）。注册成功自动登录，并获得就诊卡号（RC+年份+序号）；之后可用「邮箱或手机号 + 密码」登录。
- **游客浏览**：登录页右上角「游客浏览」无需登录即可进入首页浏览；点「预约 / 用药 / 咨询 / 我的」等具体功能会先跳回登录页（截图 `97-guest-home.png`、`98-guest-login-guard.png`）。
- **找回密码**：登录页「忘记密码？」→ 输入绑定邮箱 → 获取验证码 → 设置新密码（8~64 位、含字母与数字）。重置成功后该账号所有旧会话立即失效。
- **修改密码**：我的 → 修改密码（需原密码，改密后撤销其它设备会话）。
- **图形验证码**：连续输错密码达到阈值后，服务端要求图形验证码，App 会自动显示 PNG 验证码输入框，可「换一张」。

## 5. 后端对接

- 默认后端 `http://10.0.2.2:8080`（模拟器访问宿主机）；真机需在 `HisRepository` 默认地址处改为局域网 IP，并保证该地址在明文白名单内。
- 明文 HTTP 仅允许 `10.0.2.2 / 127.0.0.1 / localhost`，其它地址必须 HTTPS。
- `GET /api/health` 仅用于首页显示在线状态，不决定登录走真实接口还是演示。
- 统一响应信封 `{code,message,data,timestamp}`，成功码 `0000`。
- 认证相关接口：`/api/v1/auth/login|refresh|config|captcha|email-code`、`/api/v1/patients/register`、`/api/v1/auth/reset-password`、`/api/v1/users`（管理员发号）、`/api/v1/users/me/password`。
- 邮箱验证码：后端 `EMAIL_MOCK=true` 时，本机回环请求会在响应里回显 `devCode` 供演示自动填入；真实发信配置 `SPRING_MAIL_*` 与 `EMAIL_MOCK=false` 后不再回显。短信通道仍保留兼容（`SMS_MOCK`）。
- 完整后端端点见 `docs/BACKEND_API.md`。

## 6. 架构

```
Compose UI (Screens)
   │  读取 StateFlow<AppUiState>，调用 ViewModel
AppViewModel ── 唯一状态持有者
   │
HisRepository ── 唯一数据入口
   ├── HisApi (Retrofit) ──► Spring Boot（登录/注册/找回密码/发号/分诊）
   ├── AppStore (DataStore) ── 会话、预约、处方流转、咨询、通知
   └── DemoData / TriageRules / DemoRxStore / ConsultStore / NotificationStore
```

- 登录成功写 DataStore，冷启动恢复，进程被杀不掉登录。
- 分诊在线调用 `POST /api/ai/patient-advice`，离线用 `TriageRules` 关键词规则兜底。
- 在线咨询（会话、消息、未读）已走后端接口与 WebSocket，登录后常驻连接；处方流转、配药提醒其余部分仍是本地演示态，按患者隔离并持久化；`DoctorScreen` 只显示「本医生」的记录。

## 7. 安全

- 删除「远程登录失败自动降级演示」逻辑；演示登录必须显式打开开关 + 口令 `123456` + 白名单。
- `network_security_config.xml` 默认禁止明文，仅本地回环白名单放行。
- `allowBackup=false`，退出登录/切换账号清空业务缓存；401 自动清会话。
- 图形验证码为 PNG（服务端不再输出可被正则解析的 SVG 明文）。

## 8. 测试

- 单元测试：分诊规则（儿童优先、关键词命中、全科兜底、排班稳定等）。
- 模拟器逐屏走查：登录、注册（邮箱验证码）、忘记密码、首页、分诊、挂号、预约、候诊、咨询、消息中心、用药、医生接诊、药房配药、管理台，截图见 `screenshots/`。

## 9. 已知限制

- 在线咨询已是后端真实数据；预约、处方流转、配药提醒仍是本地演示数据，未接后端写接口；登录/注册/找回密码/发号已走真实接口。
- 后端图形验证码下发的是 SVG（`image/svg+xml`），Android 侧由 `ui/components/SvgCaptcha.kt` 用极简 SVG 渲染器（rect / line / circle / text）画成位图展示，未引入第三方 SVG 库；验证码只在同账号连续输错 3 次后出现。
- 后端会话摘要的 `doctorReply` 字段在通过消息明细回复时不填充，客户端用明细最后一条兜底展示；彻底解决需后端在追加医生消息时同步回写该字段。
- 运营图表为 Compose 自绘，未引入图表库。
- 后续可加：Room 离线缓存、Hilt、刷新令牌自动续期、Paging 历史消息。

## 10. 目录结构

```
hospita-android/
├─ app/src/main/java/com/rongchengyishu/his/
│  ├─ data/            remote（Retrofit）、local（DataStore）、model、demo（处方/咨询/通知）
│  ├─ ui/              AppViewModel、theme、components、screens
│  ├─ reminder/        用药提醒 Worker
│  └─ MainActivity.kt  导航与角色化底栏
├─ app/src/main/res/   主题、网络配置、drawable（设计稿素材）
├─ docs/               截图总览、后端接口清单、重构报告
└─ screenshots/        真机逐屏截图（20+ 张）
```

## 14. 小蓉助手（悬浮就医助手）

患者端右下角有小蓉的悬浮入口，点击展开聊天面板。它主要做两件事：**帮患者查信息**、**做智能分诊**，不用患者自己在各页面翻找。

- 实现：`data/demo/XiaorongBrain.kt`（应答逻辑与页面卡片）、`ui/components/XiaorongAssistant.kt`（悬浮入口 + 聊天面板），在 `MainActivity.kt` 里按角色挂载，仅患者可见。
- 信息查找：直接读当前登录患者的数据回答「我的预约 / 排队进度 / 我的用药 / 处方配药到哪一步 / 费用合计 / 未读消息」，并附页面卡片一键跳转。
- 智能分诊：描述症状（如「发烧咳嗽三天」「孩子起红疹很痒」）即按离线分诊规则给出建议科室与依据，并给出去挂号入口。
- 页面卡片可以跳到挂号、预约、用药、分诊、咨询等页面；不发起网络请求，不收集聊天内容。
- 后续接真实大模型或医院实时数据时，只需替换 `XiaorongBrain.reply()` 的数据来源，界面不用改。

截图：`screenshots/71-home-xiaorong-fab.png`、`72-xiaorong-chat.png`、`73-assistant-jump-register.png`、`74-xiaorong-triage.png`、`75-xiaorong-lookup.png`。