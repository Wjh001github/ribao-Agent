# 日报系统（ribao）项目结构

本地启动：见 [docs/STARTUP.md](./STARTUP.md)；快捷脚本 `.\scripts\start-all.ps1` 或 `.\scripts\start-dev.ps1`

## 目录说明

| 目录 | 说明 |
|------|------|
| `日报前端/` | Vue3 + Vite 业务前端，端口 **8888** |
| `bisp-sv/` | Spring Boot 业务后端，端口 **9090** |
| `scripts/` | 本地环境脚本（数据库初始化、启动等） |
| `docker-compose.yml` | Docker Desktop **ribao** 栈：frontend、backend、redis |

## 前端业务页面（`日报前端/src/views/report/`）

- `history.vue` — 我的日报
- `audit.vue` — 查阅日报
- `list.vue` — 查阅项目日报
- `personnelall.vue` / `personnelall2.vue` — 人员汇总
- `personnelmanage.vue` / `jobmanage.vue` — 人员与岗位管理
- `notifications.vue` — 通知
- `reimbursement.vue` — 报销
- `apply.vue` / `approval.vue` / `leavehistory.vue` — 请假流程

## 后端业务包（`bisp-sv/src/main/java/com/bisp/asiainfo/`）

Controller：`DailyReport`、`Employee`、`EmployeeLeave`、`Notification`、`Department`、`Position`、`Lap` 等。

## 已移除（非日报业务）

- `bisp-ui/` — 旧版独立前端，与当前 `日报前端` 重复
- 模板演示：`views/visualizing`、`views/fun`、`views/pages` 等（vue-next-admin 示例）
- `cmcc` 包内 Demo 客户 CRUD、`/demo` 接口及 slave 测试 Mapper
- 简历优化相关 `scripts/resume-*`

## OpenClaw 助手与鉴权

| 路径 | 鉴权 |
|------|------|
| `/assistant/businessTrip/preview`、`/execute` | 用户 JWT |
| `/assistant/businessTrip/executeByAssistant` | 请求头 `X-Ribao-Assistant-Key`（`ribao.assistant.api-key`） |
| `/notifications/publishByAssistant` | 同上 |

密钥在 `JwtTokenFilter` 与 Controller 双层校验；生产环境请通过环境变量覆盖默认本地密钥。

前端 `useOpenClawChat` 对出差/通告走后端 preview，仅通用对话请求 OpenClaw；上下文截断为最近 8 条消息。

## 保留的 cmcc 基础设施

`SsoController`、`MinioController`、`RemoteController` 及 Filter/Interceptor 仍被 Spring 装配，与日报 JWT 登录并存，未在前端直接调用。

## 无用文件扫描

```powershell
node scripts/find-unused-files.mjs
```

结果写入 `scripts/unused-files-report.json`（仅列出**未被 import 链引用**的文件，动态字符串路径可能误报，删除前需人工确认）。
