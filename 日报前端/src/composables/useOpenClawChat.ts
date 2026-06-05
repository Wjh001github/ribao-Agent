import { computed, nextTick, onMounted, ref, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Local } from '/@/utils/storage';
import mittBus from '/@/utils/mitt';
import { useReportApi } from '/@/api/report/index';
import {
	RIBAO_OPENCLAW_SYSTEM_PROMPT,
	canManageNotifications,
	formatBusinessTripSummary,
	formatNoticePublishTime,
	buildBusinessTripUtteranceFromMessages,
	isConfirmExecuteText,
	isConfirmPublishText,
	isNoticeLikeMessage,
	isTripLikeMessage,
	parseBusinessTripExecuteAction,
	formatNoticeDraftPreview,
	resolveNoticeDraftFromMessages,
	resolvePublishNoticeFromAssistant,
	stripRibaoActionBlock,
	type RibaoBusinessTripExecuteAction,
	type RibaoPublishNoticeAction,
} from '/@/utils/openclawRibaoActions';

const STORAGE_SESSIONS = 'ribao-openclaw-sessions';
const STORAGE_PANEL = 'ribao-openclaw-panel';
const MAX_TEXT_FILE_CHARS = 12000;
const OPENCLAW_CONTEXT_MESSAGES = 8;
const OPENCLAW_REQUEST_TIMEOUT_MS = 180_000;

export type ChatAttachment = {
	name: string;
	mime: string;
	size: number;
	preview?: string;
	textSnippet?: string;
};

export type ChatMsg = {
	role: 'user' | 'assistant';
	content: string;
	attachments?: ChatAttachment[];
};

export type SessionUsage = {
	promptTokens: number;
	completionTokens: number;
	totalTokens: number;
	requestCount: number;
};

export type ChatSession = {
	id: string;
	title: string;
	messages: ChatMsg[];
	usage: SessionUsage;
	updatedAt: number;
	openclawUser: string;
	tripReady?: boolean;
	pendingTripAction?: RibaoBusinessTripExecuteAction | null;
	noticeReady?: boolean;
	pendingNoticeAction?: RibaoPublishNoticeAction | null;
};

export type PanelRect = { left: number; top: number; width: number; height: number };

const defaultPanel = (): PanelRect => {
	const w = Math.min(440, window.innerWidth - 40);
	const h = Math.min(580, window.innerHeight - 80);
	return {
		left: window.innerWidth - w - 20,
		top: window.innerHeight - h - 24,
		width: w,
		height: h,
	};
};

const newSession = (): ChatSession => {
	const id = crypto.randomUUID();
	return {
		id,
		title: '新对话',
		messages: [],
		usage: { promptTokens: 0, completionTokens: 0, totalTokens: 0, requestCount: 0 },
		updatedAt: Date.now(),
		openclawUser: `ribao-${id}`,
	};
};

const emptyUsage = (): SessionUsage => ({
	promptTokens: 0,
	completionTokens: 0,
	totalTokens: 0,
	requestCount: 0,
});

export function useOpenClawChat() {
	const reportApi = useReportApi();
	const { createNotification, previewBusinessTrip } = reportApi;
	const open = ref(false);
	const activeTab = ref<'chat' | 'usage'>('chat');
	const showHistory = ref(true);
	const input = ref('');
	const loading = ref(false);
	const sessions = ref<ChatSession[]>([]);
	const activeId = ref('');
	const pendingFiles = ref<ChatAttachment[]>([]);
	const panel = ref<PanelRect>(defaultPanel());
	const listRef = ref<HTMLElement | null>(null);

	const activeSession = computed(() => sessions.value.find((s) => s.id === activeId.value) ?? null);

	const messages = computed(() => activeSession.value?.messages ?? []);

	const tripReady = computed(() => !!activeSession.value?.tripReady);
	const noticeReady = computed(() => !!activeSession.value?.noticeReady);
	const tripReplaceHint = computed(() => {
		const overlap = activeSession.value?.pendingTripAction?.leaveOverlap?.trim();
		return overlap ? `将自动覆盖重叠请假：${overlap}` : '';
	});

	const clearPendingActions = (session: ChatSession) => {
		session.tripReady = false;
		session.pendingTripAction = null;
		session.noticeReady = false;
		session.pendingNoticeAction = null;
	};

	const globalUsage = computed(() => {
		const u = emptyUsage();
		for (const s of sessions.value) {
			u.promptTokens += s.usage.promptTokens;
			u.completionTokens += s.usage.completionTokens;
			u.totalTokens += s.usage.totalTokens;
			u.requestCount += s.usage.requestCount;
		}
		return u;
	});

	const persist = () => {
		Local.set(STORAGE_SESSIONS, {
			sessions: sessions.value,
			activeId: activeId.value,
		});
		Local.set(STORAGE_PANEL, panel.value);
	};

	const load = () => {
		let saved: { sessions?: ChatSession[]; activeId?: string } | null = null;
		try {
			saved = Local.get(STORAGE_SESSIONS);
		} catch {
			saved = null;
		}
		if (saved?.sessions?.length) {
			sessions.value = saved.sessions;
			activeId.value = saved.activeId && saved.sessions.some((s) => s.id === saved.activeId) ? saved.activeId : saved.sessions[0].id;
		} else {
			const s = newSession();
			sessions.value = [s];
			activeId.value = s.id;
		}
		try {
			const p = Local.get(STORAGE_PANEL) as PanelRect | null;
			if (p?.width && p?.height) panel.value = clampPanel(p);
		} catch {
			/* ignore */
		}
	};

	const clampPanel = (r: PanelRect): PanelRect => {
		const minW = 320;
		const minH = 360;
		const maxW = window.innerWidth - 16;
		const maxH = window.innerHeight - 16;
		const width = Math.max(minW, Math.min(r.width, maxW));
		const height = Math.max(minH, Math.min(r.height, maxH));
		const left = Math.max(8, Math.min(r.left, window.innerWidth - width - 8));
		const top = Math.max(8, Math.min(r.top, window.innerHeight - height - 8));
		return { left, top, width, height };
	};

	onMounted(load);
	watch([sessions, activeId], persist, { deep: true });
	watch(panel, persist, { deep: true });

	const scrollToBottom = async () => {
		await nextTick();
		const el = listRef.value;
		if (el) el.scrollTop = el.scrollHeight;
	};

	watch(messages, scrollToBottom, { deep: true });
	watch(loading, scrollToBottom);

	const selectSession = (id: string) => {
		activeId.value = id;
		activeTab.value = 'chat';
	};

	const createSession = () => {
		const s = newSession();
		sessions.value.unshift(s);
		activeId.value = s.id;
		activeTab.value = 'chat';
	};

	const removeSession = (id: string) => {
		if (sessions.value.length <= 1) {
			const s = newSession();
			sessions.value = [s];
			activeId.value = s.id;
			return;
		}
		const idx = sessions.value.findIndex((s) => s.id === id);
		if (idx < 0) return;
		sessions.value.splice(idx, 1);
		if (activeId.value === id) activeId.value = sessions.value[0]?.id ?? '';
	};

	const renameTitleFromFirstMessage = (session: ChatSession, text: string) => {
		if (session.title !== '新对话') return;
		session.title = text.slice(0, 18) + (text.length > 18 ? '…' : '');
	};

	const buildApiContent = (msg: ChatMsg): string | Array<{ type: string; text?: string; image_url?: { url: string } }> => {
		const parts: Array<{ type: string; text?: string; image_url?: { url: string } }> = [];
		if (msg.content) parts.push({ type: 'text', text: msg.content });
		for (const a of msg.attachments ?? []) {
			if (a.preview?.startsWith('data:image/')) {
				parts.push({ type: 'image_url', image_url: { url: a.preview } });
			} else if (a.textSnippet) {
				parts.push({ type: 'text', text: `\n[文件 ${a.name}]\n${a.textSnippet}` });
			}
		}
		if (parts.length === 0) return msg.content;
		if (parts.length === 1 && parts[0].type === 'text') return parts[0].text ?? '';
		return parts;
	};

	const confirmAndPublishNotice = async (action: RibaoPublishNoticeAction) => {
		const { draft } = action;
		const user = Local.get('user') || {};
		const category = draft.category?.trim() || '系统公告';
		const status = draft.status === '草稿' ? '草稿' : '已发布';
		const summary = `标题：${draft.title}\n类别：${category}\n状态：${status}\n发布人：${draft.publisher || user.name || user.userName}\n单位：${draft.publishingUnit || user.dept || '—'}\n\n${draft.content}`;

		await ElMessageBox.confirm(summary, '确认发布通告', {
			confirmButtonText: '发布到通告管理',
			cancelButtonText: '取消',
			type: 'info',
			customClass: 'ribao-notice-confirm',
		});

		await createNotification({
			title: draft.title.trim(),
			content: draft.content.trim(),
			category,
			status,
			publisher: draft.publisher?.trim() || user.name || user.userName || '',
			publishingUnit: draft.publishingUnit?.trim() || user.dept || '',
			publishTime: formatNoticePublishTime(),
			externalLink: draft.externalLink?.trim() || '',
		} as never);

		ElMessage.success('通告已发布，正在打开新消息');
		mittBus.emit('ribaoOpenNewNotifications');
	};

	const handleAssistantNoticeAction = async (rawContent: string, session: ChatSession) => {
		const userTexts = session.messages.filter((m) => m.role === 'user').map((m) => m.content);
		const tripAction = parseBusinessTripExecuteAction(rawContent);
		if (tripAction) {
			try {
				await handleBusinessTripAction(tripAction, userTexts, session);
			} catch (e) {
				if (e === 'cancel' || e === 'close') return;
				console.error('[OpenClaw 出差]', e);
			}
			return;
		}
		const action = resolvePublishNoticeFromAssistant(rawContent, userTexts);
		if (!action) return;
		if (!canManageNotifications(Local.get('user'))) {
			ElMessage.warning('当前账号无通告管理权限，仅可查看建议文稿');
			return;
		}
		try {
			await confirmAndPublishNotice(action);
		} catch (e) {
			if (e === 'cancel' || e === 'close') return;
			ElMessage.error('发布通告失败，请稍后在「通告管理」手动发布');
			console.error('[OpenClaw 通告]', e);
		}
	};

	const handleBusinessTripAction = async (
		action: RibaoBusinessTripExecuteAction,
		userTexts: string[],
		session?: ChatSession
	) => {
		const user = Local.get('user') || {};
		const plan = { ...action.plan };
		plan.ntNumber = (user.userName || user.ntNumber || plan.ntNumber || '').toString();
		plan.name = user.name || plan.name || plan.ntNumber;

		const summary = formatBusinessTripSummary(plan);
		const opts = action.options ?? {};
		const overlapHint = action.leaveOverlap?.trim();
		const optLines = [
			overlapHint ? `⚠ 与现有请假重叠：${overlapHint}\n确认后将自动覆盖旧请假并写入本次出差请假。` : '',
			opts.createLeave !== false ? '✓ 创建请假（待审）' : '✗ 跳过请假',
			opts.createReimbursement !== false ? '✓ 创建报销草稿' : '✗ 跳过报销',
			opts.notifyManagers !== false ? '✓ 管理侧备案通知' : '✗ 跳过备案',
			opts.publishNotice ? '✓ 发布通告（需二次确认）' : '— 通告仅草稿/不发布',
		]
			.filter(Boolean)
			.join('\n');

		await ElMessageBox.confirm(`${summary}\n\n${optLines}`, '确认办理出差申报', {
			confirmButtonText: '确认办理',
			cancelButtonText: '取消',
			type: 'info',
		});

		const lastUtterance = buildBusinessTripUtteranceFromMessages(userTexts);
		const res = (await reportApi.executeBusinessTrip({
			confirmed: true,
			directiveId: action.directiveId ?? plan.directiveId,
			plan,
			options: {
				createLeave: opts.createLeave !== false,
				createReimbursement: opts.createReimbursement !== false,
				publishNotice: false,
				notifyManagers: opts.notifyManagers !== false,
			},
			rawUtterance: lastUtterance,
		})) as { code?: number; data?: Record<string, unknown> };

		if (res?.code !== 200) {
			ElMessage.error((res as { msg?: string })?.msg || '出差办理失败');
			return;
		}

		const payload = (res.data as { data?: Record<string, unknown> })?.data ?? res.data;
		const replacedCount = Number(payload?.replacedCount ?? 0);
		const replaceNote =
			replacedCount > 0 ? `，已覆盖 ${replacedCount} 条重叠请假` : '';
		const successText = `已办理：请假 #${payload?.leaveId ?? '—'}，报销 #${payload?.lapId ?? '—'}，备案通告 #${payload?.noticeId ?? '—'}（待审/草稿）${replaceNote}`;
		ElMessage.success(successText);
		if (session) {
			session.messages.push({ role: 'assistant', content: successText });
			session.updatedAt = Date.now();
		}

		if (opts.publishNotice && plan.noticeDraft && canManageNotifications(user)) {
			try {
				await confirmAndPublishNotice({
					action: 'publish_notice',
					draft: {
						...plan.noticeDraft,
						status: plan.noticeDraft.status === '已发布' ? '已发布' : '草稿',
					},
				});
			} catch (e) {
				if (e !== 'cancel' && e !== 'close') {
					ElMessage.warning('出差已办理，通告发布失败，请在通告管理手动发布');
				}
			}
		} else if (opts.publishNotice && plan.noticeDraft) {
			ElMessage.info('当前账号无通告发布权限，已跳过通告发布');
		}

		mittBus.emit('ribaoOpenNewNotifications');
	};

	type PreviewPayload = {
		ready?: boolean;
		plan?: RibaoBusinessTripExecuteAction['plan'];
		confirmPrompt?: string;
		summary?: string;
		missingFields?: string[];
		leaveOverlap?: string;
		willReplaceLeave?: boolean;
	};

	const runTripPreview = async (session: ChatSession, utterance: string): Promise<boolean> => {
		const res = await previewBusinessTrip({ utterance, sessionId: session.id });
		const payload = ((res as { data?: { data?: PreviewPayload } })?.data?.data
			?? (res as { data?: PreviewPayload })?.data
			?? res) as PreviewPayload;
		const prompt =
			payload.confirmPrompt || payload.summary || '请补充出差日期与天数。';
		session.messages.push({ role: 'assistant', content: prompt });
		session.updatedAt = Date.now();
		if (payload.ready && payload.plan?.startDate && payload.plan?.durationDays) {
			session.tripReady = true;
			session.pendingTripAction = {
				action: 'business_trip_execute',
				confirmed: true,
				plan: payload.plan,
				leaveOverlap: payload.leaveOverlap,
				willReplaceLeave: payload.willReplaceLeave,
				options: {
					createLeave: true,
					createReimbursement: true,
					publishNotice: false,
					notifyManagers: true,
				},
			};
		} else {
			session.tripReady = false;
			session.pendingTripAction = null;
		}
		return true;
	};

	const runNoticePreview = (session: ChatSession, text: string, userTexts: string[]): boolean => {
		const draft = resolveNoticeDraftFromMessages([...userTexts, text]);
		if (!draft) {
			if (isNoticeLikeMessage(text)) {
				session.messages.push({
					role: 'assistant',
					content:
						'未能从描述中提取通告正文，请补充具体事项（例如物品、地点、时间、联系人），或说明要通知的内容。',
				});
				session.updatedAt = Date.now();
			}
			session.noticeReady = false;
			session.pendingNoticeAction = null;
			return false;
		}
		if (!draft.title?.trim() || !draft.content?.trim()) {
			session.messages.push({
				role: 'assistant',
				content: '通告信息不完整，请补充具体事项后再确认发布。',
			});
			session.noticeReady = false;
			session.pendingNoticeAction = null;
			return true;
		}
		const user = Local.get('user') || {};
		session.messages.push({
			role: 'assistant',
			content: formatNoticeDraftPreview(draft),
		});
		session.noticeReady = true;
		session.pendingNoticeAction = {
			action: 'publish_notice',
			draft: {
				...draft,
				publisher: draft.publisher || user.name,
				publishingUnit: draft.publishingUnit || user.dept,
			},
		};
		session.updatedAt = Date.now();
		return true;
	};

	const tryDirectConfirm = async (session: ChatSession, confirmText: string): Promise<boolean> => {
		const userTexts = session.messages.filter((m) => m.role === 'user').map((m) => m.content);
		if (isConfirmExecuteText(confirmText)) {
			const utterance = buildBusinessTripUtteranceFromMessages(userTexts);
			if (!utterance.trim()) {
				ElMessage.warning('请先说明出差日期、天数和目的地');
				return true;
			}
			const res = await previewBusinessTrip({ utterance, sessionId: session.id });
			const payload = (res as { data?: { data?: Record<string, unknown> } })?.data?.data
				?? (res as { data?: Record<string, unknown> })?.data
				?? res;
			const plan = payload?.plan as RibaoBusinessTripExecuteAction['plan'] | undefined;
			if (!payload?.ready || !plan?.startDate || !plan?.durationDays) {
				const missing = (payload?.missingFields as string[] | undefined)?.join('、') || '出发日期/出差天数';
				ElMessage.warning(`信息不完整，请补充：${missing}`);
				return true;
			}
			if (session.pendingTripAction) {
				await handleBusinessTripAction(session.pendingTripAction, userTexts, session);
				clearPendingActions(session);
				return true;
			}
			const previewOverlap = (payload?.leaveOverlap as string | undefined)?.trim();
			await handleBusinessTripAction(
				{
					action: 'business_trip_execute',
					confirmed: true,
					plan,
					leaveOverlap: previewOverlap || undefined,
					willReplaceLeave: !!previewOverlap,
					options: {
						createLeave: true,
						createReimbursement: true,
						publishNotice: false,
						notifyManagers: true,
					},
				},
				userTexts,
				session
			);
			return true;
		}
		if (isConfirmPublishText(confirmText)) {
			if (session.pendingNoticeAction) {
				await confirmAndPublishNotice(session.pendingNoticeAction);
				clearPendingActions(session);
				return true;
			}
			const lastAssistant = [...session.messages].reverse().find((m) => m.role === 'assistant');
			const action = lastAssistant
				? resolvePublishNoticeFromAssistant(lastAssistant.content, userTexts)
				: null;
			if (action) {
				await confirmAndPublishNotice(action);
				clearPendingActions(session);
				return true;
			}
			ElMessage.warning('未找到可发布的通告草稿，请先描述通告内容');
			return true;
		}
		return false;
	};

	const send = async () => {
		const session = activeSession.value;
		const text = input.value.trim();
		if (!session || loading.value) return;
		if (!text && pendingFiles.value.length === 0) return;

		const userMsg: ChatMsg = {
			role: 'user',
			content: text || '(见附件)',
			attachments: pendingFiles.value.length ? [...pendingFiles.value] : undefined,
		};
		session.messages.push(userMsg);
		renameTitleFromFirstMessage(session, text || pendingFiles.value[0]?.name || '附件');
		session.updatedAt = Date.now();
		input.value = '';
		pendingFiles.value = [];
		loading.value = true;

		try {
			const userTexts = session.messages.filter((m) => m.role === 'user').map((m) => m.content);
			const tripUtterance = buildBusinessTripUtteranceFromMessages(userTexts);

			if (!isConfirmExecuteText(text) && !isConfirmPublishText(text)) {
				clearPendingActions(session);
				if (isTripLikeMessage(text) || (tripUtterance && isTripLikeMessage(tripUtterance))) {
					await runTripPreview(session, tripUtterance);
					return;
				}
				if (isNoticeLikeMessage(text) && runNoticePreview(session, text, userTexts)) {
					return;
				}
			}

			if (isConfirmExecuteText(text) || isConfirmPublishText(text)) {
				if (await tryDirectConfirm(session, text)) return;
			}

			if (
				isTripLikeMessage(text) ||
				(tripUtterance && isTripLikeMessage(tripUtterance)) ||
				isNoticeLikeMessage(text)
			) {
				return;
			}

			const recent = session.messages.slice(-OPENCLAW_CONTEXT_MESSAGES);
			const apiMessages = recent.map((m) => ({
				role: m.role,
				content: buildApiContent(m),
			}));

			const controller = new AbortController();
			const timeoutId = setTimeout(() => controller.abort(), OPENCLAW_REQUEST_TIMEOUT_MS);
			try {
				const res = await fetch('/openclaw/v1/chat/completions', {
					method: 'POST',
					headers: { 'Content-Type': 'application/json' },
					signal: controller.signal,
					body: JSON.stringify({
						model: 'openclaw',
						user: session.openclawUser,
						messages: [{ role: 'system', content: RIBAO_OPENCLAW_SYSTEM_PROMPT }, ...apiMessages],
						stream_options: { include_usage: true },
					}),
				});

				if (!res.ok) {
					const errText = await res.text();
					throw new Error(errText || `HTTP ${res.status}`);
				}

				const data = await res.json();
				const content = data?.choices?.[0]?.message?.content;
				if (!content) throw new Error('响应格式异常');

				const raw = String(content).trim();
				const display = stripRibaoActionBlock(raw) || raw;
				session.messages.push({ role: 'assistant', content: display });
				session.updatedAt = Date.now();
				await handleAssistantNoticeAction(raw, session);

				const u = data?.usage;
				if (u) {
					session.usage.promptTokens += u.prompt_tokens ?? 0;
					session.usage.completionTokens += u.completion_tokens ?? 0;
					session.usage.totalTokens += u.total_tokens ?? 0;
					session.usage.requestCount += 1;
				}
			} catch (e) {
				const msg = e instanceof Error ? e.message : '请求失败';
				if (isConfirmExecuteText(text) || isConfirmPublishText(text)) {
					try {
						if (await tryDirectConfirm(session, text)) return;
					} catch (fallbackErr) {
						if (fallbackErr === 'cancel' || fallbackErr === 'close') return;
						console.error('[OpenClaw 确认兜底]', fallbackErr);
					}
				}
				if (msg.includes('Context overflow') || msg.includes('too large')) {
					ElMessage.warning('对话过长，请点击「新对话」后再发');
				} else if (msg.includes('Failed to fetch') || msg.includes('aborted')) {
					ElMessage.error('无法连接 OpenClaw（18789）。确认办理/确认发布已尝试走后端直连');
				} else {
					ElMessage.error('助手暂时不可用，请确认 OpenClaw 已启动');
				}
				session.messages.push({
					role: 'assistant',
					content: `连接失败：${msg.slice(0, 240)}。若为「确认办理/确认发布」，请重试或新开对话后先说明需求再确认。`,
				});
			} finally {
				clearTimeout(timeoutId);
			}
		} finally {
			loading.value = false;
		}
	};

	const confirmPendingTrip = async () => {
		const session = activeSession.value;
		if (!session?.pendingTripAction || loading.value) return;
		const userTexts = session.messages.filter((m) => m.role === 'user').map((m) => m.content);
		loading.value = true;
		try {
			await handleBusinessTripAction(session.pendingTripAction, userTexts, session);
			clearPendingActions(session);
		} catch (e) {
			if (e !== 'cancel' && e !== 'close') {
				console.error('[OpenClaw 出差确认]', e);
			}
		} finally {
			loading.value = false;
		}
	};

	const confirmPendingNotice = async () => {
		const session = activeSession.value;
		if (!session?.pendingNoticeAction) return;
		if (!canManageNotifications(Local.get('user'))) {
			ElMessage.warning('当前账号无通告管理权限');
			return;
		}
		try {
			await confirmAndPublishNotice(session.pendingNoticeAction);
			clearPendingActions(session);
		} catch (e) {
			if (e !== 'cancel' && e !== 'close') {
				ElMessage.error('发布通告失败');
			}
		}
	};

	const clearCurrent = () => {
		const session = activeSession.value;
		if (!session) return;
		session.messages = [];
		session.usage = emptyUsage();
		clearPendingActions(session);
		input.value = '';
		pendingFiles.value = [];
	};

	const onFilesSelected = async (files: FileList | null) => {
		if (!files?.length) return;
		for (const file of Array.from(files)) {
			if (file.size > 8 * 1024 * 1024) {
				ElMessage.warning(`${file.name} 超过 8MB，已跳过`);
				continue;
			}
			if (file.type.startsWith('image/')) {
				const preview = await readAsDataUrl(file);
				pendingFiles.value.push({ name: file.name, mime: file.type, size: file.size, preview });
			} else if (file.type.startsWith('text/') || /\.(txt|md|json|csv|log|xml|html|vue|ts|js|java)$/i.test(file.name)) {
				const text = await file.text();
				pendingFiles.value.push({
					name: file.name,
					mime: file.type || 'text/plain',
					size: file.size,
					textSnippet: text.slice(0, MAX_TEXT_FILE_CHARS),
				});
			} else {
				ElMessage.warning(`${file.name} 类型暂不支持，请使用图片或文本文件`);
			}
		}
	};

	const removePendingFile = (index: number) => {
		pendingFiles.value.splice(index, 1);
	};

	return {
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
	};
}

function readAsDataUrl(file: File): Promise<string> {
	return new Promise((resolve, reject) => {
		const r = new FileReader();
		r.onload = () => resolve(String(r.result));
		r.onerror = reject;
		r.readAsDataURL(file);
	});
}

export function usePanelDragResize(panel: { value: PanelRect }, clampPanel: (r: PanelRect) => PanelRect) {
	const dragging = ref(false);
	const resizing = ref(false);
	const resizeDir = ref<'se' | 'w' | 'n'>('se');

	const onDragStart = (e: MouseEvent) => {
		if ((e.target as HTMLElement).closest('button, .oc-no-drag')) return;
		dragging.value = true;
		const startX = e.clientX;
		const startY = e.clientY;
		const { left, top } = panel.value;

		const onMove = (ev: MouseEvent) => {
			panel.value = clampPanel({
				...panel.value,
				left: left + ev.clientX - startX,
				top: top + ev.clientY - startY,
			});
		};
		const onUp = () => {
			dragging.value = false;
			window.removeEventListener('mousemove', onMove);
			window.removeEventListener('mouseup', onUp);
		};
		window.addEventListener('mousemove', onMove);
		window.addEventListener('mouseup', onUp);
	};

	const onResizeStart = (dir: 'se' | 'w' | 'n', e: MouseEvent) => {
		e.preventDefault();
		e.stopPropagation();
		resizing.value = true;
		resizeDir.value = dir;
		const startX = e.clientX;
		const startY = e.clientY;
		const start = { ...panel.value };

		const onMove = (ev: MouseEvent) => {
			let { left, top, width, height } = start;
			if (dir === 'se') {
				width = start.width + (ev.clientX - startX);
				height = start.height + (ev.clientY - startY);
			} else if (dir === 'w') {
				const dw = startX - ev.clientX;
				left = start.left - dw;
				width = start.width + dw;
			} else if (dir === 'n') {
				const dh = startY - ev.clientY;
				top = start.top - dh;
				height = start.height + dh;
			}
			panel.value = clampPanel({ left, top, width, height });
		};
		const onUp = () => {
			resizing.value = false;
			window.removeEventListener('mousemove', onMove);
			window.removeEventListener('mouseup', onUp);
		};
		window.addEventListener('mousemove', onMove);
		window.addEventListener('mouseup', onUp);
	};

	return { dragging, resizing, onDragStart, onResizeStart };
}
