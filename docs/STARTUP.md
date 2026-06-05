# 本地环境完整启动流程

本文档覆盖 **ribao 日报业务** 与周边 **AI / 工具链**（Ollama、OpenClaw、Prompt Optimizer 等）的推荐启动顺序、验证方式与常见问题。路径以 `D:\Java\ribao` 为例，可按你本机实际目录替换。

---

## 1. 服务总览

| 服务 | 端口 | 是否必需 | 说明 |
|------|------|----------|------|
| **MySQL** | 3306 | 是 | 库名 `bisp_job_daily`，用户 `root` / 密码 `123456` |
| **Redis** | 6379 | 是 | 密码 `123456`；与前后端同在 `docker-compose.yml` 的 **ribao** 栈 |
| **bisp-sv（后端）** | 9090 | 是 | Spring Boot JAR 或 `mvn spring-boot:run` |
| **日报前端** | 8888 | 是 | Vite dev，业务 API 指向 `http://localhost:9090/` |
| **Ollama** | 11434 | 助手需要 | 本地大模型，默认 `qwen2.5:1.5b` |
| **OpenClaw Gateway** | 18789 | 助手需要 | 前端助手 `/openclaw` 代理到此 |
| **Prompt Optimizer** | 8081 | 可选 | Docker `prompt-optimizer`，Cursor 提示词优化 |
| OpenClaw 控制台 | 18790 | 可选 | 与 Gateway 同容器 bridge 端口 |

```mermaid
flowchart TB
  subgraph infra [基础设施]
    MySQL[(MySQL 3306)]
    Redis[(Redis 6379)]
  end
  subgraph ribao [ribao 业务]
    FE[日报前端 8888]
    BE[bisp-sv 9090]
  end
  subgraph ai [AI 可选]
    Ollama[Ollama 11434]
    OC[OpenClaw 18789]
  end
  FE -->|VITE_API_URL| BE
  BE --> MySQL
  BE --> Redis
  FE -->|/openclaw 代理| OC
  OC --> Ollama
```

---

## 2. 环境准备（首次）

### 2.1 必装软件

| 软件 | 版本建议 | 用途 |
|------|----------|------|
| Docker Desktop | 最新稳定版 | Redis、Ollama、OpenClaw、Prompt Optimizer |
| JDK | 8（与项目一致） | 运行 `gzrb-sv.jar` |
| Maven | 3.6+ | 打包 / `spring-boot:run` |
| Node.js | 16+ | 前端 `npm run dev` |
| MySQL Server | 8.0 | 业务库（可本机服务，非 Docker） |

### 2.2 首次克隆后

```powershell
# 前端依赖
cd D:\Java\ribao\日报前端
npm install

# 后端打包（生成 target\gzrb-sv.jar）
cd D:\Java\ribao\bisp-sv
# 若打包报 mapper 残留，先删 target\classes\mapper\master\BispDemoCustomerDao.xml
D:\Java\apache-maven-3.6.3\bin\mvn.cmd package -Pdev -DskipTests
```

### 2.3 数据库（仅首次或需要重置时）

```powershell
# 方式 A：脚本（会启动 MySQL 服务 MySQL8080，若存在）
D:\Java\ribao\scripts\init_local_db.ps1

# 方式 B：手动
mysql -uroot -p123456 -h 127.0.0.1 -P 3306 --default-character-set=utf8mb4 -e "source D:/Java/ribao/scripts/bisp_job_daily_init.sql"
```

已有库、只需补丁数据时：

```powershell
mysql -uroot -p123456 --default-character-set=utf8mb4 -e "source D:/Java/ribao/scripts/fix_zhangwei_hierarchy.sql"
```

**默认测试账号**：`zhangwei` / `123456`（技术研发部，含系统管理员路由权限；需重新登录后菜单生效）。

---

## 3. 推荐启动顺序

按依赖关系，建议 **自下而上** 启动：

```
MySQL → Redis → Ollama → OpenClaw Gateway → 后端 9090 → 前端 8888 →（可选）Prompt Optimizer 8081
```

只开发日报页面、不用右下角助手时，可跳过 **Ollama / OpenClaw**。

### 3.1 Docker Desktop 一键栈（推荐）

项目根目录 `docker-compose.yml` 在 Docker Desktop 显示为 **`ribao`**，仅三个服务：

| 服务名 | 容器名 | 端口 | 说明 |
|--------|--------|------|------|
| `redis` | ribao-redis | 6379 | 密码 `123456` |
| `backend` | ribao-backend | 9090 | 连栈内 `redis` + 宿主机 MySQL `host.docker.internal:3306` |
| `frontend` | ribao-frontend | 8888 | Vite dev → `http://localhost:8888` |

**前提：** 本机 MySQL 已启动且存在库 `bisp_job_daily`（见 §2.3、§4.1）。

**首次构建并启动：**

```powershell
cd D:\Java\ribao
docker compose down --remove-orphans
docker compose up -d --build
```

**Docker Desktop：** 点 **`ribao` 组播放** 启动全部；点 **`frontend` 播放** 会连带 `backend`、`redis`。

**验证：**

```powershell
docker compose ps
# 浏览器 http://localhost:8888 ，zhangwei / 123456
```

**停止：** `docker compose down`（在 `D:\Java\ribao` 目录执行）。

**OpenClaw / Ollama** 不在此 compose 内，助手仍按下文 4.3、4.4 在宿主机启动。前端容器通过 `host.docker.internal:18789` 代理 `/openclaw`（见 `日报前端/.env.docker`）；若助手报 HTTP 500，先 `docker logs ribao-frontend --tail 20` 看是否 `ECONNREFUSED 127.0.0.1:18789`。

---

## 4. 分步启动命令

### 4.1 MySQL

```powershell
# 若安装为 Windows 服务（示例名 MySQL8080）
Get-Service MySQL8080
Start-Service MySQL8080

# 验证
mysql -uroot -p123456 -h 127.0.0.1 -e "SHOW DATABASES LIKE 'bisp_job_daily';"
```

后端连接串见 `bisp-sv/src/main/resources/dev/application.properties`（`127.0.0.1:3306`）。

---

### 4.2 Redis（随 ribao 栈或单独起）

```powershell
cd D:\Java\ribao
docker compose up -d redis

docker exec ribao-redis redis-cli -a 123456 ping
```

---

### 4.3 Ollama（Docker 或本机）

**Docker 容器名一般为 `ollama`：**

```powershell
docker start ollama

# 验证
curl http://127.0.0.1:11434/api/tags
```

**拉取/确认模型（与 OpenClaw 配置一致）：**

```powershell
docker exec -it ollama ollama pull qwen2.5:1.5b
```

---

### 4.4 OpenClaw Gateway

安装目录示例：`D:\soft\openclaw\`。配置：`D:\soft\openclaw\config\openclaw.json`（需启用 `gateway.http.endpoints.chatCompletions.enabled: true`）。

```powershell
cd D:\soft\openclaw\repo

$env:OPENCLAW_CONFIG_DIR = 'D:/soft/openclaw/config'
$env:OPENCLAW_WORKSPACE_DIR = 'D:/soft/openclaw/workspace'
$env:OPENCLAW_AUTH_PROFILE_SECRET_DIR = 'D:/soft/openclaw/config/auth-secrets'

docker compose up -d openclaw-gateway

# 验证（约 20–30 秒后）
curl http://127.0.0.1:18789/healthz
```

本地 Token（与 `openclaw.json` / `.env` 一致，示例）：`openclaw123`。  
前端通过 Vite 代理 `/openclaw` → `127.0.0.1:18789` 并自动带 `Authorization`（见 `日报前端/vite.config.ts`）。

---

### 4.5 ribao 后端（9090）

**方式 A：已打包 JAR（日常最快）**

```powershell
cd D:\Java\ribao\bisp-sv
& "C:\Program Files\Java\jre1.8.0_311\bin\java.exe" -Dfile.encoding=UTF-8 -jar target\gzrb-sv.jar
```

**方式 B：Maven 直接跑（改 Java 代码后）**

```powershell
cd D:\Java\ribao\bisp-sv
mvn spring-boot:run -Pdev -DskipTests
```

**方式 C：改代码后重新打包再启动**

```powershell
cd D:\Java\ribao\bisp-sv
# 如有 BispDemo 残留 mapper 导致打包失败，先删除对应 xml
D:\Java\apache-maven-3.6.3\bin\mvn.cmd package -Pdev -DskipTests
# 停掉旧 Java 进程后再启动 JAR
```

验证：

```powershell
curl -s -o NUL -w "%{http_code}" http://127.0.0.1:9090/
# 未登录时常见 403，表示服务已监听
```

---

### 4.6 ribao 前端（8888）

```powershell
cd D:\Java\ribao\日报前端
npm run dev
```

浏览器打开：**http://localhost:8888**

- 业务接口：`VITE_API_URL=http://localhost:9090/`（`.env.development`）
- OpenClaw 助手：依赖 4.3 + 4.4 已启动

---

### 4.7 Prompt Optimizer（可选，Cursor 提示词）

```powershell
docker start prompt-optimizer
# 或首次：docker run ... 见 Cursor Skill「prompt-optimizer」

# 验证
curl -s -o NUL -w "%{http_code}" http://localhost:8081
```

浏览器：**http://localhost:8081**（Web 优化界面）  
Cursor MCP：**http://localhost:3000/mcp**（需本地启动 `Prompt Optimizer MCP.bat`，勿用 Docker 内 8081/mcp）。

---

## 5. 一键启动脚本

| 脚本 | 范围 | 说明 |
|------|------|------|
| `scripts\start-dev.ps1` | Redis + 后端 JAR + 前端 | 需已有 `gzrb-sv.jar`，**不**含 MySQL / AI |
| `scripts\start-local.ps1` | MySQL 检查 + Redis + mvn 后端 + 前端 | 适合 IDEA/Maven 联调 |
| `scripts\start-all.ps1` | 全流程（含 Ollama、OpenClaw） | 见下文，可跳过 AI |

```powershell
cd D:\Java\ribao

# 仅 ribao 业务（MySQL 需已运行）
.\scripts\start-dev.ps1

# 含 AI 栈（按顺序检查并启动）
.\scripts\start-all.ps1

# 跳过 OpenClaw / Ollama
.\scripts\start-all.ps1 -SkipAI
```

---

## 6. 启动后自检清单

| 检查项 | 命令或操作 | 期望 |
|--------|------------|------|
| MySQL | `mysql -uroot -p123456 -e "USE bisp_job_daily; SHOW TABLES;"` | 有表 |
| Redis | `docker exec ribao-redis redis-cli -a 123456 ping` | `PONG` |
| 后端 | 浏览器 / `curl http://127.0.0.1:9090/` | 有响应（如 403） |
| 前端 | http://localhost:8888 | 登录页 |
| 登录 | `zhangwei` / `123456` | 进入首页 |
| Ollama | `curl http://127.0.0.1:11434/api/tags` | 含 `qwen2.5:1.5b` |
| OpenClaw | `curl http://127.0.0.1:18789/healthz` | `live` |
| 助手 | 登录后点右下角「助手」发消息 | 有回复 |

---

## 7. 停止服务

```powershell
# 前端 / 后端：关闭对应终端，或任务管理器结束 node.exe / java.exe

# Redis
cd D:\Java\ribao
docker compose down

# Ollama / OpenClaw / prompt-optimizer
docker stop ollama
cd D:\soft\openclaw\repo; docker compose stop openclaw-gateway
docker stop prompt-optimizer
```

---

## 8. 常见问题

### 后端启动失败 / 端口占用

```powershell
Get-NetTCPConnection -LocalPort 9090 | Select-Object OwningProcess
Stop-Process -Id <PID> -Force
```

### 打包失败 `BispDemoCustomerDao.xml`

删除 `bisp-sv\target\classes\mapper\master\BispDemoCustomerDao.xml` 后重新 `mvn package -Pdev -DskipTests`。

### 人员列表 / 岗位管理为空

确认已用**新 JAR** 并重新登录；数据库执行 `fix_zhangwei_hierarchy.sql`。部门字段在后端按 `department_position_info.post` 过滤。

### 助手连接失败

1. `docker ps` 确认 `ollama`、`openclaw-gateway` 为 Up  
2. `curl http://127.0.0.1:18789/healthz`  
3. 确认 `openclaw.json` 已启用 `chatCompletions`  
4. 重启前端 dev（使 `/openclaw` 代理生效）

### 修改 Java 后接口不生效

必须 **重新打包并重启** `gzrb-sv.jar`（或重启 `spring-boot:run` 进程），仅刷新浏览器不够。

### vite 中 `/api` 代理

`vite.config.ts` 将 `/api` 代理到 `11434`（Ollama），**业务 REST 不走该代理**，而是直连 `VITE_API_URL`（9090）。勿与 OpenClaw 的 `/openclaw` 混淆。

---

## 9. 相关文档

- [DEV.md](./DEV.md) — 日报开发速查、目录结构  
- [ARCHITECTURE.md](./ARCHITECTURE.md) — 模块与页面说明  
- Cursor Skill：`prompt-optimizer`、`karpathy-guidelines`  

---

## 10. 最小 vs 完整启动对照

| 场景 | 需要启动 |
|------|----------|
| 只改前端样式 | 前端 8888 + 后端 9090 + MySQL + Redis |
| 改后端接口 | MySQL + Redis + 后端（重打包）+ 前端 |
| 使用 OpenClaw 助手 | 上表全部 + Ollama + OpenClaw |
| Cursor 优化提示词 | 额外 Prompt Optimizer 8081 |
