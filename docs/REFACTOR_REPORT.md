# 蓉城医枢 · Web 作业到 Android App 的重构整合报告

> 课程：软件体系结构期末作业
> 交付物：`hospita-android`（Kotlin + Jetpack Compose 单模块 Android 工程）+ 可安装 APK + 15 张模拟器验收截图
> 原项目：`D:\android qimo homework\hospita`（React 18 + Vite 5 前端、Spring Boot 3 后端、Python BERT 分诊模型、设计稿与文档）

---

## 1. 重构目标与范围

原作业是一套「Web 前端（58 个源文件）+ Java 后端（357 个文件，23 个 Controller / 78 个接口）+ 本地分诊模型」的完整医院信息系统，功能覆盖挂号、就诊、用药、咨询、运营统计。本次任务不是简单套壳，而是：

1. **换端**：把 B/S 交互重写为原生 Android（Compose）单 App；
2. **整合**：把原先分散在「患者端 / 医生端 / 管理端」的多套 Web 页面，合并为「一套 App + 角色化首页 + 底部四 Tab」；
3. **可演示**：后端依赖 MySQL，教室/答辩环境不一定具备，必须做到**无后端也能完整走通业务主线**；
4. **保留契约**：接口地址、响应信封、错误码、演示账号与后端保持一致，便于随时切换在线。

不做的部分：不重写后端、不改分诊模型权重、不实现处方/发药的写接口（后端未部署，写操作无意义）。

## 2. 原系统盘点与模块映射

| 原 Web 模块（React 页面 / 接口） | Android 落地 | 关键文件 |
| --- | --- | --- |
| 登录 / 演示账号（`/api/v1/auth/login`） | 登录页 + 会话持久化 | `ui/screens/LoginScreen.kt`、`ui/AppViewModel.kt` |
| 首页门户（快捷入口、科室导航） | 首页（AI 卡 + 角色工作台 + 四宫格 + 热门科室） | `ui/screens/HomeScreen.kt` |
| 智能分诊（`/api/ai/patient-advice` + BERT 模型） | 分诊页（在线接口 / 离线规则双路径） | `ui/screens/TriageScreen.kt`、`data/demo/TriageRules.kt` |
| 挂号（科室/医生/排班/下单） | 三段式挂号 + 预约列表 | `ui/screens/RegistrationScreen.kt`、`AppointmentsScreen.kt` |
| 候诊叫号（`/api/v1/queue`） | 候诊查询（当前叫号、前方人数、排队号） | `ui/screens/QueueScreen.kt` |
| 用药管理（计划、打卡） | 用药计划 + 打卡 + 本地提醒 | `ui/screens/MedicationScreen.kt`、`reminder/MedicationReminderWorker.kt` |
| 在线咨询（会话消息） | 咨询页（气泡、快捷问题、自动回复） | `ui/screens/ConsultScreen.kt` |
| 医生工作台（候诊队列、接诊） | 医生工作台（队列、号源、概览） | `ui/screens/DoctorScreen.kt` |
| 运营看板（统计接口） | 运营看板（KPI、7 日趋势、科室负荷） | `ui/screens/StatsScreen.kt` |
| 个人中心 / 设置 | 个人中心、连接设置、接口清单 | `ProfileScreen.kt`、`SettingsScreen.kt`、`ApiDocScreen.kt` |

原 Web 端 78 个接口的字段级清单已整理为 `docs/BACKEND_API.md`，App 内也提供只读的「接口清单」页，答辩现场无需打开电脑即可对照。

## 3. 目标架构

```
┌──────────────────────── UI 层（Jetpack Compose） ────────────────────────┐
│ LoginScreen  HomeScreen  TriageScreen  RegistrationScreen  …  StatsScreen │
│                          只读 AppUiState，通过回调把事件交给 ViewModel      │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │ StateFlow<AppUiState> / 事件方法
┌───────────────────────────────────▼──────────────────────────────────────┐
│ AppViewModel（单一状态持有者）                                            │
│  loading/busy/session/config/online/departments/doctors/slots/…/triage    │
└───────────────────────────────────┬──────────────────────────────────────┘
                                    │ suspend 调用
┌───────────────────────────────────▼──────────────────────────────────────┐
│ HisRepository（唯一数据入口，负责在线/离线编排）                          │
│  ├── HisApi（Retrofit）──────────────► Spring Boot :8080                   │
│  ├── AppStore（DataStore）──────────► 会话/预约/打卡/消息/配置             │
│  └── DemoData + TriageRules ────────► 离线演示数据与规则引擎               │
└──────────────────────────────────────────────────────────────────────────┘
```

关键取舍：

- **单 Activity + Navigation Compose**：14 个路由集中在 `MainActivity.kt` 的 `NavHost`，避免多 Activity 的返回栈与状态同步成本。
- **不用 Hilt**：依赖只有 `AppStore → HisRepository → AppViewModel` 一条链，`AppContainer` 手写注入更透明，也避免注解处理器拖慢构建。
- **不用 Room**：业务数据量小、结构稳定，DataStore + Gson 足够；Room 引 KSP/编译器版本耦合，收益不抵风险。
- **双数据源而非 Mock 拦截器**：`HisRepository` 先做健康探测，失败才走本地演示数据，切换点单一、可测试，也让「在线」成为真实路径而非假实现。

## 4. 关键技术实现

### 4.1 会话持久化（重构后新增的坑）

首版登录只写内存，`force-stop` 后回到登录页。修复为：登录成功即 `saveSession(token, user, demo)` 落 DataStore，`refresh()` 冷启动时恢复 `AppUiState.session`。验收方式：登录 → 强行停止 → 重启，直接进入首页。

### 4.2 分诊：在线优先、规则兜底

- 在线：`POST /api/ai/patient-advice`，参数 `patientName/gender/age/symptomSummary`，解析 `AiResponse`（primary/secondary/tertiary/risk/source/confidence/top3）。
- 离线：`TriageRules.classify(age, symptom)`，**年龄 < 14 直接儿科**，其余按下表首个命中词判定，返回 `code → 命中原因`；未命中回全科。
- UI 展示置信度进度条、来源标签（本地规则 / 本地模型 / DeepSeek）、「建议挂此科」与免责声明，符合医疗场景的合规表达。
- 验收：`发烧咳嗽三天了` → 内科 62%（规则）；接入 8010 端口模型时同一入口返回模型结果，前端零改动。
- 科室解析修复：先按 `top3` 科室名精确匹配；为空时退化为「建议正文中出现的最长科室名」（如正文写「建议挂皮肤科。」即解析为皮肤科）；仍无才回全科。置信度缺失时用 0.62 而不是 0.8，避免卡片显示「全科门诊 80%」这类自相矛盾结果；后端在本地模型不可用时也会按关键词补出 `top3`，保证双路径一致。

### 4.3 挂号与候诊

下单生成排队号（科室首字母 + 当日序号，如 `A001`）与单号（`RG` + 时间戳后 6 位），写入 DataStore 并立即刷新列表；候诊页由同一份预约数据推导「前方等待人数 / 预计等待 / 签到状态」，保证两个页面数据一致。

### 4.4 用药打卡与提醒

打卡键为「药物 ID + 日期 + 时段」，必须按「第 1 次 → 第 N 次」顺序完成：只有下一次可点，后面的次数要等前面的打完才解锁，撤销只能从最后一次往回撤；历史数据里跳过前面次数的脏记录会在读取时自动纠正。进度条由 `已打卡 / 总时段` 实时计算。`MedicationReminderWorker` 每 6 小时检查一次，只在 8:00–21:00 且存在未打卡时段时发送通知（渠道 `medication_reminder`），避免夜间打扰。

### 4.5 咨询自动回复

发送消息先落库，再按关键词（发热、头痛、复诊、取药）匹配预设的医生话术，2 s 后落库回复；既保证演示流畅，也保留接入后端 SSE/WebSocket 的位置（`HisRepository.sendMessage`）。

## 5. 验收记录

| 项目 | 结果 |
| --- | --- |
| 构建 | `clean :app:assembleDebug :app:testDebugUnitTest` → BUILD SUCCESSFUL，APK 19.5 MB |
| 单测 | `TriageRulesTest` 7 项全绿（儿童优先、内科/皮肤科命中、全科兜底、数据自洽、排班稳定、角色标签） |
| 运行环境 | Pixel_8 AVD（API 35，x86_64，软件渲染），Android Studio 自带 jbr 21 与 SDK 36 |
| 逐屏走查 | 登录、首页、分诊、科室/医生/时段、预约、候诊、用药、咨询、个人中心、医生工作台、运营看板、接口清单，共 15 屏截图（`screenshots/`、`docs/screens-overview.png`） |
| 会话回归 | force-stop 后重启保持登录态 |
| 数据回归 | 预约/打卡/消息在重启后仍在（DataStore 生效） |

## 6. 工程化踩坑记录（可复现）

1. **Gradle Wrapper 无法生成**：`gradle wrapper` 会 HEAD 校验 `services.gradle.org` 的分发包，本机网络偶发失败报 `Test of distribution url … failed`；加 `--offline` 后正常生成 `gradlew/gradle-wrapper.jar`。
2. **控制台截断**：Gradle `--console=plain` 把 `e:` 行截到 119 列，定位不到文件行号；改为 `gradle … *> build.log` 后从日志中按 `DoctorScreen.kt:` 提取完整错误。
3. **Compose 作用域**：`Modifier.weight(1f)` 只能在 `RowScope` 内使用，私有 Composable 内部调用会编译失败，必须把 `modifier` 作为参数从调用方传入。
4. **文件编码**：用 PowerShell `Set-Content` 改写含中文的 `.kt` 文件会按 GBK 读取再以 UTF-8 写回，产生乱码并破坏字符串字面量；必须用编辑工具或显式 UTF-8 读写（本次事故后已全仓扫描确认无残留乱码）。
5. **端口冲突**：宿主机 8000 被 C-Lodop 打印服务占用，分诊模型服务改用 8010，并同步 `application.yml` 的 `ml.model.base-url`。
6. **模拟器点击**：Compose 无稳定控件 ID，`adb shell input tap` 需先 `uiautomator dump` 解析 `bounds` 中心点；`input text` 不支持中文，因此在分诊与咨询页提供预置短语 chip，既方便演示也便于自动化。

## 7. 与原作业的差异和后续演进

- **形态**：Web 多页 → 原生单 App（角色化首页），交互从「路由跳转」变为「底部 Tab + 栈式导航」。
- **离线能力**：原 Web 强依赖后端与数据库；Android 端具备完整离线演示闭环，这是在答辩约束下做出的架构级增强。
- **可演进点**：Room 离线缓存与多端冲突合并、Hilt 统一注入、刷新令牌自动续期、医生接诊写接口、Paging 加载历史消息、深色主题细节打磨。
- **未覆盖**：处方开具、药房发药、收费结算等写操作只做界面与本地状态，待后端部署后再对接。