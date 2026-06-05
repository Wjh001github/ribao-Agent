<template>
	<div class="ios-page reimbursement-page layout-pd">
		<el-card class="ios-hero" shadow="never">
			<div class="ios-hero-row">
				<div>
					<h1 class="ios-hero-title">报销单管理</h1>
					<p class="ios-hero-sub">差旅与招待报销 · 审核进度一目了然</p>
				</div>
				<el-button type="primary" round @click="handleAdd">新增报销单</el-button>
			</div>
			<div class="ios-stat-row">
				<div class="ios-stat ios-stat--violet">
					<span class="ios-stat-label">全部</span>
					<span class="ios-stat-num">{{ tableData.length }}</span>
				</div>
				<div class="ios-stat ios-stat--orange">
					<span class="ios-stat-label">待报销</span>
					<span class="ios-stat-num">{{ countByState(0) }}</span>
				</div>
				<div class="ios-stat ios-stat--cyan">
					<span class="ios-stat-label">已报销</span>
					<span class="ios-stat-num">{{ countByState(1) }}</span>
				</div>
				<div class="ios-stat ios-stat--pink">
					<span class="ios-stat-label">已拒绝</span>
					<span class="ios-stat-num">{{ countByState(2) }}</span>
				</div>
			</div>
		</el-card>

		<el-card class="ios-panel" shadow="hover">
			<div class="ios-toolbar">
				<el-input
					v-model="searchQuery"
					clearable
					placeholder="搜索姓名、NT 或状态（0/1/2）"
					class="search-input"
					@input="handleSearch"
				/>
			</div>
			<el-table :data="filteredTableData" class="reimb-table" stripe border v-loading="loading">
				<el-table-column prop="lapId" label="ID" width="72" />
				<el-table-column prop="name" label="报销人" width="100" />
				<el-table-column prop="reimbursementContent" label="报销内容" min-width="160" show-overflow-tooltip />
				<el-table-column prop="startTime" label="开始时间" width="168" />
				<el-table-column prop="ntNumber" label="NT" width="100" />
				<el-table-column prop="reviewerName" label="审核人" width="100">
					<template #default="{ row }">{{ row.reviewerName || '—' }}</template>
				</el-table-column>
				<el-table-column prop="deptName" label="部门" width="130">
					<template #default="{ row }">{{ row.deptName || '—' }}</template>
				</el-table-column>
				<el-table-column label="状态" width="100" align="center">
					<template #default="{ row }">
						<el-tag :type="getButtonColor(row.lapState)" size="small" effect="dark" round>
							{{ formatLapState(row.lapState) }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="160" fixed="right" align="center">
					<template #default="scope">
						<el-button type="primary" link size="small" @click="handleEdit(scope.$index, scope.row)">编辑</el-button>
						<el-button type="danger" link size="small" @click="handleDelete(scope.$index, scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>
		</el-card>

		<el-dialog :title="detailDialogTitle" v-model="detailDialogVisible" width="520px" class="ios-dialog">
			<el-form :model="detailForm" label-width="100px">
				<el-form-item label="报销人"><el-input v-model="detailForm.name" disabled /></el-form-item>
				<el-form-item label="内容"><el-input v-model="detailForm.reimbursementContent" type="textarea" disabled /></el-form-item>
				<el-form-item label="审核人"><el-input v-model="detailForm.reviewerName" disabled /></el-form-item>
				<el-form-item label="部门"><el-input v-model="detailForm.deptName" disabled /></el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="detailDialogVisible = false">关闭</el-button>
			</template>
		</el-dialog>

		<el-dialog :title="dialogTitle" v-model="dialogVisible" width="520px" class="ios-dialog">
			<el-form :model="form" label-width="100px" label-position="top">
				<el-form-item label="报销人姓名"><el-input v-model="form.name" /></el-form-item>
				<el-form-item label="NT账号"><el-input v-model="form.ntNumber" /></el-form-item>
				<el-form-item label="报销内容"><el-input v-model="form.reimbursementContent" type="textarea" :rows="3" /></el-form-item>
				<el-form-item label="报销状态">
					<el-select v-model="form.lapState" style="width: 100%">
						<el-option label="未报销" :value="0" />
						<el-option label="已报销" :value="1" />
						<el-option label="拒绝报销" :value="2" />
					</el-select>
				</el-form-item>
				<el-form-item label="操作类型"><el-input v-model="form.action" /></el-form-item>
				<el-form-item label="审核人"><el-input v-model="form.reviewerName" disabled /></el-form-item>
				<el-form-item label="部门"><el-input v-model="form.deptName" disabled /></el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="dialogVisible = false">取消</el-button>
				<el-button type="primary" @click="handleSubmit">确定</el-button>
			</template>
		</el-dialog>

		<el-dialog :title="reviewDialogTitle" v-model="reviewDialogVisible" width="400px">
			<p>请选择审核操作</p>
			<template #footer>
				<el-button @click="reviewDialogVisible = false">取消</el-button>
				<el-button type="danger" @click="handleReject">拒绝</el-button>
				<el-button type="success" @click="handleApprove">通过</el-button>
			</template>
		</el-dialog>
	</div>
</template>

<script lang="ts">
import { defineComponent, ref, reactive, onMounted } from 'vue';
import { useReportApi } from '/@/api/report';
import { ElMessageBox, ElMessage } from 'element-plus';
import dayjs from 'dayjs';
import { Local } from '/@/utils/storage';

export default defineComponent({
	name: 'Reimbursement',
	setup() {
		const reportApi = useReportApi();
		const tableData = ref<LapInfo[]>([]);
		const filteredTableData = ref<LapInfo[]>([]);
		const loading = ref(false);
		const dialogVisible = ref(false);
		const dialogTitle = ref('');
		const reviewDialogVisible = ref(false);
		const reviewDialogTitle = ref('审核报销单');
		const currentLapId = ref<number | null>(null);
		const detailDialogVisible = ref(false);
		const detailDialogTitle = ref('报销详情');
		const detailForm = reactive<LapInfo>({
			lapId: 0,
			name: '',
			ntNumber: '',
			lapState: 0,
			action: '',
			startTime: '',
			endTime: '',
			duration: 0,
			reviewerId: 0,
			postId: 0,
			reviewerName: '',
			deptName: '',
			reimbursementContent: '',
		});
		const form = reactive<LapInfo>({
			lapId: 0,
			name: '',
			ntNumber: '',
			lapState: 0,
			action: '',
			startTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
			endTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
			duration: 0,
			reviewerId: 0,
			postId: 0,
			reviewerName: '',
			deptName: '',
			reimbursementContent: '',
		});
		const searchQuery = ref('');
		const userRole = ref('');
		const ntNumber = Local.get('user')?.userName || '';

		const countByState = (state: number) => tableData.value.filter((r) => r.lapState === state).length;

		const enrichReviewer = async (lap: LapInfo) => {
			if (!lap.reviewerId || !lap.postId) return;
			try {
				const res = await reportApi.getReviewerNameAndDeptName(String(lap.reviewerId), String(lap.postId));
				if (res.code === 200 && res.data) {
					lap.reviewerName = res.data.reviewer_name;
					lap.deptName = res.data.department_name;
				}
			} catch {
				/* 单条配置异常不弹窗 */
			}
		};

		const fetchUserRole = async () => {
			try {
				const response = await reportApi.getPostByNtNumber(ntNumber);
				const pos = response.data?.position ?? response.data?.data?.position;
				userRole.value = pos || '';
			} catch {
				userRole.value = '';
			}
		};

		const fetchData = async () => {
			loading.value = true;
			try {
				let response;
				if (['项目经理', '项目管理', '区域', '技术经理', '部门经理'].includes(userRole.value)) {
					response = await reportApi.getAllLaps();
				} else {
					response = await reportApi.getLapByNtNumber(ntNumber);
				}
				const laps: LapInfo[] = response.data || [];
				await Promise.all(laps.map((lap) => enrichReviewer(lap)));
				tableData.value = laps;
				filteredTableData.value = laps;
			} catch {
				ElMessage.error('获取报销单失败');
			} finally {
				loading.value = false;
			}
		};

		const fillDefaultReviewer = async () => {
			const user = Local.get('user') || {};
			form.reviewerId = 1;
			form.reviewerName = '张伟';
			form.deptName =
				user.dept === '技术经理' || !user.dept ? '技术研发部' : user.dept;
			try {
				const postRes = await reportApi.getPostByNtNumber(user.userName);
				const row = postRes.data?.data ?? postRes.data;
				if (row?.department) form.deptName = row.department;
				/* post_id 用报销人自己的岗位，供后端关联部门名 */
				form.postId = user.userName === 'zhangwei' ? 3 : 1;
			} catch {
				form.postId = 3;
			}
		};

		const handleAdd = async () => {
			dialogTitle.value = '新增报销单';
			const user = Local.get('user') || {};
			form.lapId = 0;
			form.name = user.name || '';
			form.ntNumber = user.userName || '';
			form.lapState = 0;
			form.action = '差旅报销';
			form.startTime = dayjs().format('YYYY-MM-DD HH:mm:ss');
			form.endTime = dayjs().format('YYYY-MM-DD HH:mm:ss');
			form.duration = 0;
			form.reimbursementContent = '';
			await fillDefaultReviewer();
			if (user.userName) {
				try {
					const postRes = await reportApi.getPostByNtNumber(user.userName);
					const dept = postRes.data?.department ?? postRes.data?.data?.department;
					if (dept) form.deptName = dept;
				} catch {
					/* ignore */
				}
			}
			dialogVisible.value = true;
		};

		const handleEdit = (_index: number, row: LapInfo) => {
			dialogTitle.value = '编辑报销单';
			Object.assign(form, {
				...row,
				startTime: dayjs(row.startTime).format('YYYY-MM-DD HH:mm:ss'),
				endTime: dayjs(row.endTime).format('YYYY-MM-DD HH:mm:ss'),
			});
			dialogVisible.value = true;
		};

		const handleDelete = async (_index: number, row: LapInfo) => {
			try {
				await ElMessageBox.confirm('确定要删除此报销单吗？', '提示', { type: 'warning' });
				await reportApi.deleteLap(row.lapId);
				await fetchData();
				ElMessage.success('删除成功');
			} catch (e) {
				if (e !== 'cancel') ElMessage.error('删除失败');
			}
		};

		const handleSubmit = async () => {
			try {
				form.startTime = dayjs(form.startTime).format('YYYY-MM-DD HH:mm:ss');
				form.endTime = dayjs(form.endTime).format('YYYY-MM-DD HH:mm:ss');
				if (!form.reviewerId || !form.postId) {
					ElMessage.warning('审核人信息未配置完整');
					return;
				}
				if (form.lapId === 0) {
					await reportApi.addLap(form);
					ElMessage.success('新增成功');
				} else {
					await reportApi.updateLap(form);
					ElMessage.success('更新成功');
				}
				dialogVisible.value = false;
				await fetchData();
			} catch {
				ElMessage.error('操作失败');
			}
		};

		const handleSearch = () => {
			const q = searchQuery.value.trim().toLowerCase();
			if (!q) {
				filteredTableData.value = tableData.value;
				return;
			}
			filteredTableData.value = tableData.value.filter((row) => {
				return (
					row.name?.toLowerCase().includes(q) ||
					row.ntNumber?.toLowerCase().includes(q) ||
					String(row.lapState) === q
				);
			});
		};

		const formatLapState = (lapState: number) => {
			if (lapState === 0) return '未报销';
			if (lapState === 1) return '已报销';
			if (lapState === 2) return '拒绝报销';
			return '未知';
		};

		const getButtonColor = (lapState: number) => {
			if (lapState === 0) return 'warning';
			if (lapState === 1) return 'success';
			if (lapState === 2) return 'danger';
			return 'info';
		};

		const handleReview = (lapState: number) => {
			/* 保留原审核入口占位 */
		};

		const handleApprove = async () => {
			if (currentLapId.value == null) return;
			try {
				await reportApi.updateLap({ lapId: currentLapId.value, lapState: 1 });
				ElMessage.success('已通过');
				await fetchData();
			} catch {
				ElMessage.error('操作失败');
			}
			reviewDialogVisible.value = false;
		};

		const handleReject = async () => {
			if (currentLapId.value == null) return;
			try {
				await reportApi.updateLap({ lapId: currentLapId.value, lapState: 2 });
				ElMessage.success('已拒绝');
				await fetchData();
			} catch {
				ElMessage.error('操作失败');
			}
			reviewDialogVisible.value = false;
		};

		onMounted(async () => {
			await fetchUserRole();
			await fetchData();
		});

		return {
			tableData,
			filteredTableData,
			loading,
			dialogVisible,
			dialogTitle,
			form,
			handleAdd,
			handleEdit,
			handleDelete,
			handleSubmit,
			searchQuery,
			handleSearch,
			formatLapState,
			getButtonColor,
			handleReview,
			detailDialogVisible,
			detailDialogTitle,
			detailForm,
			reviewDialogVisible,
			reviewDialogTitle,
			handleApprove,
			handleReject,
			countByState,
		};
	},
});

interface LapInfo {
	lapId: number;
	name: string;
	ntNumber: string;
	lapState: number;
	action: string;
	startTime: string;
	endTime: string;
	duration: number;
	reviewerId: number;
	postId: number;
	reviewerName?: string;
	deptName?: string;
	reimbursementContent?: string;
}
</script>

<style scoped lang="scss">
@use './styles/ios-vibrant.scss';

.reimbursement-page {
	min-height: 100%;
}

.ios-hero-row {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
	flex-wrap: wrap;
	gap: 12px;
}

.ios-stat-row {
	display: flex;
	flex-wrap: wrap;
	gap: 10px;
	margin-top: 16px;
}

.search-input {
	flex: 1;
	min-width: 220px;
	max-width: 400px;
}

.reimb-table {
	width: 100%;
}
</style>
