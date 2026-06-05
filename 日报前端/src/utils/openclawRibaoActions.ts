/** OpenClaw 与 ribao 联动：通告 + 出差申报 */

export type RibaoNoticeDraft = {
	title: string;
	content: string;
	category?: string;
	status?: string;
	publisher?: string;
	publishingUnit?: string;
	externalLink?: string;
};

export type RibaoPublishNoticeAction = {
	action: 'publish_notice';
	draft: RibaoNoticeDraft;
};

export type BusinessTripPlan = {
	ntNumber?: string;
	name?: string;
	startDate?: string;
	endDate?: string;
	durationDays?: number;
	dayCountMode?: string;
	destination?: string;
	companionNt?: string;
	companionName?: string;
	leaveType?: number;
	leaveRemarks?: string;
	directiveId?: number;
	reimbursement?: { action?: string; content?: string; estimatedDailyRate?: number; estimatedTotal?: number };
	noticeDraft?: RibaoNoticeDraft;
	purpose?: string;
	estimatedDailyRate?: number;
	estimatedTotal?: number;
	destinationUnknown?: boolean;
};

export type RibaoBusinessTripExecuteAction = {
	action: 'business_trip_execute';
	confirmed?: boolean;
	directiveId?: number;
	plan: BusinessTripPlan;
	/** 预览时检测到的重叠区间描述，办理时将自动覆盖 */
	leaveOverlap?: string;
	willReplaceLeave?: boolean;
	options?: {
		createLeave?: boolean;
		createReimbursement?: boolean;
		publishNotice?: boolean;
		notifyManagers?: boolean;
	};
};

export type RibaoAction = RibaoPublishNoticeAction | RibaoBusinessTripExecuteAction;

const ACTION_BLOCK_RE = /```ribao_action\s*([\s\S]*?)```/i;

export const RIBAO_OPENCLAW_SYSTEM_PROMPT = `你是「日报系统 ribao」内置助手。时区固定 Asia/Shanghai。

## 能力
1. **发布通告** → POST /notifications/addNotice（需通告管理权限）
2. **出差申报** → 帮员工准备请假（待审）+ 差旅报销草稿 + 可选通告草稿

## 出差时间规则
- 「明天」= 当前上海日期 + 1 天为开始日
- 「N 天」= 自然日含首尾：结束日 = 开始日 + (N-1) 天
- 未给出天数 → 必须追问天数，**不得猜测天数**
- 未给出目的地 → 可按默认 300 元/天预估；北京/上海/深圳/广州等一线城市约 600 元/天
- 从对话提取：目的地、同行人（和X一起）、事由（去干什么）
- 姓名、部门、日期须来自对话或当前用户上下文，禁止编造

## 红线
- 用户明确确认（「确认办理」「确认发布」）前：禁止输出 ribao_action，禁止声称已提交/已审批/已发布
- 禁止自动批准请假、自动报销入账、未确认发布全员通告
- 仅可为当前登录用户本人办理出差；plan.ntNumber 必须填登录账号（如 zhangwei），禁止填中文姓名（如张伟）
- 用户说「张伟出差」且登录账号就是张伟时，视为本人出差

## 通告流程
1. 从用户口语中**自动提炼**标题与正文（勿要求用户手填「标题：」「内容：」模板）
2. 整理后请用户核对，用户确认后输出：
\`\`\`ribao_action
{"action":"publish_notice","draft":{"title":"标题","content":"正文","category":"系统公告","status":"草稿"}}
\`\`\`

## 出差流程
1. 汇总：起止日期、天数、同行人、目的地、事由、差旅预估（元/天与合计）
2. **信息不全时只追问缺项，禁止输出 ribao_action，禁止出现确认按钮文案**
3. 信息齐全后请用户核对，用户确认后输出：
\`\`\`ribao_action
{"action":"business_trip_execute","confirmed":true,"plan":{"ntNumber":"当前用户NT","name":"姓名","startDate":"YYYY-MM-DD","endDate":"YYYY-MM-DD","durationDays":3,"destination":"目的地","companionName":"领导姓名","leaveRemarks":"[出差] ...","reimbursement":{"action":"差旅报销","content":"[待填写/预估]"},"noticeDraft":{"title":"出差安排","content":"...","category":"行政通知","status":"草稿"}},"options":{"createLeave":true,"createReimbursement":true,"publishNotice":false,"notifyManagers":true}}
\`\`\`

## 回复风格
- 简体中文，简洁专业
- ribao_action 块内必须是合法 JSON，无注释、无尾逗号`;

export function stripRibaoActionBlock(text: string): string {
	return text.replace(ACTION_BLOCK_RE, '').trim();
}

export function parseRibaoAction(text: string): RibaoAction | null {
	const m = text.match(ACTION_BLOCK_RE);
	if (!m?.[1]) return null;
	try {
		const parsed = JSON.parse(m[1].trim()) as RibaoAction;
		if (parsed?.action === 'publish_notice') {
			const p = parsed as RibaoPublishNoticeAction;
			if (!p.draft?.title?.trim() || !p.draft?.content?.trim()) return null;
			return p;
		}
		if (parsed?.action === 'business_trip_execute') {
			const p = parsed as RibaoBusinessTripExecuteAction;
			if (!p.plan?.startDate || !p.plan?.endDate || !p.plan?.durationDays) return null;
			return p;
		}
		return null;
	} catch {
		return null;
	}
}

export function parseStructuredNoticeFromText(text: string): RibaoNoticeDraft | null {
	const title = text.match(/标题[：:]\s*(.+)/)?.[1]?.trim();
	const content = text
		.match(/内容[：:]\s*([\s\S]*?)(?=\n\s*类别[：:]|类别[：:]|状态[：:]|发布人[：:]|发布单位[：:]|$)/)?.[1]
		?.trim();
	if (!title || !content) return null;
	const category = text.match(/类别[：:]\s*(.+)/)?.[1]?.trim();
	const status = text.match(/状态[：:]\s*(.+)/)?.[1]?.trim();
	const publisher = text.match(/发布人[：:]\s*(.+)/)?.[1]?.trim();
	const publishingUnit = text.match(/发布单位[：:]\s*(.+)/)?.[1]?.trim();
	return {
		title,
		content,
		category: category || '系统公告',
		status: status === '草稿' ? '草稿' : '已发布',
		publisher,
		publishingUnit,
	};
}

/** 去掉「我要发通知」等意图前缀，保留通告正文 */
export function extractNoticeBody(text: string): string | null {
	const trimmed = text.trim();
	if (!trimmed) return null;
	const stripped = trimmed
		.replace(
			/^(?:请)?(?:帮)?(?:我)?(?:要)?(?:发|发布|写|提)(?:一个|条|份)?(?:通)?(?:告|通知|公告)\s*[：:，,]?\s*/i,
			''
		)
		.replace(/^通知\s*[：:，,]\s*/i, '')
		.trim();
	return stripped || null;
}

function inferNoticeCategory(body: string): string {
	if (/出差|差旅|办公|行政|会议|开会|例会/.test(body)) return '行政通知';
	if (/系统|维护|升级|停机|故障|网络/.test(body)) return '系统公告';
	return '系统公告';
}

function extractNoticeSubject(body: string): string | null {
	const compact = body.replace(/\s+/g, ' ');
	const m =
		compact.match(
			/(?:iPhone|iphone|iPad|MacBook|手机|电脑|笔记本|钱包|钥匙|工牌|U盘|硬盘|耳机|手表)[\w\u4e00-\u9fa5]*/i
		) ?? compact.match(/(?:一|两|三|四|五|六|七|八|九|十|\d+)?[\u4e00-\u9fa5]{1,8}(?:手机|电脑|笔记本|钱包|钥匙|工牌)/);
	return m?.[0]?.trim() ?? null;
}

function inferNoticeTitle(body: string): string {
	const compact = body.replace(/\s+/g, ' ').trim();
	if (/谁.*(?:找到|捡到|拾到)|(?:找到|捡到|拾到).*(?:联系|请联系)|遗失|丢失|掉了|寻物|失物/.test(compact)) {
		const subject = extractNoticeSubject(compact);
		if (subject) return `寻物启事：${subject}`;
		const clause = compact.split(/[。！？；;]/)[0]?.trim() || compact;
		return clause.length <= 40 ? `寻物启事：${clause}` : `寻物启事：${clause.slice(0, 37)}…`;
	}
	if (/会议|开会|例会|座谈/.test(compact)) {
		const clause = compact.split(/[。！？；;]/)[0]?.trim() || compact;
		return clause.length <= 36 ? `会议通知：${clause}` : `会议通知：${clause.slice(0, 32)}…`;
	}
	const firstEnd = compact.search(/[。！？；;]/);
	const first =
		firstEnd > 0 && firstEnd <= 48 ? compact.slice(0, firstEnd) : compact.slice(0, 40);
	return first.length < compact.length && first.length >= 6 ? first : compact.length > 40 ? `${compact.slice(0, 37)}…` : compact;
}

function formatNoticeContent(body: string): string {
	const trimmed = body.trim();
	if (/^各位|大家好|各位同事|同事们/.test(trimmed)) return trimmed;
	if (/谁.*(?:找到|捡到|拾到)|(?:找到|捡到|拾到)|遗失|丢失|办公位|工位|座位/.test(trimmed)) {
		return `各位同事好：\n\n${trimmed}\n\n如有线索请联系发布人，谢谢配合。`;
	}
	return `各位同事好：\n\n${trimmed}`;
}

/** 从口语描述自动生成通告草稿（无需用户手填「标题：」「内容：」） */
export function draftNoticeFromNaturalLanguage(text: string): RibaoNoticeDraft | null {
	const structured = parseStructuredNoticeFromText(text);
	if (structured) return structured;
	if (!/通告|公告|通知|发.{0,6}(?:通)?知/.test(text)) return null;
	const body = extractNoticeBody(text);
	if (!body || body.length < 4) return null;
	return {
		title: inferNoticeTitle(body),
		content: formatNoticeContent(body),
		category: inferNoticeCategory(body),
		status: '已发布',
	};
}

/** 从多轮用户消息中解析最近一条可发布的通告草稿 */
export function resolveNoticeDraftFromMessages(userMessages: string[]): RibaoNoticeDraft | null {
	for (let i = userMessages.length - 1; i >= 0; i--) {
		const draft =
			parseStructuredNoticeFromText(userMessages[i]) ?? draftNoticeFromNaturalLanguage(userMessages[i]);
		if (draft?.title?.trim() && draft?.content?.trim()) return draft;
	}
	const joined = userMessages.join('\n');
	return parseStructuredNoticeFromText(joined) ?? draftNoticeFromNaturalLanguage(joined);
}

export function formatNoticeDraftPreview(draft: RibaoNoticeDraft): string {
	const contentPreview =
		draft.content.length > 280 ? `${draft.content.slice(0, 280)}…` : draft.content;
	return [
		'我已根据您的描述整理通告如下，请核对：',
		`标题：${draft.title}`,
		`内容：${contentPreview}`,
		`类别：${draft.category || '系统公告'}`,
		`状态：${draft.status || '已发布'}`,
		'',
		'核对无误后请点击「确认发布通告」，或回复「确认发布」。如需修改请直接说明要改的文字。',
	].join('\n');
}

export function resolvePublishNoticeFromAssistant(
	rawAssistant: string,
	userMessages: string[]
): RibaoPublishNoticeAction | null {
	const action = parseRibaoAction(rawAssistant);
	if (action?.action === 'publish_notice') return action;
	if (!/已提交|写入通告库|确认发布/.test(rawAssistant)) {
		const draft = resolveNoticeDraftFromMessages(userMessages);
		if (draft) return { action: 'publish_notice', draft };
		return null;
	}
	const draft = resolveNoticeDraftFromMessages(userMessages);
	if (draft) return { action: 'publish_notice', draft };
	const tripLine = [...userMessages].reverse().find((m) => /出差|通告/.test(m));
	if (tripLine) {
		return {
			action: 'publish_notice',
			draft: {
				title: `出差通知：${tripLine.slice(0, 40)}`,
				content: tripLine,
				category: '行政通知',
				status: '已发布',
			},
		};
	}
	return null;
}

export function parsePublishNoticeAction(text: string): RibaoPublishNoticeAction | null {
	const action = parseRibaoAction(text);
	return action?.action === 'publish_notice' ? action : null;
}

export function parseBusinessTripExecuteAction(text: string): RibaoBusinessTripExecuteAction | null {
	const action = parseRibaoAction(text);
	return action?.action === 'business_trip_execute' ? action : null;
}

const CONFIRM_EXECUTE_RE = /^\s*(确认办理|确认)\s*$/;
const CONFIRM_PUBLISH_RE = /^\s*(确认发布|确认)\s*$/;

export function isConfirmExecuteText(text: string): boolean {
	return CONFIRM_EXECUTE_RE.test(text.trim());
}

export function isConfirmPublishText(text: string): boolean {
	return CONFIRM_PUBLISH_RE.test(text.trim());
}

/** 用户仅回复确认时，从对话记录拼出出差口述 */
export function buildBusinessTripUtteranceFromMessages(userMessages: string[]): string {
	return userMessages
		.filter((m) => m.trim() && !CONFIRM_EXECUTE_RE.test(m.trim()) && !CONFIRM_PUBLISH_RE.test(m.trim()))
		.join('\n');
}

/** 与后端 Notification.publishTime 的 @JsonFormat 一致 */
export function formatNoticePublishTime(date = new Date()): string {
	const d = date instanceof Date ? date : new Date(date);
	if (Number.isNaN(d.getTime())) return new Date().toISOString();
	const pad = (n: number) => String(n).padStart(2, '0');
	return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

export function canManageNotifications(user?: Record<string, unknown> | null): boolean {
	const u = user ?? null;
	if (!u) return false;
	return u.userName === 'xiongzl' || u.hasUnderLower == 1 || u.hasunderling == 1;
}

export function isTripLikeMessage(text: string): boolean {
	return /出差|差旅|去.{1,12}(?:出差|办事)|到.{1,12}出差/.test(text);
}

export function isNoticeLikeMessage(text: string): boolean {
	return (
		/通告|公告|通知|发.{0,6}(?:通)?知/.test(text) ||
		!!parseStructuredNoticeFromText(text) ||
		!!draftNoticeFromNaturalLanguage(text)
	);
}

export function formatBusinessTripSummary(plan: BusinessTripPlan): string {
	const lines = [
		`出差人：${plan.name || plan.ntNumber || '—'}`,
		`同行：${plan.companionName || plan.companionNt || '—'}`,
		`目的地：${plan.destination || '未指定地点'}`,
		`日期：${plan.startDate} 至 ${plan.endDate}（${plan.durationDays} 天，自然日含首尾）`,
		`事由：${plan.purpose || '未说明'}`,
		`差旅预估：${plan.estimatedDailyRate ?? 300} 元/天，合计约 ${plan.estimatedTotal ?? '—'} 元`,
		`请假说明：${plan.leaveRemarks || '—'}`,
		`报销：${plan.reimbursement?.content || '差旅报销草稿'}`,
	];
	if (plan.noticeDraft?.title) {
		lines.push(`通告草稿：${plan.noticeDraft.title}`);
	}
	return lines.join('\n');
}
