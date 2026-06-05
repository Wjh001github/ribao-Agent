<template>
	<div class="ios-page notifications-page layout-pd">
		<el-card class="page-hero" shadow="never">
			<div class="hero-row">
				<div class="hero-text">
					<h2 class="page-title">{{ moduleName }}</h2>
					<p class="page-subtitle">发布部门通知、查看公告详情与评论互动</p>
				</div>
				<div class="hero-actions">
					<el-badge v-if="unreadCount > 0" :value="unreadCount" class="unread-badge">
						<el-button round @click="viewNewNotifications">新消息</el-button>
					</el-badge>
					<el-button v-else round @click="viewNewNotifications">新消息</el-button>
					<el-button v-if="canManage" type="primary" round :icon="PlusIcon" @click="addNotification">
						发布通告
					</el-button>
				</div>
			</div>
			<div class="stats-row">
				<div class="stat-card">
					<span class="stat-label">全部</span>
					<span class="stat-value">{{ notifications.length }}</span>
				</div>
				<div class="stat-card stat-published">
					<span class="stat-label">已发布</span>
					<span class="stat-value">{{ publishedCount }}</span>
				</div>
				<div class="stat-card stat-draft">
					<span class="stat-label">草稿</span>
					<span class="stat-value">{{ draftCount }}</span>
				</div>
			</div>
		</el-card>

		<el-card class="table-card" shadow="hover">
			<div class="toolbar">
				<el-input
					v-model="searchKeyword"
					clearable
					placeholder="搜索标题、内容、发布人…"
					class="toolbar-search"
					:prefix-icon="SearchIcon"
				/>
				<el-select v-model="filterStatus" clearable placeholder="状态" class="toolbar-filter">
					<el-option label="已发布" value="已发布" />
					<el-option label="草稿" value="草稿" />
					<el-option label="已删除" value="已删除" />
				</el-select>
				<el-select v-model="filterCategory" clearable placeholder="类别" class="toolbar-filter">
					<el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
				</el-select>
			</div>

			<el-table
				:data="filteredNotifications"
				class="notice-table"
				stripe
				border
				v-loading="tableLoading"
				empty-text="暂无通告，管理员可点击「发布通告」添加"
			>
				<el-table-column label="标题" min-width="200">
					<template #default="{ row }">
						<div class="title-cell">
							<span
								v-if="row.category"
								class="category-pill"
								:class="categoryClass(row.category)"
							>{{ row.category }}</span>
							<a
								v-if="row.externalLink"
								:href="row.externalLink"
								target="_blank"
								rel="noopener"
								class="title-link"
							>{{ row.title }}</a>
							<span v-else class="title-text">{{ row.title }}</span>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="content" label="摘要" min-width="220" show-overflow-tooltip />
				<el-table-column prop="publisher" label="发布人" width="100" />
				<el-table-column prop="publishingUnit" label="发布单位" width="130" />
				<el-table-column prop="publishTime" label="发布时间" width="170">
					<template #default="{ row }">{{ formatDate(row.publishTime) }}</template>
				</el-table-column>
				<el-table-column v-if="canManage" label="状态" width="100" align="center">
					<template #default="{ row }">
						<el-tag :type="statusTagType(row.status)" size="small" effect="light" round>
							{{ row.status || '—' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="200" fixed="right" align="center">
					<template #default="{ row }">
						<el-button type="primary" link size="small" @click="viewDetails(row)">详情</el-button>
						<template v-if="canManage">
							<el-button type="primary" link size="small" @click="editNotification(row)">编辑</el-button>
							<el-button type="danger" link size="small" @click="confirmDeleteNotification(row)">删除</el-button>
						</template>
					</template>
				</el-table-column>
			</el-table>
		</el-card>

		<!-- 添加/编辑 -->
		<el-dialog
			v-if="canManage"
			v-model="dialogVisible"
			:title="dialogTitle"
			width="520px"
			destroy-on-close
			class="notice-dialog"
		>
			<el-form :model="notificationForm" label-width="88px" ref="formRef" label-position="top">
				<el-form-item label="标题" required>
					<el-input v-model="notificationForm.title" placeholder="简明扼要的通告标题" maxlength="80" show-word-limit />
				</el-form-item>
				<el-form-item label="内容" required>
					<el-input
						type="textarea"
						v-model="notificationForm.content"
						:rows="5"
						placeholder="通告正文"
						maxlength="2000"
						show-word-limit
					/>
				</el-form-item>
				<el-row :gutter="16">
					<el-col :span="12">
						<el-form-item label="发布时间">
							<el-date-picker
								v-model="notificationForm.publishTime"
								type="datetime"
								placeholder="选择日期"
								style="width: 100%"
							/>
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="状态">
							<el-select v-model="notificationForm.status" placeholder="状态" style="width: 100%">
								<el-option v-for="s in ['已发布', '草稿', '已删除']" :key="s" :label="s" :value="s" />
							</el-select>
						</el-form-item>
					</el-col>
				</el-row>
				<el-row :gutter="16">
					<el-col :span="12">
						<el-form-item label="发布人">
							<el-input v-model="notificationForm.publisher" />
						</el-form-item>
					</el-col>
					<el-col :span="12">
						<el-form-item label="发布单位">
							<el-input v-model="notificationForm.publishingUnit" />
						</el-form-item>
					</el-col>
				</el-row>
				<el-form-item label="类别">
					<el-select v-model="notificationForm.category" allow-create filterable placeholder="如：系统公告" style="width: 100%">
						<el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
					</el-select>
				</el-form-item>
				<el-form-item label="外部链接">
					<el-input v-model="notificationForm.externalLink" placeholder="https://（可选）" />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="dialogVisible = false">取消</el-button>
				<el-button type="primary" @click="saveNotification">保存</el-button>
			</template>
		</el-dialog>

		<!-- 详情与评论 -->
		<el-dialog v-model="detailsDialogVisible" :title="selectedNotification?.title || '通告详情'" width="640px" class="notice-dialog">
			<div v-if="selectedNotification" class="detail-panel">
				<div class="detail-meta">
					<el-tag :type="statusTagType(selectedNotification.status)" size="small" effect="light" round>
						{{ selectedNotification.status }}
					</el-tag>
					<span v-if="selectedNotification.category" class="category-pill" :class="categoryClass(selectedNotification.category)">
						{{ selectedNotification.category }}
					</span>
					<span class="meta-item">{{ selectedNotification.publisher }} · {{ selectedNotification.publishingUnit }}</span>
					<span class="meta-item">{{ formatDate(selectedNotification.publishTime) }}</span>
				</div>
				<div class="detail-content">{{ selectedNotification.content }}</div>
				<a
					v-if="selectedNotification.externalLink"
					:href="selectedNotification.externalLink"
					target="_blank"
					rel="noopener"
					class="detail-link"
				>查看外部链接</a>

				<div class="comments-block">
					<h4 class="comments-title">评论 ({{ comments.length }})</h4>
					<ul v-if="comments.length" class="comments-list">
						<li v-for="comment in comments" :key="comment.id" class="comment-item">
							<el-avatar class="comment-avatar" :size="36">{{ avatarText(comment) }}</el-avatar>
							<div class="comment-body">
								<div class="comment-head">
									<span class="comment-author">{{ comment.name || comment.user }}</span>
									<span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
									<el-button
										v-if="isCurrentUser(comment)"
										type="danger"
										link
										size="small"
										@click="deleteComment(comment.id)"
									>删除</el-button>
								</div>
								<p class="comment-text">{{ comment.comment }}</p>
							</div>
						</li>
					</ul>
					<el-empty v-else description="暂无评论，来抢沙发吧" :image-size="64" />
					<div class="comment-compose">
						<el-input type="textarea" v-model="newComment" :rows="3" placeholder="写下你的评论…" maxlength="500" show-word-limit />
						<el-button type="primary" class="compose-submit" :disabled="!newComment.trim()" @click="addComment">发表评论</el-button>
					</div>
				</div>
			</div>
		</el-dialog>

		<!-- 未读预览 -->
		<el-dialog v-model="newNotificationsDialogVisible" title="未读通告" width="560px" class="notice-dialog">
			<div v-if="randomNotifications.length" class="unread-list">
				<div v-for="item in randomNotifications" :key="item.id" class="unread-card" @click="viewDetails(item); newNotificationsDialogVisible = false">
					<h4>{{ item.title }}</h4>
					<p class="unread-excerpt">{{ item.content }}</p>
					<div class="unread-foot">
						<span>{{ item.publisher }}</span>
						<span>{{ formatDate(item.publishTime) }}</span>
					</div>
				</div>
			</div>
			<el-empty v-else description="没有未读通告" />
		</el-dialog>
	</div>
</template>

<script>
import { markRaw } from 'vue';
import { Search, Plus } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { Local } from '/@/utils/storage';
import mittBus from '/@/utils/mitt';
import { useRouter } from 'vue-router';

const {
	getAllNotifications,
	createNotification,
	updateNotification,
	deleteNotification,
	addComment,
	getCommentsByNotificationId,
	deleteComment,
	markNotificationsRead,
} = useReportApi();

const DEFAULT_CATEGORIES = ['系统公告', '工作提醒', '行政通知', '培训通知'];

export default {
	name: 'Notifications',
	setup() {
		const router = useRouter();
		return { router };
	},
	data() {
		return {
			SearchIcon: markRaw(Search),
			PlusIcon: markRaw(Plus),
			notifications: [],
			tableLoading: false,
			searchKeyword: '',
			filterStatus: '',
			filterCategory: '',
			dialogVisible: false,
			dialogTitle: '',
			notificationForm: {
				id: null,
				title: '',
				content: '',
				publishTime: new Date(),
				publisher: '',
				publishingUnit: '',
				status: '已发布',
				externalLink: '',
				category: '',
			},
			canManage: false,
			detailsDialogVisible: false,
			selectedNotification: null,
			newComment: '',
			comments: [],
			currentUser: '',
			currentUserName: '',
			unreadCount: 0,
			newNotificationsDialogVisible: false,
			randomNotifications: [],
		};
	},
	computed: {
		moduleName() {
			return this.canManage ? '通告管理' : '通知公告';
		},
		publishedCount() {
			return this.notifications.filter((n) => n.status === '已发布').length;
		},
		draftCount() {
			return this.notifications.filter((n) => n.status === '草稿').length;
		},
		categoryOptions() {
			const fromData = this.notifications.map((n) => n.category).filter(Boolean);
			return [...new Set([...DEFAULT_CATEGORIES, ...fromData])];
		},
		filteredNotifications() {
			let list = this.notifications;
			const kw = this.searchKeyword.trim().toLowerCase();
			if (kw) {
				list = list.filter(
					(n) =>
						(n.title && n.title.toLowerCase().includes(kw)) ||
						(n.content && n.content.toLowerCase().includes(kw)) ||
						(n.publisher && n.publisher.toLowerCase().includes(kw)) ||
						(n.publishingUnit && n.publishingUnit.toLowerCase().includes(kw))
				);
			}
			if (this.filterStatus) list = list.filter((n) => n.status === this.filterStatus);
			if (this.filterCategory) list = list.filter((n) => n.category === this.filterCategory);
			return list;
		},
	},
	created() {
		this.resolveManagePermission();
		this.currentUser = Local.get('user')?.userName || '';
		this.currentUserName = Local.get('user')?.name || this.currentUser;
		this.fetchNotifications();
		this.fetchNewNotifications();
		mittBus.on('ribaoOpenNewNotifications', this.onAssistantPublishedNotice);
	},
	beforeUnmount() {
		mittBus.off('ribaoOpenNewNotifications', this.onAssistantPublishedNotice);
	},
	methods: {
		async onAssistantPublishedNotice() {
			if (this.$route.path !== '/report/notifications') {
				await this.router.push('/report/notifications');
			}
			await this.fetchNotifications();
			this.viewNewNotifications();
		},
		resolveManagePermission() {
			const user = Local.get('user') || {};
			this.canManage =
				user.userName === 'xiongzl' || user.hasUnderLower == 1 || user.hasunderling == 1;
		},
		statusTagType(status) {
			if (status === '已发布') return 'success';
			if (status === '草稿') return 'warning';
			if (status === '已删除') return 'info';
			return '';
		},
		categoryClass(category) {
			const map = {
				系统公告: 'pill-lavender',
				工作提醒: 'pill-peach',
				行政通知: 'pill-sky',
				培训通知: 'pill-mint',
			};
			return map[category] || 'pill-gray';
		},
		avatarText(comment) {
			const name = comment.name || comment.user || '?';
			return name.slice(0, 1);
		},
		applyNotificationPayload(data) {
			if (Array.isArray(data)) {
				this.notifications = data;
				this.unreadCount = data.filter((n) => n.read === false || n.read === 0).length;
				return;
			}
			this.notifications = data?.list || [];
			this.unreadCount = data?.unreadCount ?? 0;
		},
		async fetchNotifications() {
			this.tableLoading = true;
			try {
				const response = await getAllNotifications();
				this.applyNotificationPayload(response.data);
			} catch (error) {
				ElMessage.error('获取通告失败，请稍后重试');
				console.error('[通告]', error);
			} finally {
				this.tableLoading = false;
			}
		},
		addNotification() {
			this.dialogTitle = '发布通告';
			const user = Local.get('user') || {};
			this.notificationForm = {
				id: null,
				title: '',
				content: '',
				publishTime: new Date(),
				publisher: user.name || '',
				publishingUnit: user.dept || '',
				status: '已发布',
				externalLink: '',
				category: '系统公告',
			};
			this.dialogVisible = true;
		},
		editNotification(notification) {
			this.dialogTitle = '编辑通告';
			this.notificationForm = { ...notification };
			this.dialogVisible = true;
		},
		async saveNotification() {
			if (!this.notificationForm.title?.trim() || !this.notificationForm.content?.trim()) {
				ElMessage.warning('请填写标题和内容');
				return;
			}
			try {
				if (this.notificationForm.id) {
					await updateNotification(this.notificationForm);
				} else {
					await createNotification(this.notificationForm);
				}
				this.dialogVisible = false;
				await this.fetchNotifications();
				ElMessage.success('保存成功');
			} catch (error) {
				ElMessage.error('保存失败');
				console.error('[通告]', error);
			}
		},
		confirmDeleteNotification(notification) {
			ElMessageBox.confirm(`确定要删除「${notification.title}」吗？`, '删除通告', {
				confirmButtonText: '确定',
				cancelButtonText: '取消',
				type: 'warning',
			})
				.then(() => this.deleteNotification(notification))
				.catch(() => {});
		},
		async deleteNotification(notification) {
			try {
				await deleteNotification(notification.id);
				await this.fetchNotifications();
				ElMessage.success('删除成功');
			} catch (error) {
				ElMessage.error('删除失败');
				console.error('[通告]', error);
			}
		},
		formatDate(date) {
			if (!date) return '—';
			return new Date(date).toLocaleString('zh-CN', {
				year: 'numeric',
				month: '2-digit',
				day: '2-digit',
				hour: '2-digit',
				minute: '2-digit',
			});
		},
		formatDateForMySQL(date) {
			const d = date instanceof Date ? date : new Date(date);
			const pad = (n) => String(n).padStart(2, '0');
			return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
		},
		async viewDetails(notification) {
			this.selectedNotification = notification;
			this.detailsDialogVisible = true;
			this.newComment = '';
			this.fetchComments(notification.id);
			if (notification.read === false || notification.read === 0) {
				try {
					await markNotificationsRead({ id: notification.id });
					notification.read = true;
					await this.fetchNotifications();
				} catch (e) {
					console.error('[通告] 标已读', e);
				}
			}
		},
		async fetchComments(notificationId) {
			try {
				const response = await getCommentsByNotificationId(notificationId);
				this.comments = response.data || [];
			} catch (error) {
				ElMessage.error('获取评论失败');
				console.error('[通告]', error);
			}
		},
		async addComment() {
			if (!this.newComment.trim()) {
				ElMessage.warning('请输入评论内容');
				return;
			}
			try {
				await addComment({
					comment: this.newComment,
					user: this.currentUser,
					createdAt: this.formatDateForMySQL(new Date()),
					notificationId: this.selectedNotification.id,
					name: this.currentUserName,
				});
				this.newComment = '';
				await this.fetchComments(this.selectedNotification.id);
				ElMessage.success('评论成功');
			} catch (error) {
				ElMessage.error('评论失败');
				console.error('[通告]', error);
			}
		},
		async deleteComment(commentId) {
			try {
				await deleteComment(commentId);
				await this.fetchComments(this.selectedNotification.id);
				ElMessage.success('已删除评论');
			} catch (error) {
				ElMessage.error('删除评论失败');
				console.error('[通告]', error);
			}
		},
		isCurrentUser(comment) {
			return comment.user === this.currentUser;
		},
		async fetchNewNotifications() {
			try {
				const response = await getAllNotifications();
				this.applyNotificationPayload(response.data);
			} catch (error) {
				console.error('[通告] 未读', error);
			}
		},
		viewNewNotifications() {
			const unread = this.notifications.filter(
				(n) => (n.read === false || n.read === 0) && n.status === '已发布'
			);
			this.randomNotifications = unread;
			this.newNotificationsDialogVisible = true;
		},
	},
};
</script>

<style scoped lang="scss">
@use './styles/ios-vibrant.scss';

/* 通告页：iOS 多彩 + 内容卡片 */
.notifications-page {
	--notice-primary: #5645d4;
	--notice-surface: #f6f5f4;
	--notice-hairline: #e5e3df;
	--notice-charcoal: #37352f;
	--notice-slate: #5d5b54;
}

.page-hero {
	margin-bottom: 16px;
	border: none;
	border-radius: var(--ios-radius, 16px);
	background: var(--ios-grad-soft, linear-gradient(160deg, #f0f4ff 0%, #fce7f3 45%, #e0f2fe 100%));
	box-shadow: var(--ios-shadow, 0 8px 32px rgba(94, 92, 230, 0.12));
}

.page-title {
	background: var(--ios-grad, linear-gradient(135deg, #5e5ce6, #bf5af2));
	-webkit-background-clip: text;
	background-clip: text;
	color: transparent !important;
}

.hero-row {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	gap: 16px;
	flex-wrap: wrap;
}

.page-title {
	margin: 0 0 6px;
	font-size: 22px;
	font-weight: 600;
	color: var(--notice-charcoal);
	letter-spacing: -0.02em;
}

.page-subtitle {
	margin: 0;
	font-size: 14px;
	color: var(--notice-slate);
}

.hero-actions {
	display: flex;
	align-items: center;
	gap: 12px;
	flex-wrap: wrap;
}

.stats-row {
	display: flex;
	gap: 12px;
	margin-top: 20px;
	flex-wrap: wrap;
}

.stat-card {
	flex: 1;
	min-width: 100px;
	padding: 12px 16px;
	border-radius: 10px;
	background: #fff;
	border: 1px solid var(--notice-hairline);
}

.stat-published {
	border-color: #d9f3e1;
	background: #f6fcf8;
}

.stat-draft {
	border-color: #fef7d6;
	background: #fffdf5;
}

.stat-label {
	display: block;
	font-size: 12px;
	color: var(--notice-slate);
	margin-bottom: 4px;
}

.stat-value {
	font-size: 24px;
	font-weight: 600;
	color: var(--notice-charcoal);
}

.table-card {
	border-radius: 12px;
	border: 1px solid var(--notice-hairline);
}

.toolbar {
	display: flex;
	gap: 12px;
	margin-bottom: 16px;
	flex-wrap: wrap;
}

.toolbar-search {
	flex: 1;
	min-width: 200px;
	max-width: 360px;
}

.toolbar-filter {
	width: 120px;
}

.title-cell {
	display: flex;
	align-items: center;
	gap: 8px;
	flex-wrap: wrap;
}

.title-link,
.title-text {
	font-weight: 500;
	color: var(--notice-charcoal);
}

.title-link:hover {
	color: var(--notice-primary);
}

.category-pill {
	font-size: 12px;
	padding: 2px 8px;
	border-radius: 4px;
	font-weight: 500;
	white-space: nowrap;
}

.pill-lavender {
	background: #e6e0f5;
	color: #391c57;
}
.pill-peach {
	background: #ffe8d4;
	color: #793400;
}
.pill-sky {
	background: #dcecfa;
	color: #005bab;
}
.pill-mint {
	background: #d9f3e1;
	color: #1a5c2e;
}
.pill-gray {
	background: #f0eeec;
	color: var(--notice-slate);
}

.detail-panel {
	padding: 0 4px;
}

.detail-meta {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 10px;
	margin-bottom: 16px;
}

.meta-item {
	font-size: 13px;
	color: var(--notice-slate);
}

.detail-content {
	padding: 16px;
	background: var(--notice-surface);
	border: 1px solid var(--notice-hairline);
	border-radius: 8px;
	line-height: 1.6;
	color: var(--notice-charcoal);
	white-space: pre-wrap;
	margin-bottom: 12px;
}

.detail-link {
	font-size: 14px;
	color: var(--notice-primary);
}

.comments-block {
	margin-top: 24px;
	padding-top: 20px;
	border-top: 1px solid var(--notice-hairline);
}

.comments-title {
	margin: 0 0 12px;
	font-size: 15px;
	font-weight: 600;
	color: var(--notice-charcoal);
}

.comments-list {
	list-style: none;
	padding: 0;
	margin: 0 0 16px;
}

.comment-item {
	display: flex;
	gap: 12px;
	padding: 12px 0;
	border-bottom: 1px solid var(--notice-hairline);
}

.comment-item:last-child {
	border-bottom: none;
}

.comment-body {
	flex: 1;
	min-width: 0;
}

.comment-head {
	display: flex;
	align-items: center;
	gap: 8px;
	flex-wrap: wrap;
	margin-bottom: 6px;
}

.comment-author {
	font-weight: 600;
	font-size: 14px;
	color: var(--notice-charcoal);
}

.comment-time {
	font-size: 12px;
	color: var(--notice-slate);
}

.comment-text {
	margin: 0;
	font-size: 14px;
	line-height: 1.5;
	color: var(--notice-charcoal);
}

.comment-compose {
	margin-top: 12px;
}

.compose-submit {
	margin-top: 10px;
}

.unread-list {
	display: flex;
	flex-direction: column;
	gap: 12px;
}

.unread-card {
	padding: 14px 16px;
	border: 1px solid var(--notice-hairline);
	border-radius: 10px;
	cursor: pointer;
	transition: border-color 0.2s, box-shadow 0.2s;
	background: #fff;
}

.unread-card:hover {
	border-color: var(--notice-primary);
	box-shadow: 0 4px 12px rgba(86, 69, 212, 0.12);
}

.unread-card h4 {
	margin: 0 0 8px;
	font-size: 16px;
	color: var(--notice-charcoal);
}

.unread-excerpt {
	margin: 0 0 10px;
	font-size: 14px;
	color: var(--notice-slate);
	display: -webkit-box;
	-webkit-line-clamp: 2;
	-webkit-box-orient: vertical;
	overflow: hidden;
}

.unread-foot {
	display: flex;
	justify-content: space-between;
	font-size: 12px;
	color: var(--notice-slate);
}

:deep(.notice-table .el-table__header th) {
	background: var(--notice-surface) !important;
	color: var(--notice-charcoal);
	font-weight: 600;
}
</style>
