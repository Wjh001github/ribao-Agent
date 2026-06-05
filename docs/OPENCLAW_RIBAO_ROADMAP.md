# OpenClaw × ribao 通告助手 — 思路与分步实施

## 1. 前提与两种入口（必读）

| 入口 | 路径 | 能否自动写入通告库 |
|------|------|-------------------|
| **ribao 右下角助手** | 前端 → `/openclaw` 代理 → Gateway → Ollama | **能**（`ribao_action` + 前端确认框 + JWT API） |
| **OpenClaw 控制台网页** | `http://localhost:18789` + Hook | **能**（两轮对话 + `ribao_action` + Hook 调 `publishByAssistant`） |

**结论：**两条路径均已支持；OpenClaw 网页依赖 Hook 在用户说「确认发布」后自动入库（模型仍为 **qwen2.5:1.5b**）。

本地 Ollama 模型 `supportsTools: false`，不要指望 OpenClaw 内置 Skill 自动点 ribao 界面；用 **结构化 JSON 块** 更可行。

---

## 2. 总体架构（当前 MVP）

```
你 → ribao 助手 → OpenClaw(chat/completions) → Ollama
                      ↓ 回复含 ```ribao_action```
                 前端解析 → 你点确认 → POST /notifications/addNotice
                      ↓
                 通告管理列表 + 「新消息」弹窗
```

已实现代码见 `docs/OPENCLAW_RIBAO_AGENT.md`。

---

## 3. 可行性分级

| 阶段 | 内容 | 可行性 | 工作量 |
|------|------|--------|--------|
| **P0** | 对话 → 确认 → 发通告 → 开新消息 | 已完成 | — |
| **P1** | 提高 JSON/中文质量（模型、提示词、SOUL/AGENTS） | 高 | 0.5 天 |
| **P2** | 未读/新消息角标与 `read` 字段一致 | 中 | 需后端字段 |
| **P3** | 邮件通知（himalaya / SMTP） | 中 | 1–2 天 |
| **P4** | OpenClaw 网页也直接调 ribao API | 中 | 需 Gateway Tool + 服务账号 Token |
| **P5** | 报销/请假等更多 `ribao_action` | 高（复制协议） | 按模块 |

---

## 4. 推荐执行步骤（按顺序）

### 步骤 1：打通运行环境 → 验证：助手能回复

```powershell
docker start ollama
docker ps --filter name=openclaw-gateway
cd D:\Java\ribao
docker compose up -d
```

- 验证：`http://localhost:8888` 可开；`docker logs ribao-frontend` 无 `ECONNREFUSED 127.0.0.1:18789`
- 验证：`http://localhost:18789` OpenClaw 控制台可聊天

### 步骤 2：拉取/切换模型 → 验证：JSON 块完整

```powershell
docker exec -it ollama ollama pull qwen2.5:3b
```

已在 `D:\soft\openclaw\config\openclaw.json` 将默认模型改为 **qwen2.5:3b**，`num_predict` 提到 **1024**（避免 `ribao_action` 被截断）。

重启 Gateway 使配置生效：

```powershell
cd D:\soft\openclaw\repo
docker compose restart openclaw-gateway
```

### 步骤 3：对齐 OpenClaw 工作区提示词 → 验证：两入口话术一致

已更新：

- `D:\soft\openclaw\workspace\AGENTS.md` — `ribao_action` 协议
- `D:\soft\openclaw\workspace\SOUL.md` — 确认后才输出 JSON

与 ribao 前端 `openclawRibaoActions.ts` 中 `RIBAO_OPENCLAW_SYSTEM_PROMPT` 保持一致。

### 步骤 4：精简 OpenClaw Skills（可选但推荐）

在 `openclaw.json` → `skills.entries` 中，与 ribao 通告无关的技能建议 **enabled: false**，减少 bootstrap 噪音，例如：

- `coding-agent`、`clawhub`、`blogwatcher`、`1password`、`apple-reminders`

保留（若你要邮件）：`himalaya`。

**验证：** OpenClaw 新会话里 agent 不再提无关工具。

### 步骤 5：在 ribao 走通发布 → 验证：新消息弹窗

1. 用 **zhangwei** 登录（有通告管理权限）
2. 右下角助手：

   > 发一条系统公告：标题「测试助手通告」，内容「这是一条测试」，类别系统公告。

3. 再说：**确认发布**
4. 应出现确认框 → 发布后跳转 **通告管理** 并打开 **新消息**

**失败对照：**

| 现象 | 原因 | 处理 |
|------|------|------|
| 无确认框 | 模型未输出 `ribao_action` | 换 3b 模型；重申「确认发布」 |
| 发布 403 | 无管理权限 | 换 zhangwei 或 xiongzl |
| 助手 500 | 代理未指向宿主机 OpenClaw | 重建 `ribao-frontend` |

### 步骤 6：P2 新消息角标（后续）

当前 `notifications.vue` 用 `n.read` 统计未读，库表未必有该字段。要「真·未读」需：

1. 表 `notifications` 增加 `read` 或独立已读表
2. 发布时默认未读
3. 打开「新消息」时批量标已读

### 步骤 7：P3 邮件（后续）

1. 后端 `POST /notifications/sendMail`
2. `ribao_action` 增加 `"action":"send_email"`
3. OpenClaw 启用 `himalaya` 技能 + 你邮箱配置

### 步骤 8：P4 OpenClaw 网页直连 ribao（可选）

为 Gateway 增加 HTTP Tool（带固定服务 Token），由 OpenClaw 调 `addNotice`。复杂度高，仅当你坚持「只在 18789 网页操作」时再做。

---

## 5. 技能 / 配置清单（你要的「配准」）

| 配置项 | 位置 | 建议 |
|--------|------|------|
| Gateway Token | `openclaw.json` → `gateway.auth.token` | 与 `日报前端/.env.docker` 的 `VITE_OPENCLAW_TOKEN` 一致（当前 `openclaw123`） |
| chatCompletions | `gateway.http.endpoints.chatCompletions.enabled` | `true` |
| Ollama 地址 | `models.providers.ollama.baseUrl` | Docker 内用 `host.docker.internal:11434` |
| 默认模型 | `agents.defaults.model.primary` | `ollama/qwen2.5:3b` |
| 人格/流程 | `workspace/SOUL.md` + `AGENTS.md` | 已写 ribao 通告协议 |
| ribao 系统提示 | `openclawRibaoActions.ts` | 每次助手请求注入 |
| 无关 Skills | `skills.entries.*.enabled` | 关掉与通告无关项 |
| 前端代理 | `vite.config.ts` + `.env.docker` | `host.docker.internal:18789` |

---

## 6. 成功标准（可自测）

- [ ] ribao 助手 2 轮对话内能弹出「确认发布通告」
- [ ] 确认后通告列表出现新记录
- [ ] 自动打开「新消息」对话框
- [ ] OpenClaw 控制台对话风格与 ribao 一致（同一套 AGENTS/SOUL）
- [ ] `docker logs ribao-frontend` 无 OpenClaw 连接错误

---

## 7. 更简单替代方案（若 3b 仍不稳定）

不增加 OpenClaw Skill，改为：

- **方案 A（现状）**：ribao 助手 + `ribao_action` + 人工确认（推荐）
- **方案 B**：助手只生成文稿，你在「+ 发布通告」粘贴（零模型 JSON 依赖）
- **方案 C**：用 DeepSeek API 作 fallback（`openclaw.json` 已配 `deepseek/deepseek-v4-flash`）专门处理发布对话
