# 蓉城医枢 · 智慧医院 Android 客户端

`hospita-android` 是把原 Web 版「蓉城医枢」医院信息系统（React 前端 + Spring Boot 后端 + 医疗分诊模型）用 **Kotlin + Jetpack Compose** 重构整合后的 Android App。
一套代码覆盖患者就医主链路与医护/运营角色视图，并且**在后端不可用时也能完整演示**：需在登录页显式打开「演示模式」（默认关闭），不会静默降级；在线时走真实后端 + MySQL。

![界面总览](docs/screens-overview.png)

---

## 1. 技术栈

| 领域 | 选型 |
| --- | --- |
| UI | Jetpack Compose（BOM 1.8.2）、Material 3（1.3.2）、Material Icons Extended |
| 架构 | 单 Activity + Navigation Compose（2.9.0）、`ViewModel` + `StateFlow` + 单向数据流 |
| 生命周期 | lifecycle-runtime-compose / viewmodel-compose 2.9.0 |
| 持久化 | DataStore Preferences 1.1.7（Gson 序列化 JSON） |
| 后台任务 | WorkManager 2.10.1（用药提醒，6 小时检查一次，8:00–21:00 推送） |
| 网络 | Retrofit 2.11.0 + Gson + OkHttp 4.12.0（2 s 连接 / 8 s 读取超时） |
| 并发 | Kotlin Coroutines 1.10.2 |
| 构建 | AGP 8.9.2、Kotlin 2.1.21、Gradle 8.11.1、JDK 17、compileSdk 36 / minSdk 26 / targetSdk 36 |

> 刻意没有引入 Hilt 与 Room：项目规模不需要重量级 DI，DataStore 已满足本地状态持久化；这样避免 KSP 额外构建链，保证任何 Android Studio 版本都能一次编译通过（可作为后续演进方向，见 `docs/REFACTOR_REPORT.md`）。

## 2. 快速开始

### 方式一：Android Studio（推荐）

1. `File → Open` 选择本目录 `hospita-android`（不是外层 `android qimo homework`）。
2. 等待 Gradle Sync 完成（首次会自动下载 Gradle 8.11.1 与依赖，约 3–5 分钟）。
3. 选择 `Pixel_8` 等 API 35+ 模拟器或真机，点击 Run。

### 方式二：命令行

```powershell
cd "D:\android qimo homework\hospita-android"
.\gradlew.bat :app:assembleDebug          # 输出 app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat :app:testDebugUnitTest      # 7 个 JVM 单测
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

已构建好的 APK：`dist\rongchengyishu-debug.apk`（约 19 MB，debug 签名，可直接安装）。

## 3. 演示账号

「演示模式」默认**关闭**；打开后必须使用演示口令 `123456`，账号只来自内置白名单（A001 / K001 / Y001 / H001），未知账号按患者处理。连后端时用「工号或手机号 + 密码 123456」真实登录，例如 `A001`、`K001`、`13800000012`。

| 账号 | 角色 | 登录后可见 |
| --- | --- | --- |
| `H001` | 患者 | 智能分诊、挂号、候诊、用药、咨询 |
| `K001` | 医生 | 首页顶部「工作台」→ 医生工作台（候诊队列、今日概览） |
| `A001` | 管理员 | 首页顶部「工作台」→ 运营看板（指标、趋势、科室负荷） |
| `Y001` | 药房 | 同患者端，可演示用药计划 |

## 4. 功能地图（八大模块）

| # | 模块 | 页面 | 源码 |
| --- | --- | --- | --- |
| 1 | 登录与角色 | 登录页、演示账号、会话持久化 | `ui/screens/LoginScreen.kt`、`ui/AppViewModel.kt` |
| 2 | 首页门户 | 问候语、AI 分诊入口、角色工作台、常用服务、热门科室 | `ui/screens/HomeScreen.kt` |
| 3 | 智能分诊 | 症状描述 + 预置短语、科室置信度、直达挂号 | `ui/screens/TriageScreen.kt`、`data/demo/TriageRules.kt` |
| 4 | 挂号预约 | 科室 → 医生 → 时段三段式、单号生成、取消 | `ui/screens/RegistrationScreen.kt` |
| 5 | 候诊叫号 | 当前叫号、前方人数、预计等待、排队号 | `ui/screens/QueueScreen.kt` |
| 6 | 用药管理 | 打卡进度、计划卡片、漏服说明、本地提醒 | `ui/screens/MedicationScreen.kt`、`reminder/MedicationReminderWorker.kt` |
| 7 | 在线咨询 | 会话气泡、快捷问题、自动回复、消息落库 | `ui/screens/ConsultScreen.kt` |
| 8 | 角色工作台 | 医生工作台、运营看板、个人中心、连接设置、接口清单 | `ui/screens/DoctorScreen.kt`、`StatsScreen.kt`、`ProfileScreen.kt`、`SettingsScreen.kt`、`ApiDocScreen.kt` |

## 5. 后端对接

- 默认后端地址 `http://10.0.2.2:8080`（模拟器访问宿主机；真机请在「我的 → 连接设置」改成局域网 IP）。
- 启动时对 `GET /api/health` 做 2.5 s 探测只用于显示「在线/离线」状态；**登录与分诊是否走真实接口由「演示模式」开关决定，开关关闭时永远请求后端，失败直接报错，不会偷偷切到演示数据**。
- 明文 HTTP 仅允许 `10.0.2.2 / 127.0.0.1 / localhost`；其他地址必须 HTTPS，否则保存连接设置时会被拦下（`network_security_config.xml` + 地址校验）。
- 统一响应信封 `{ code, message, data, timestamp }`，成功码 `0000`；登录返回 `LoginResponse(token, refreshToken, expiresInSeconds, user)`。
- 关闭演示模式后请用真实账号：`A001 / K001 / Y001`（员工），患者用手机号 `13800000012`，口令均为 `123456`；`H001` 仅演示模式可用。
- 连续输错密码后服务端会要求图形验证码（`GET /api/v1/auth/captcha`，PNG）：App 登录页会自动展示验证码图片与输入框，可「换一张」后重新提交。
- 78 个后端端点的完整清单：`docs/BACKEND_API.md`，App 内「接口清单」页可离线查阅。
- 本项目已在 Windows + MySQL 8.4 + Spring Boot 3.3 的本地环境实测：关掉演示模式后用 `A001/123456` 登录，首页显示「系统管理员 · 在线」；未接后端时打开演示模式同样可完整演示。

## 6. 架构与关键实现

```
UI (Compose Screens)
   │  ui: StateFlow<AppUiState>
AppViewModel ── 唯一状态持有者，暴露事件方法
   │
HisRepository ── 唯一数据入口：在线/离线双源编排
   ├── HisApi (Retrofit)  ──► Spring Boot
   ├── AppStore (DataStore) ── 会话 / 预约 / 打卡 / 消息
   └── DemoData / TriageRules ── 离线演示数据与规则引擎
```

- **会话持久化**：登录成功即写 DataStore，冷启动由 `refresh()` 恢复，进程被杀也不掉登录。
- **分诊双路径**：在线调用 `POST /api/ai/patient-advice`；离线用 `TriageRules`（<14 岁强制儿科，其余按关键词命中内科/外科/皮肤科等，未命中回全科）。返回置信度、命中原因与免责声明。
- **挂号事务**：下单后生成排队号（科室首字母 + 序号）与单号（`RG` + 时间戳后六位），写入 DataStore 并即时刷新「我的预约」。
- **用药打卡**：以「药物-日期-时段」为键去重，进度条实时计算；WorkManager 每 6 小时检查一次，仅在 8:00–21:00 发通知。
- **咨询自动回复**：先落库用户消息，2 s 内按关键词（发热/头痛/复诊等）生成医生回复并落库，保证演示节奏。

## 7. 安全加固

在项目安全测试后，客户端补了以下加固（后端侧改动见主仓库的《安全修复说明》）：

- 删除「远程登录失败自动降级演示」逻辑，避免任意密码进入本地管理员会话；演示登录必须显式开关 + 口令 `123456` + 白名单账号。
- `network_security_config.xml` 默认禁止明文流量，仅模拟器/本机回环白名单允许 HTTP；连接设置页对非白名单 HTTP 地址红字提示并禁止保存。
- `allowBackup=false`，备份/迁移规则排除 DataStore；退出登录与切换账号都会清空业务缓存。
- 非登录接口的 HTTP 401 自动清会话并提示重新登录。
- 登录页支持服务端图形验证码：错误达阈值后自动显示 PNG 验证码（服务端不再输出可解析的 SVG 明文），输入后带 `captchaId/captchaCode` 重新提交。

## 8. 测试与验收

- 单元测试（`app/src/test/.../TriageRulesTest.kt`）：儿童优先、关键词命中内科/皮肤科、全科兜底、科室与医生数据自洽、排班稳定、角色标签，共 **7 项全部通过**。
- 模拟器（Pixel_8 / API 35）逐屏走查并截图：登录、首页、分诊、挂号三段、预约、候诊、用药、咨询、个人中心、医生工作台、运营看板、接口清单，见 `screenshots/`。
- 回归验证：构建 `clean :app:assembleDebug :app:testDebugUnitTest` 通过；`force-stop` 后重启仍保持登录态。

## 9. 已知限制与后续方向

- 医生接诊、处方、药房发药等**写操作**目前只做展示与本地状态，未接后端写接口（后端需 MySQL 与权限令牌）。
- 运营图表为 Compose 自绘（`Canvas`/`Box`），未引入图表库，便于控制包体与风格统一。
- 后续可加：Room 做离线缓存与冲突合并、Hilt 统一注入、刷新令牌自动续期、Paging 加载历史消息、深色模式细节打磨。
## 10. 角色与功能边界（演示版）

App 按登录账号的角色自动切换页面与底部导航：

- **患者端**：首页、预约、用药、我的。挂号、候诊、在线咨询、智能分诊等「看病」功能只在这里出现。用药页由就诊状态驱动：未挂号提示「请先挂号」，已挂号未接诊提示「请先前往对应科室接诊」，医生已开方待配药提示「请前往药房取药」，只有药房配药完成后才显示用药计划与打卡。
- **医生端**：只有「接诊」与「我的」。接诊候诊列表里点「接诊并开方」，可增删药品、自定义药品与「诊断 / 医嘱」，也可一键追加常用药；开方后处方进入药房待配药队列。顶部「今日已完成」页签可查看今天已完成出诊的患者（按完成时间倒序，开方后自动归入）。
- **药房端**：只有「配药」与「我的」。医生开方后处方才会出现在「待配药」，核对后点「配药」即完成发药；未开方的患者不会出现。
- **管理员端**：只有「管理」与「我的」。用于用户与角色、运营统计、接口清单、演示数据重置、连接设置，不参与挂号/接诊/配药。
- 三端共享一套演示「就诊流转」：患者挂号 → 医生候诊队列出现该患者 → 开方后进入药房「待配药」→ 药房配药后转「已配药」，患者用药页随即生成用药计划。流转记录持久化在本地 DataStore（按用户隔离），关闭 App 再打开仍保留；管理员可在「管理 → 演示数据重置」恢复初始演示数据。
- 演示账号：患者 13800000012 / 医生 K001 / 药房 Y001 / 管理员 A001，密码均为 123456；H001 仅演示模式可用。
- 患者可自助注册：登录页「还没有账号？注册患者账号」→ 填写姓名、手机号、性别、出生日期、年龄、居住地址、密码，注册成功后自动登录，并获得就诊卡号（RC+年份+序号）。
- 医生/药房账号由管理员发放：管理员 →「用户与角色」→ 开通新账号，填写姓名、手机号、角色（医生/药房）、科室与号别（医生）、初始密码，提交后系统生成工号（Kxxx/Yxxx）并可直接登录。
- 演示数据按账号隔离：刘小明（13800000012）自带 1 条示例预约与 3 个用药计划；其他新注册账号从空数据开始，不会看到别人的预约、消息或用药计划。
- 智能分诊建议会把模型返回的 `[Primary]` 等标记清洗为可读文本；「其他可能科室」只展示置信度 ≥5% 的候选。

## 11. 在线咨询（科室 / 医生定向问诊）

- 患者从首页进入「在线咨询」后，先选择科室，再选择该科室的医生，然后才会创建与这位医生的会话；同一医生只会有一个会话，历史消息保留。
- 患者提问会出现在对应医生端「咨询」列表里（带未读/待回复提示）；医生在咨询页回复后，患者端会话即时显示回复。
- 咨询记录保存在本地 DataStore（与处方流转一致），关闭 App 再打开仍然保留；重启后台不会丢失。
- 演示会话：刘小明与张三（4 条）、王强与张三（1 条）。
