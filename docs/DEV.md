# 日报系统本地开发指南

> **完整启动流程（含 MySQL / Redis / Ollama / OpenClaw / Prompt Optimizer）见 [STARTUP.md](./STARTUP.md)**

## 服务端口

| 服务 | 端口 | 说明 |
|------|------|------|
| 前端 `日报前端` | 8888 | Vite dev，`VITE_API_URL=http://localhost:9090/` |
| 后端 `bisp-sv` | 9090 | Spring Boot，profile 默认 `dev` |
| Redis | 6379 | 密码 `123456`，`docker-compose.yml`（ribao 栈） |
| MySQL | 3306 | 库名 `bisp_job_daily`，用户 `root` / `123456` |

## 一键启动

```powershell
cd D:\Java\ribao

# 仅 Redis + 后端 JAR + 前端（需 MySQL 已运行、已打包 JAR）
.\scripts\start-dev.ps1

# 全流程（MySQL 检查 + Redis + Ollama + OpenClaw + 前后端）
.\scripts\start-all.ps1

# 不要 AI 时
.\scripts\start-all.ps1 -SkipAI
```

或手动：

```powershell
# 1. Redis
docker compose up -d redis

# 2. 后端（需已打包 target/gzrb-sv.jar）
cd bisp-sv
& "C:\Program Files\Java\jre1.8.0_311\bin\java.exe" -Dfile.encoding=UTF-8 -jar target\gzrb-sv.jar

# 3. 前端
cd 日报前端
npm run dev
```

## 数据库初始化

```powershell
mysql -uroot -p123456 --default-character-set=utf8mb4 -e "source D:/Java/ribao/scripts/bisp_job_daily_init.sql"
```

已有库增量修复（工作类型、张伟上下级、报销审核人、问题反馈表）：

```powershell
mysql -uroot -p123456 --default-character-set=utf8mb4 -e "source D:/Java/ribao/scripts/fix_zhangwei_hierarchy.sql"
```

默认测试账号：`zhangwei` / `123456`（技术研发部上级，下属 liming、wangfang、zhoujie）。

**修改 Java 后端后**需在 IDEA 中重新 `mvn package -Pdev` 并重启 `gzrb-sv.jar`，新问题反馈等接口才会生效。

## 目录结构（业务）

- `日报前端/src/views/report/` — 日报、请假、审批等业务页
- `日报前端/src/api/report/` — 接口封装
- `bisp-sv/src/main/java/com/bisp/asiainfo/` — 后端业务代码

## 后续接入 Agent / AI

建议在以下位置扩展，便于 Cursor Agent 与外部 AI 网关协作：

1. **项目规则** — `.cursor/rules/`（已含 `karpathy-guidelines`）
2. **业务上下文** — 在本文件或 `docs/context.md` 维护 API 约定、字段说明
3. **后端扩展点** — `bisp-sv` 中 DeepSeek 相关配置见 `dev/application.properties` 的 `deepseek.*`
4. **本地 AI 代理** — 前端 `vite.config.ts` 已将 `/api` 代理到 `localhost:11434`（Ollama 等），可按需对接

修改需求（Bug / UI / 优化）可直接在 Cursor 中描述，并 `@docs/DEV.md` 或具体文件路径。
