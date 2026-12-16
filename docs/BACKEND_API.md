# 后端接口清单

共 23 个控制器，78 个接口。

## controller/AiController.java

| 方法 | 路径 |
|---|---|
| POST | `/api/ai/registration-advice` |
| POST | `/api/ai/patient-advice` |
| POST | `/api/ai/doctor-medication-advice` |

## controller/AuthController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/auth/config` |
| POST | `/api/auth/sms-code` |
| POST | `/api/auth/email-code` |
| POST | `/api/auth/login` |
| POST | `/api/auth/refresh` |
| POST | `/api/auth/logout` |
| GET | `/api/auth/me` |

## controller/HealthController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/health` |
| GET | `/api/health/realtime` |

## controller/MlFeedbackController.java

| 方法 | 路径 |
|---|---|
| POST | `/api/ai/feedback/{id}` |

## controller/SsoController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/sso/authorize` |
| POST | `/api/sso/token` |
| GET | `/api/sso/validate` |
| POST | `/api/sso/logout` |

## v1/CacheStatsController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/cache/stats` |

## v1/RoleController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/permissions` |
| GET | `/api/v1/roles` |
| PUT | `/api/v1/roles/{code}/permissions` |

## v1/V1AuthController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/auth/config` |
| POST | `/api/v1/auth/login` |
| POST | `/api/v1/auth/sms-code` |
| POST | `/api/v1/auth/email-code` |
| GET | `/api/v1/auth/me` |
| POST | `/api/v1/auth/logout` |

## v1/V1QrAuthController.java（扫码确认登录电脑网页端）

电脑网页端先调用 `/api/v1/auth/qr/start` 生成二维码并自行轮询 `/poll`、兑换 `/exchange`；安卓 App 只调用下面两个接口，均需携带 App 当前登录令牌 `Authorization: Bearer <token>`。

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/v1/auth/qr/scan` | App 扫码上报。Body：`{ "ticket": "二维码原文 rcqr://login?t=...", "device": "设备名（可选）" }`；成功 `data`：`{ "status": "SCANNED", "portal": "patient 或 staff", "expiresInSeconds": 120 }` |
| POST | `/api/v1/auth/qr/confirm` | App 确认 / 取消。Body：`{ "ticket": "同一二维码原文", "approve": true }`（取消传 `false`）；成功 `data`：`{ "status": "CONFIRMED 或 CANCELLED", "portal": "patient 或 staff", "expiresInSeconds": 120 }` |

说明：

- 二维码原文对 App 不透明，只检查前缀 `rcqr://login?t=`，整串原样放入 `ticket`，不拆分不校验内部字段；App 不记录 ticket 与令牌日志，也不用 URL 查询参数传令牌。
- 确认成功后 App 自身保持原登录账号，不使用返回状态覆盖本地会话（后端 confirm 不返回新令牌）。
- 演示模式或未登录状态禁止扫码确认。

错误码（统一信封 `{ code, message, data, timestamp }`，HTTP 非 2xx 时 Retrofit 抛 HttpException，App 解析 `code` 映射中文提示）：

| 错误码 | HTTP | 含义 | App 提示 |
|---|---|---|---|
| AUTH-417 | 403 | 当前账号不属于该二维码登录入口 | 当前账号不属于该登录入口，请切换电脑端入口或使用对应角色账号 |
| AUTH-418 | 410 | 二维码已过期 | 二维码无效或已过期，请在电脑端刷新二维码 |
| AUTH-419 | 409 | 二维码已使用或已取消 | 二维码已被使用或已取消，请在电脑端刷新后重试 |
| AUTH-420 | 409 | 二维码已被其他账号扫描 | 该二维码已被其他账号扫描，请刷新电脑端二维码 |
| AUTH-421 | 404 | 二维码无效 | 二维码无效或已过期，请在电脑端刷新二维码 |
| BUS-105 | 400 | 尚未扫码就确认 | 使用后端 message |
| AUTH-401 / AUTH-404 / AUTH-410 | — | App 会话失效 | 沿用 `ApiFactory.onUnauthorized` 现有处理 |

网络异常统一提示：网络异常，请检查服务端地址与网络后重试。

## v1/V1CaptchaController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/auth/captcha` |

## v1/V1ConsultController.java

| 方法 | 路径 |
|---|---|
| PUT | `/api/v1/consult-messages/{id}/reply` |
| PUT | `/api/v1/consult-messages/{id}/read` |
| PUT | `/api/v1/consult-messages/{id}/close` |
| GET | `/api/v1/consult-messages/{id}/items` |
| POST | `/api/v1/consult-messages/{id}/items` |

## v1/V1DemoController.java

| 方法 | 路径 |
|---|---|
| POST | `/api/v1/demo/reset` |

## v1/V1ExamRequestController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/exam-requests/catalog` |
| PUT | `/api/v1/exam-requests/{id}/cancel` |

## v1/V1MedicationConsultController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/medication-consults/{id}` |
| POST | `/api/v1/medication-consults/{id}/items` |
| PUT | `/api/v1/medication-consults/{id}/read` |
| PUT | `/api/v1/medication-consults/{id}/close` |

## v1/V1MedicationController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/medications/inventory` |
| POST | `/api/v1/medications/inventory/adjust` |
| GET | `/api/v1/medications/conflicts` |

## v1/V1MedicationPlanController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/medication-plans/mine` |
| GET | `/api/v1/medication-plans/mine/adherence` |
| GET | `/api/v1/medication-plans/{id}/check-ins` |
| PUT | `/api/v1/medication-plans/{id}/check-in` |

## v1/V1PatientController.java

| 方法 | 路径 |
|---|---|
| POST | `/api/v1/patients/register` |

## v1/V1PatientRecordController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/patients/{patientUserId}/medical-record` |

## v1/V1RegistrationController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/registrations/summary` |
| GET | `/api/v1/registrations/cancels/mine` |
| GET | `/api/v1/registrations/{id}` |
| DELETE | `/api/v1/registrations/{id}` |
| POST | `/api/v1/registrations/{id}/cancel` |
| POST | `/api/v1/registrations/{id}/check-in` |
| PUT | `/api/v1/registrations/{id}/diagnosis` |
| GET | `/api/v1/registrations/{id}/diagnoses` |
| GET | `/api/v1/registrations/{id}/prescription` |
| POST | `/api/v1/registrations/{id}/prescription` |
| PUT | `/api/v1/registrations/{id}/dispense` |

## v1/V1ScheduleController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/schedules/slots` |
| POST | `/api/v1/schedules/batch` |
| PUT | `/api/v1/schedules/{id}` |
| DELETE | `/api/v1/schedules/{id}` |

## v1/V1StatsController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/stats/overview` |
| GET | `/api/v1/stats/analytics` |
| GET | `/api/v1/stats/workbench` |
| GET | `/api/v1/stats/hourly` |
| GET | `/api/v1/stats/pharmacy` |

## v1/V1UserController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/users/summary` |
| PUT | `/api/v1/users/{id}` |
| PUT | `/api/v1/users/{id}/status` |

## v1/V1VisitController.java

| 方法 | 路径 |
|---|---|
| GET | `/api/v1/visits/queue` |
| POST | `/api/v1/visits/{registId}/call` |
| POST | `/api/v1/visits/{registId}/pass` |
| POST | `/api/v1/visits/{registId}/hold` |
| GET | `/api/v1/visits/mine` |

## realtime/V1RealtimeController.java

| 方法 | 路径 |
|---|---|
| POST | `/api/v1/realtime/ticket` |
