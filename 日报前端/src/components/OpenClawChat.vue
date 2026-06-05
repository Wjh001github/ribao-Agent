<template>
	<div class="oc-chat">
		<button v-if="!open" type="button" class="oc-fab" aria-label="打开助手" @click="open = true">
			<span class="oc-fab-icon">🦞</span>
			<span class="oc-fab-label">助手</span>
		</button>

		<transition name="oc-slide">
			<div
				v-if="open"
				class="oc-panel"
				:class="{ 'oc-panel--moving': dragging || resizing }"
				:style="panelStyle"
			>
				<div class="oc-resize oc-resize--n" @mousedown="onResizeStart('n', $event)" />
				<div class="oc-resize oc-resize--w" @mousedown="onResizeStart('w', $event)" />
				<div class="oc-resize oc-resize--se" @mousedown="onResizeStart('se', $event)" />

				<header class="oc-header" @mousedown="onDragStart">
					<button type="button" class="oc-icon-btn oc-no-drag" aria-label="历史" @click="showHistory = !showHistory">☰</button>
					<div class="oc-header-text oc-no-drag">
						<h3 class="oc-title">OpenClaw</h3>
						<p class="oc-sub">{{ activeSession?.title ?? '助手' }}</p>
					</div>
					<nav class="oc-tabs oc-no-drag">
						<button type="button" :class="{ active: activeTab === 'chat' }" @click="activeTab = 'chat'">对话</button>
						<button type="button" :class="{ active: activeTab === 'usage' }" @click="activeTab = 'usage'">使用情况</button>
					</nav>
					<button type="button" class="oc-close oc-no-drag" aria-label="关闭" @click="open = false">×</button>
				</header>

				<div class="oc-body">
					<aside v-show="showHistory && activeTab === 'chat'" class="oc-history">
						<div class="oc-history-head">
							<span>对话历史</span>
							<button type="button" class="oc-link" @click="createSession">+ 新建</button>
						</div>
						<ul class="oc-history-list">
							<li
								v-for="s in sessions"
								:key="s.id"
								:class="{ active: s.id === activeId }"
								@click="selectSession(s.id)"
							>
								<span class="oc-history-title">{{ s.title }}</span>
								<span class="oc-history-meta">{{ formatTime(s.updatedAt) }}</span>
								<button
									type="button"
									class="oc-history-del"
									title="删除"
									@click.stop="removeSession(s.id)"
								>
									×
								</button>
							</li>
						</ul>
					</aside>

					<main class="oc-main">
						<div v-if="activeTab === 'usage'" class="oc-usage">
							<div class="oc-usage-card oc-usage-card--total">
								<h4>全部对话累计</h4>
								<dl>
									<div><dt>请求次数</dt><dd>{{ globalUsage.requestCount }}</dd></div>
									<div><dt>输入 Token</dt><dd>{{ globalUsage.promptTokens.toLocaleString() }}</dd></div>
									<div><dt>输出 Token</dt><dd>{{ globalUsage.completionTokens.toLocaleString() }}</dd></div>
									<div><dt>合计 Token</dt><dd>{{ globalUsage.totalTokens.toLocaleString() }}</dd></div>
								</dl>
							</div>
							<div v-if="activeSession" class="oc-usage-card">
								<h4>当前对话 · {{ activeSession.title }}</h4>
								<dl>
									<div><dt>请求次数</dt><dd>{{ activeSession.usage.requestCount }}</dd></div>
									<div><dt>输入 Token</dt><dd>{{ activeSession.usage.promptTokens.toLocaleString() }}</dd></div>
									<div><dt>输出 Token</dt><dd>{{ activeSession.usage.completionTokens.toLocaleString() }}</dd></div>
									<div><dt>合计 Token</dt><dd>{{ activeSession.usage.totalTokens.toLocaleString() }}</dd></div>
								</dl>
							</div>
							<p class="oc-usage-hint">数据来自 OpenClaw 返回的 usage 字段，刷新页面后仍保留在本地。</p>
						</div>

						<template v-else>
							<div ref="listRef" class="oc-messages">
								<div v-if="messages.length === 0" class="oc-empty">
									<p>可切换左侧历史、上传文件，拖动标题栏移动窗口。</p>
								</div>
								<div
									v-for="(m, i) in messages"
									:key="i"
									class="oc-bubble-wrap"
									:class="m.role === 'user' ? 'oc-bubble-wrap--user' : 'oc-bubble-wrap--assistant'"
								>
									<div class="oc-bubble">
										<div v-if="m.attachments?.length" class="oc-attachments">
											<template v-for="(a, j) in m.attachments" :key="j">
												<img v-if="a.preview" :src="a.preview" :alt="a.name" class="oc-att-img" />
												<span v-else class="oc-att-file">📎 {{ a.name }}</span>
											</template>
										</div>
										<span v-if="m.content">{{ m.content }}</span>
									</div>
								</div>
								<div v-if="loading" class="oc-bubble-wrap oc-bubble-wrap--assistant">
									<div class="oc-bubble oc-bubble--typing">思考中…</div>
								</div>
							</div>

							<footer class="oc-footer">
								<div v-if="pendingFiles.length" class="oc-pending">
									<span v-for="(f, i) in pendingFiles" :key="i" class="oc-pending-chip">
										{{ f.name }}
										<button type="button" @click="removePendingFile(i)">×</button>
									</span>
								</div>
								<div class="oc-input-row">
									<label class="oc-upload oc-no-drag">
										<input type="file" multiple hidden accept="image/*,.txt,.md,.json,.csv,.log,.xml,.html,.vue,.ts,.js,.java" @change="onFileInput" />
										📎
									</label>
									<textarea
										v-model="input"
										class="oc-input"
										rows="2"
										placeholder="输入问题，Enter 发送，Shift+Enter 换行"
										:disabled="loading"
										@keydown.enter.exact.prevent="send"
									/>
								</div>
								<div v-if="tripReady || noticeReady" class="oc-confirm-bar">
									<p v-if="tripReplaceHint" class="oc-replace-hint">{{ tripReplaceHint }}</p>
									<button
										v-if="tripReady"
										type="button"
										class="oc-btn oc-btn--confirm"
										:disabled="loading"
										@click="confirmPendingTrip"
									>
										确认办理出差
									</button>
									<button
										v-if="noticeReady"
										type="button"
										class="oc-btn oc-btn--confirm"
										:disabled="loading"
										@click="confirmPendingNotice"
									>
										确认发布通告
									</button>
								</div>
								<div class="oc-actions">
									<button type="button" class="oc-btn oc-btn--ghost" :disabled="loading" @click="clearCurrent">清空</button>
									<button type="button" class="oc-btn oc-btn--send" :disabled="loading || (!input.trim() && !pendingFiles.length)" @click="send">
										{{ loading ? '…' : '发送' }}
									</button>
								</div>
							</footer>
						</template>
					</main>
				</div>
			</div>
		</transition>
	</div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useOpenClawChat, usePanelDragResize } from '/@/composables/useOpenClawChat';

const chat = useOpenClawChat();
const {
	open,
	activeTab,
	showHistory,
	input,
	loading,
	sessions,
	activeId,
	activeSession,
	messages,
	globalUsage,
	pendingFiles,
	panel,
	listRef,
	selectSession,
	createSession,
	removeSession,
	send,
	tripReady,
	tripReplaceHint,
	noticeReady,
	confirmPendingTrip,
	confirmPendingNotice,
	clearCurrent,
	onFilesSelected,
	removePendingFile,
	clampPanel,
} = chat;

const { dragging, resizing, onDragStart, onResizeStart } = usePanelDragResize(panel, clampPanel);

const panelStyle = computed(() => ({
	left: `${panel.value.left}px`,
	top: `${panel.value.top}px`,
	width: `${panel.value.width}px`,
	height: `${panel.value.height}px`,
}));

const formatTime = (ts: number) => {
	const d = new Date(ts);
	const pad = (n: number) => String(n).padStart(2, '0');
	return `${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`;
};

const onFileInput = (e: Event) => {
	const input = e.target as HTMLInputElement;
	onFilesSelected(input.files);
	input.value = '';
};
</script>

<style scoped lang="scss">
.oc-chat {
	--oc-grad: linear-gradient(135deg, #5e5ce6 0%, #bf5af2 40%, #ff375f 75%, #ff9f0a 100%);
	--oc-glass: rgba(255, 255, 255, 0.92);
	--oc-radius: 18px;
	--oc-shadow: 0 12px 40px rgba(94, 92, 230, 0.28);
	font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

.oc-fab {
	position: fixed;
	right: 20px;
	bottom: 24px;
	z-index: 2000;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 4px;
	padding: 12px 14px;
	border: none;
	border-radius: 20px;
	background: var(--oc-grad);
	color: #fff;
	box-shadow: var(--oc-shadow);
	cursor: pointer;
	transition: transform 0.2s ease;

	&:hover {
		transform: scale(1.04);
	}
}

.oc-fab-icon {
	font-size: 22px;
	line-height: 1;
}

.oc-fab-label {
	font-size: 12px;
	font-weight: 600;
}

.oc-panel {
	position: fixed;
	z-index: 2001;
	display: flex;
	flex-direction: column;
	border-radius: var(--oc-radius);
	background: var(--oc-glass);
	backdrop-filter: blur(20px);
	box-shadow: var(--oc-shadow);
	border: 1px solid rgba(255, 255, 255, 0.65);
	overflow: hidden;
	transition: box-shadow 0.2s ease;

	&--moving {
		transition: none;
		user-select: none;
	}
}

.oc-resize {
	position: absolute;
	z-index: 5;
	background: transparent;

	&--se {
		right: 0;
		bottom: 0;
		width: 18px;
		height: 18px;
		cursor: nwse-resize;
	}

	&--w {
		left: 0;
		top: 48px;
		bottom: 48px;
		width: 6px;
		cursor: ew-resize;
	}

	&--n {
		left: 48px;
		right: 48px;
		top: 0;
		height: 6px;
		cursor: ns-resize;
	}
}

.oc-header {
	display: grid;
	grid-template-columns: auto 1fr auto auto;
	align-items: center;
	gap: 8px;
	padding: 10px 12px;
	background: linear-gradient(160deg, #f0f4ff 0%, #fce7f3 50%, #e0f2fe 100%);
	border-bottom: 1px solid rgba(0, 0, 0, 0.06);
	cursor: grab;

	&:active {
		cursor: grabbing;
	}
}

.oc-icon-btn {
	width: 32px;
	height: 32px;
	border: none;
	border-radius: 8px;
	background: rgba(0, 0, 0, 0.06);
	font-size: 16px;
	cursor: pointer;
}

.oc-title {
	margin: 0;
	font-size: 15px;
	font-weight: 700;
	background: var(--oc-grad);
	-webkit-background-clip: text;
	background-clip: text;
	color: transparent;
}

.oc-sub {
	margin: 0;
	font-size: 11px;
	color: #636366;
	max-width: 140px;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.oc-tabs {
	display: flex;
	gap: 4px;

	button {
		padding: 4px 10px;
		border: none;
		border-radius: 8px;
		font-size: 12px;
		font-weight: 600;
		background: rgba(0, 0, 0, 0.06);
		color: #636366;
		cursor: pointer;

		&.active {
			background: var(--oc-grad);
			color: #fff;
		}
	}
}

.oc-close {
	width: 32px;
	height: 32px;
	border: none;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.06);
	font-size: 20px;
	cursor: pointer;
}

.oc-body {
	flex: 1;
	display: flex;
	min-height: 0;
}

.oc-history {
	width: 128px;
	flex-shrink: 0;
	border-right: 1px solid rgba(0, 0, 0, 0.06);
	background: rgba(255, 255, 255, 0.4);
	display: flex;
	flex-direction: column;
}

.oc-history-head {
	display: flex;
	justify-content: space-between;
	align-items: center;
	padding: 8px;
	font-size: 11px;
	font-weight: 600;
	color: #636366;
}

.oc-link {
	border: none;
	background: none;
	color: #5e5ce6;
	font-size: 11px;
	cursor: pointer;
}

.oc-history-list {
	list-style: none;
	margin: 0;
	padding: 4px;
	overflow-y: auto;
	flex: 1;

	li {
		position: relative;
		padding: 8px 24px 8px 8px;
		border-radius: 8px;
		cursor: pointer;
		margin-bottom: 4px;

		&:hover {
			background: rgba(94, 92, 230, 0.1);
		}

		&.active {
			background: linear-gradient(90deg, rgba(94, 92, 230, 0.2), rgba(191, 90, 242, 0.12));
		}
	}
}

.oc-history-title {
	display: block;
	font-size: 12px;
	font-weight: 600;
	color: #1c1c1e;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.oc-history-meta {
	font-size: 10px;
	color: #8e8e93;
}

.oc-history-del {
	position: absolute;
	right: 4px;
	top: 50%;
	transform: translateY(-50%);
	border: none;
	background: none;
	color: #8e8e93;
	font-size: 14px;
	cursor: pointer;
	opacity: 0;

	li:hover & {
		opacity: 1;
	}
}

.oc-main {
	flex: 1;
	display: flex;
	flex-direction: column;
	min-width: 0;
}

.oc-messages {
	flex: 1;
	overflow-y: auto;
	padding: 12px;
	display: flex;
	flex-direction: column;
	gap: 10px;
}

.oc-empty {
	text-align: center;
	color: #8e8e93;
	font-size: 13px;
	padding: 24px 8px;
}

.oc-bubble-wrap {
	display: flex;

	&--user {
		justify-content: flex-end;
	}

	&--assistant {
		justify-content: flex-start;
	}
}

.oc-bubble {
	max-width: 88%;
	padding: 10px 12px;
	border-radius: 16px;
	font-size: 14px;
	line-height: 1.45;
	white-space: pre-wrap;
	word-break: break-word;
}

.oc-bubble-wrap--user .oc-bubble {
	background: var(--oc-grad);
	color: #fff;
	border-bottom-right-radius: 4px;
}

.oc-bubble-wrap--assistant .oc-bubble {
	background: #f2f2f7;
	color: #1c1c1e;
	border-bottom-left-radius: 4px;
}

.oc-bubble--typing {
	color: #8e8e93;
	font-style: italic;
}

.oc-attachments {
	margin-bottom: 6px;
}

.oc-att-img {
	max-width: 160px;
	max-height: 120px;
	border-radius: 8px;
	display: block;
	margin-bottom: 4px;
}

.oc-att-file {
	font-size: 12px;
	opacity: 0.9;
}

.oc-footer {
	padding: 8px 10px 10px;
	border-top: 1px solid rgba(0, 0, 0, 0.06);
	background: rgba(255, 255, 255, 0.55);
}

.oc-pending {
	display: flex;
	flex-wrap: wrap;
	gap: 6px;
	margin-bottom: 6px;
}

.oc-pending-chip {
	font-size: 11px;
	padding: 2px 8px;
	border-radius: 8px;
	background: rgba(94, 92, 230, 0.12);
	color: #5e5ce6;

	button {
		border: none;
		background: none;
		margin-left: 4px;
		cursor: pointer;
	}
}

.oc-input-row {
	display: flex;
	gap: 8px;
	align-items: flex-end;
}

.oc-upload {
	font-size: 20px;
	cursor: pointer;
	padding: 4px;
	line-height: 1;
}

.oc-input {
	flex: 1;
	box-sizing: border-box;
	border: 1px solid rgba(0, 0, 0, 0.08);
	border-radius: 12px;
	padding: 8px 10px;
	font-size: 14px;
	resize: none;
	outline: none;
	background: #fff;

	&:focus {
		border-color: #5e5ce6;
	}
}

.oc-actions {
	display: flex;
	justify-content: flex-end;
	gap: 8px;
	margin-top: 6px;
}

.oc-btn {
	padding: 7px 14px;
	border-radius: 10px;
	font-size: 13px;
	font-weight: 600;
	border: none;
	cursor: pointer;

	&:disabled {
		opacity: 0.5;
		cursor: not-allowed;
	}
}

.oc-btn--ghost {
	background: rgba(0, 0, 0, 0.06);
	color: #636366;
}

.oc-btn--send {
	background: var(--oc-grad);
	color: #fff;
}

.oc-confirm-bar {
	display: flex;
	flex-wrap: wrap;
	gap: 8px;
	padding: 0 12px 8px;
}

.oc-replace-hint {
	flex: 1 1 100%;
	margin: 0;
	font-size: 12px;
	line-height: 1.4;
	color: #b45309;
}

.oc-btn--confirm {
	background: linear-gradient(135deg, #34c759, #30b350);
	color: #fff;
	font-weight: 600;
}

.oc-usage {
	flex: 1;
	overflow-y: auto;
	padding: 12px;
}

.oc-usage-card {
	padding: 12px;
	border-radius: 12px;
	background: #f2f2f7;
	margin-bottom: 10px;

	h4 {
		margin: 0 0 10px;
		font-size: 13px;
		font-weight: 700;
		color: #1c1c1e;
	}

	dl {
		margin: 0;
		display: grid;
		grid-template-columns: 1fr 1fr;
		gap: 8px;

		div {
			display: flex;
			flex-direction: column;
		}

		dt {
			font-size: 11px;
			color: #8e8e93;
		}

		dd {
			margin: 2px 0 0;
			font-size: 15px;
			font-weight: 700;
			color: #5e5ce6;
		}
	}

	&--total {
		background: linear-gradient(160deg, #f0f4ff, #fce7f3);
	}
}

.oc-usage-hint {
	font-size: 11px;
	color: #8e8e93;
	line-height: 1.4;
	margin: 0;
}

.oc-slide-enter-active,
.oc-slide-leave-active {
	transition: opacity 0.2s ease, transform 0.25s ease;
}

.oc-slide-enter-from,
.oc-slide-leave-to {
	opacity: 0;
	transform: translateY(12px) scale(0.96);
}
</style>
