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
