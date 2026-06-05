# OpenClaw + Ollama 配置（Fork 者必读）

OpenClaw **不在 ribao 仓库内**，需在本机单独安装。ribao 通过 HTTP 调用 OpenClaw Gateway 的 `chat/completions`，并可选启用 Hook 调 ribao 后端 `publishByAssistant`。

## 1. 端口约定

| 服务 | 端口 |
|------|------|
| Ollama | 11434 |
| OpenClaw Gateway | 18789 |
| ribao 后端 | 9090 |
| ribao 前端 | 8888 |

## 2. 安装 Ollama

```bash
docker run -d --name ollama -p 11434:11434 -v ollama:/root/.ollama ollama/ollama
docker exec -it ollama ollama pull qwen2.5:3b
```

作者环境曾用 `qwen2.5:1.5b`，Fork 者建议 **3b** 以提高 `ribao_action` JSON 完整率。

## 3. 安装 OpenClaw

按官方文档安装 Gateway（Docker 或本机）。`openclaw.json` 至少满足：

```json
{
  "gateway": {
    "http": {
      "endpoints": {
        "chatCompletions": { "enabled": true }
      }
    },
    "auth": {
      "token": "openclaw123"
    }
  },
  "models": {
    "default": "qwen2.5:3b"
  }
}
```

字段名以你安装的 OpenClaw 版本为准，核心是 **启用 chatCompletions** 与 **Token 一致**。

## 4. 与 ribao 前端对齐

复制仓库内示例环境变量：

```bash
cd 日报前端
cp .env.example .env.development
```

确保：

```env
VITE_OPENCLAW_PROXY=http://127.0.0.1:18789
VITE_OPENCLAW_TOKEN=openclaw123
```

Docker 跑前端时用 `.env.docker.example`，代理地址为 `http://host.docker.internal:18789`。

## 5. 系统提示词（与作者效果一致）

将 ribao 仓库中以下文件的 `RIBAO_OPENCLAW_SYSTEM_PROMPT` 同步到 OpenClaw 工作区 `SOUL.md` 或 Agent 说明：

`日报前端/src/utils/openclawRibaoActions.ts`

要点：

- 未确认前禁止声称已提交  
- 出差/通告输出 `ribao_action` JSON 块  
- 仅可为当前登录用户本人办理出差  

## 6. Hook 发布通告（可选，OpenClaw 控制台路径）

若你从 **OpenClaw 网页**（18789）发通告而非 ribao 右下角：

1. 工作区挂载 Hook `ribao-notice-publish`（作者机器在 `openclaw/workspace/hooks/`，需自行从作者文档或二次开发复制）  
2. Hook 环境变量 `RIBAO_API_URL=http://host.docker.internal:9090`  
3. 请求头 `X-Ribao-Assistant-Key` 与后端 `ribao.assistant.api-key` 一致（默认 `ribao-assistant-local-key`）  
4. 重建 ribao backend 使 `/notifications/publishByAssistant` 可用  

**仅 ribao 右下角助手** 时，可跳过 Hook，走前端 JWT + `addNotice`。

## 7. 不装 OpenClaw 时仍可用什么

| 功能 | 无 OpenClaw |
|------|-------------|
| 日报 / 请假 / 报销 / 通告页面 | ✅ |
| 口语出差 preview + 确认办理 | ✅（后端） |
| 口语通告成稿 + 确认发布 | ✅（前端规则） |
| 通用 AI 闲聊 | ❌ |

## 8. DeepSeek 与 Ollama 关系

- **Ollama**：给 OpenClaw Gateway 提供本地推理（qwen 等）  
- **DeepSeek**：ribao 后端 `DeepSeekAPi` 可选接口，用于日报情感分析，走云端 API，与 Ollama **独立**  

二者可只配其一，也可同时配置。
