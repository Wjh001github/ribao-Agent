# ribao-Agent

> 企业日报 OA + OpenClaw 对话助手：口语办理出差/发通告，后端 Preview 与人机确认后落库，弱依赖具体大模型。

Vue3 + Spring Boot 实现的日报、请假、报销、通告管理系统；集成 **OpenClaw + Ollama**（可选 DeepSeek API），支持出差申报、通告发布等智能办公场景。

## 功能

| 模块 | 说明 |
|------|------|
| 日报 | 填报、审批、统计看板 |
| 请假 / 报销 | 申请、审批、历史记录 |
| 通告 | 发布、未读红点、已读标记 |
| **AI 助手** | 口语出差 Preview、通告自动成稿、确认后写入业务库 |
| DeepSeek（可选） | 日报情感分析，需自行配置 API Key |

## 安装与使用

### 环境

- Docker Desktop、MySQL 8、（可选）Ollama + OpenClaw Gateway

### 1. 克隆

```bash
git clone https://github.com/Wjh001github/ribao-Agent.git
cd ribao-Agent
```

### 2. 初始化数据库

```bash
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS bisp_job_daily DEFAULT CHARSET utf8mb4;"
mysql -uroot -p bisp_job_daily < scripts/bisp_job_daily_init.sql
```

### 3. 启动（Docker）

```bash
docker compose up -d --build
```

浏览器打开 **http://localhost:8888**，测试账号 `zhangwei` / `123456`。

### 4. 启用 OpenClaw 助手（可选）

1. 安装 [Ollama](https://ollama.com) 并拉取 `qwen2.5:3b`
2. 安装 OpenClaw Gateway（端口 `18789`）
3. 复制 `日报前端/.env.example` 为 `.env.development`，Token 与 OpenClaw 配置一致

详见 [docs/openclaw/SETUP_FOR_CONTRIBUTORS.md](docs/openclaw/SETUP_FOR_CONTRIBUTORS.md)。

## 文档

| 文档 | 内容 |
|------|------|
| [docs/STARTUP.md](docs/STARTUP.md) | 启动顺序与排错 |
| [docs/GITHUB_AND_REPRODUCE.md](docs/GITHUB_AND_REPRODUCE.md) | Fork 复现与外网演示 |
| [docs/OPENCLAW_RIBAO_AGENT.md](docs/OPENCLAW_RIBAO_AGENT.md) | 助手协议与 Hook |

## 技术栈

Spring Boot · MyBatis-Plus · Sa-Token · MySQL · Redis · Vue3 · Vite · OpenClaw · Ollama

## License

学习 / 演示用途；请勿将生产密钥与客户敏感信息提交到仓库。
