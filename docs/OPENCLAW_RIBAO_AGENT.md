# OpenClaw + Ollama × ribao 通告助手

## 已实现的 MVP 流程

```mermaid
sequenceDiagram
  participant U as 用户
  participant FE as 日报前端助手
  participant OC as OpenClaw:18789
  participant OL as Ollama
  participant API as bisp-sv:9090

  U->>FE: 口述要发的通告
  FE->>OC: chat/completions + system 提示词
  OC->>OL: 推理
  OL-->>OC: 文稿 + ribao_action JSON
  OC-->>FE: 回复
  FE->>U: 展示摘要并确认
  U->>FE: 确认发布
  FE->>API: POST /notifications/addNotice
  FE->>FE: 跳转通告管理并打开「新消息」
```

前端实现位置：

- 系统提示词与 JSON 解析：`日报前端/src/utils/openclawRibaoActions.ts`
- 对话与确认发布：`日报前端/src/composables/useOpenClawChat.ts`
- 新消息弹窗：`notifications.vue` 监听 `ribaoOpenNewNotifications`

## 路径 A：ribao 右下角助手

1. 宿主机启动 **Ollama**（`11434`）与 **OpenClaw Gateway**（`18789`）。
2. Docker 启动 ribao 栈后，助手代理指向 `host.docker.internal:18789`（见 `.env.docker`）。
3. 使用有通告管理权限的账号登录（如 `zhangwei`）。
4. 在右下角助手输入通告内容 → 助手追问并总结 → 你回复 **「确认发布」** → 点弹窗 **发布到通告管理**。

## 路径 B：OpenClaw 控制台网页（18789）

1. 启用 Hook（首次）：

   ```powershell
   cd D:\soft\openclaw\repo
   docker compose restart openclaw-gateway
   openclaw hooks enable ribao-notice-publish
   ```

2. 确认 `workspace/hooks/ribao-notice-publish` 已挂载进容器，且 `openclaw.json` 中 `hooks.internal.entries.ribao-notice-publish` 为 enabled。

3. 重建 ribao 后端使 `publishByAssistant` 生效：

   ```powershell
   cd D:\Java\ribao
   docker compose up -d --build backend
   ```

4. 在 OpenClaw 控制台选择 Agent **`ribao-notice`**（模型 **qwen2.5:3b**），**新开对话**：
   - 第一轮：按结构化字段描述通告 → 助手给出草稿并问是否确认
   - 第二轮：回复 **「确认发布」** → 助手输出 `ribao_action` 或「已提交」文案 → Hook 调 `publishByAssistant` 入库

5. 在 ribao 打开 **通告管理 → 新消息** 查看未读；点详情后标为已读，红点数字会更新。

**未读/已读**：表 `notification_read_status`；接口 `GET /notifications/getAllNotifications` 返回 `{ list, unreadCount }`；`POST /notifications/markAsRead`。

## OpenClaw 侧建议配置（增强小模型稳定性）

在 OpenClaw 工作区 `SOUL.md` 或 Agent 说明中粘贴与 `RIBAO_OPENCLAW_SYSTEM_PROMPT` 相同的要求（见 `openclawRibaoActions.ts`），并指定模型 `qwen2.5:1.5b` 或更大参数模型以提高 JSON 合规率。

`openclaw.json` 需启用 `chatCompletions`，且 Gateway Token 与前端 `VITE_OPENCLAW_TOKEN` 一致。

完整分阶段路线图见 **`docs/OPENCLAW_RIBAO_ROADMAP.md`**。

## 后续扩展（未实现）

| 能力 | 建议做法 |
|------|----------|
| 邮件通知 | 后端新增 `/notifications/sendMail`，助手 `ribao_action` 增加 `send_email` |
| 草稿/定时发布 | 扩展 `draft.status` 与定时任务 |
| 更多 Skill | 为报销、请假等复制 `ribao_action` 协议 |

## 故障排查

| 现象 | 处理 |
|------|------|
| 助手说「已提交」但库无记录 | 查 Gateway：`docker logs repo-openclaw-gateway-1 2>&1 \| findstr ribao-notice`。若见 `ENOENT ... D:\soft\openclaw\workspace/.ribao-confirm.flag`，说明 Hook 用了 Windows 路径（已修复：映射到 `/home/node/.openclaw/workspace`）。重建 Gateway 并 **新对话** 重试。 |
| 助手 500 | `docker logs ribao-frontend`，确认非 `ECONNREFUSED 127.0.0.1:18789` |
| 无确认框 | 模型未输出 `ribao_action`；ribao 助手有结构化口述兜底；OpenClaw 用 **ribao-notice** agent |
| 发布失败 | 检查 9090、`X-Ribao-Assistant-Key`、Hook 环境 `RIBAO_API_URL=http://host.docker.internal:9090` |
| 红点数不对 | 仅统计 **已发布** 且当前用户未读；刷新通告管理页 |
