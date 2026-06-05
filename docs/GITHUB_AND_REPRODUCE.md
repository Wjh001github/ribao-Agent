# 上传 GitHub · 他人复现 · 外网演示

本文说明如何把 **ribao** 放到 GitHub、让别人在**自己的电脑**上跑起来，以及如何让外人**临时访问你本机**上的演示环境。

> **说明**：GitHub 只托管**代码**，不会自动运行你的项目。别人 clone 后仍需按下面步骤在本机或服务器部署。  
> OpenClaw 安装目录默认在仓库**外**（如 `D:\soft\openclaw`），需单独安装，见 [openclaw/SETUP_FOR_CONTRIBUTORS.md](openclaw/SETUP_FOR_CONTRIBUTORS.md)。

---

## 一、上传前检查（必做）

### 1. 不要提交的内容

- 真实 **DeepSeek API Key**（`bisp-sv/.../application.properties` 里 `deepseek.api.key` 保持空，用环境变量覆盖）
- 生产库密码、`application-local.properties`
- `node_modules/`、`target/`、`.env.local`

根目录已提供 `.gitignore`，上传前执行：

```powershell
cd D:\Java\ribao
git status
# 确认没有 application-local.properties、*.env.local 等
```

### 2. 模型与效果说明（写给 Star 你的人）

| 能力 | 是否强依赖模型 | 说明 |
|------|----------------|------|
| 出差 preview / 重叠请假覆盖 | **弱依赖** | 后端规则解析，Ollama 可换 `qwen2.5:3b` 等 |
| 通告口语成稿 | **弱依赖** | 前端规则 + 后端 API，不强制 OpenClaw |
| 通用闲聊 / ribao_action JSON | **依赖** | 建议 `qwen2.5:3b` 及以上，与作者配置一致更稳 |
| DeepSeek 日报情感 | **可选** | 不配 Key 不影响主流程 |

在 README 里写清：**「助手增强能力建议 Ollama + OpenClaw；核心业务不装 AI 也能用。」**

---

## 二、上传到 GitHub（第一次）

### 步骤 1：解决 Git 目录权限（仅 Windows 偶发）

若 `git status` 报 `dubious ownership`，在**你自己的终端**执行一次（路径改成你的仓库目录）：

```powershell
git config --global --add safe.directory D:/Java/ribao
```

### 步骤 2：在 GitHub 网页新建仓库

1. 打开 https://github.com/new  
2. 仓库名示例：`ribao` 或 `ribao-daily-openclaw`  
3. **不要**勾选「Add README」（本地已有）  
4. 创建后记下地址，例如 `https://github.com/你的用户名/ribao.git`

### 步骤 3：本地提交并推送

```powershell
cd D:\Java\ribao

# 若尚未初始化
git init
git branch -M main

git add .
git status   # 再看一眼，无密钥、无 target/node_modules

git commit -m "feat: ribao 日报系统与 OpenClaw 助手集成"

git remote add origin https://github.com/你的用户名/ribao.git
git push -u origin main
```

使用 SSH：

```powershell
git remote add origin git@github.com:你的用户名/ribao.git
git push -u origin main
```

### 步骤 4：后续更新

```powershell
git add .
git commit -m "docs: 更新复现说明"
git push
```

---

## 三、他人如何复现（推荐顺序）

### 环境要求

| 软件 | 用途 |
|------|------|
| Docker Desktop | Redis、ribao 前后端容器 |
| MySQL 8 | 业务库 `bisp_job_daily` |
| JDK 8 + Maven | 可选，本地改后端时用 |
| Node 18+ | 可选，本地改前端时用 |
| Ollama | 本地模型（Docker 或本机） |
| OpenClaw | Gateway 18789（**单独安装**） |

### A. 只跑业务（5～10 分钟）

```powershell
git clone https://github.com/你的用户名/ribao.git
cd ribao

# MySQL 建库
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS bisp_job_daily DEFAULT CHARSET utf8mb4;"
mysql -uroot -p bisp_job_daily < scripts/bisp_job_daily_init.sql

docker compose up -d --build
# 浏览器 http://localhost:8888  zhangwei / 123456
```

详细排错见 [STARTUP.md](STARTUP.md)。

### B. 加上 OpenClaw + Ollama（助手完整体验）

```powershell
# 1. Ollama
docker run -d --name ollama -p 11434:11434 ollama/ollama
docker exec -it ollama ollama pull qwen2.5:3b

# 2. 按 docs/openclaw/SETUP_FOR_CONTRIBUTORS.md 安装 OpenClaw

# 3. 前端 Token 与 OpenClaw 一致
# 复制 日报前端/.env.example → .env.development
# VITE_OPENCLAW_TOKEN 与 openclaw.json 中 gateway token 相同

# 4. ribao 栈已启动后，验证
curl http://127.0.0.1:18789/healthz
```

**验证助手**

1. 登录 `zhangwei`  
2. 右下角 OpenClaw →「明天去杭州出差 3 天」→ 核对 → **确认办理出差**  
3. 「我要发一个通知：……」→ **确认发布通告**

### C. 可选 DeepSeek

编辑 `bisp-sv/src/main/resources/dev/application.properties` 或环境变量：

```properties
deepseek.api.key=你的Key
deepseek.base.url=https://api.deepseek.com
```

不配则日报页情感分析不可用，其余正常。

### D. 模型不一致时怎么尽量接近作者效果

1. OpenClaw `openclaw.json` 默认模型设为 `qwen2.5:3b`，`num_predict` ≥ 1024  
2. 工作区 `SOUL.md` / `AGENTS.md` 与仓库内 `日报前端/src/utils/openclawRibaoActions.ts` 中 `RIBAO_OPENCLAW_SYSTEM_PROMPT` 保持一致  
3. 出差、通告优先走**后端 preview**（已实现），少依赖模型 JSON  
4. Hook 环境变量 `RIBAO_API_URL=http://host.docker.internal:9090`（Windows Docker Desktop）

---

## 四、让别人「在线」访问你本机项目

GitHub **不能**托管运行中的网站。可选方案如下。

### 方案对比

| 方案 | 适用 | 优点 | 缺点 |
|------|------|------|------|
| **内网穿透**（推荐演示） | 临时给同事/面试官看 | 快，改本机即可 | 电脑要开着，免费隧道不稳定 |
| **云服务器部署** | 长期公网访问 | 稳定 | 要买机器，要配 MySQL/域名/HTTPS |
| **GitHub Pages** | 仅静态页 | 免费 | **不能**跑 Spring Boot + MySQL |
| **录屏 / 演示视频** | 答辩、简历 | 零运维 | 不能交互 |

### 方案 1：Cloudflare Tunnel（免费，较稳）

1. 安装 [cloudflared](https://developers.cloudflare.com/cloudflare-one/connections/connect-apps/install-and-setup/installation/)  
2. 本机已能打开 `http://localhost:8888`  
3. 暴露前端（示例）：

```powershell
cloudflared tunnel --url http://localhost:8888
```

终端会给出 `https://xxx.trycloudflare.com`，发给对方即可。**注意**：后端 API 仍是 `localhost:9090`，对方浏览器会跨域失败，需二选一：

- 同时隧道 **8888 和 9090**，并把前端 `VITE_API_URL` 改成隧道后的 9090 地址后**重新 build 前端**；或  
- 用 **一台云服务器** 完整部署（方案 2）。

适合：**只演示前端 UI**；完整助手 + API 建议云服务器。

### 方案 2：ngrok（简单临时）

```powershell
ngrok http 8888
```

同样存在 **API 地址** 问题，需 ngrok 第二个隧道指 9090 并改前端环境变量。

### 方案 3：云服务器完整部署（推荐「别人长期在线用」）

1. 购买轻量云（2核4G+），安装 Docker、MySQL  
2. `git clone` 你的仓库  
3. 修改 `docker-compose.yml` 中数据库指向云 MySQL  
4. `docker compose up -d --build`  
5. 安全组放行 8888、9090（或 Nginx 反代 80/443）  
6. OpenClaw/Ollama 可装在同一台机，或助手仅走后端 preview（不装 AI）

### 方案 4：仅分享代码 + 本地复现文档

面试 / 学习场景最常见：README + 本文件 + 默认账号，对方自己 `docker compose up`。

---

## 五、仓库建议结构（已具备）

```
ribao/
├── README.md                 # 入口
├── docker-compose.yml
├── docs/
│   ├── STARTUP.md
│   ├── GITHUB_AND_REPRODUCE.md  # 本文件
│   └── openclaw/
├── 日报前端/
├── bisp-sv/
└── scripts/                  # 建库 SQL
```

---

## 六、常见问题

| 现象 | 处理 |
|------|------|
| `git push` 被拒 | 检查 remote URL、GitHub 登录、`git pull --rebase` 后再 push |
| 助手 500 / Failed to fetch | OpenClaw 未启动；看 `docker logs ribao-frontend` 是否连不上 18789 |
| 别人模型效果差 | 换 `qwen2.5:3b`；出差/通告用确认按钮，不依赖模型一次办妥 |
| 外网打开页面但登录失败 | 前端 API 仍指向 localhost，需改 `VITE_API_URL` 或云部署 |

---

## 七、给 Fork 者的最小检查清单

- [ ] MySQL 已导入 `scripts/bisp_job_daily_init.sql`  
- [ ] `docker compose ps` 三个服务 healthy / running  
- [ ] `http://localhost:8888` 能登录  
- [ ] （可选）Ollama `11434` + OpenClaw `18789` healthz 通过  
- [ ] （可选）`deepseek.api.key` 仅本地配置，不提交 Git  
