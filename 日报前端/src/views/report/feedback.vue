<template>
	<div class="feedback-container layout-pd">
		<el-card shadow="hover">
			<template #header>
				<div class="card-header">
					<span>下属问题反馈</span>
					<el-button type="primary" size="small" @click="loadList" :loading="loading">刷新</el-button>
				</div>
			</template>
			<el-alert
				v-if="!canAccess"
				title="仅直属上级可查看本页面；普通员工无法查看他人反馈。"
				type="warning"
				show-icon
				:closable="false"
				class="mb15"
			/>
			<el-table v-else :data="tableData" border v-loading="loading" empty-text="暂无下属提交的反馈">
				<el-table-column prop="submitterName" label="姓名" width="100" />
				<el-table-column prop="submitterNt" label="NT账号" width="120" />
				<el-table-column prop="department" label="部门" width="140" />
				<el-table-column prop="title" label="标题" min-width="160" show-overflow-tooltip />
				<el-table-column prop="content" label="反馈内容" min-width="220" show-overflow-tooltip />
				<el-table-column prop="status" label="状态" width="100">
					<template #default="{ row }">
						<el-tag :type="row.status === 1 ? 'success' : 'warning'">
							{{ row.status === 1 ? '已处理' : '待处理' }}
						</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="createdAt" label="提交时间" width="170" />
				<el-table-column label="操作" width="120" fixed="right">
					<template #default="{ row }">
						<el-button
							v-if="row.status !== 1"
							type="primary"
							link
							size="small"
							@click="onHandle(row)"
						>
							标记已处理
						</el-button>
					</template>
				</el-table-column>
			</el-table>
		</el-card>
	</div>
</template>

<script setup lang="ts" name="feedback">
import { onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useReportApi } from '/@/api/report/index';

const useReport = useReportApi();
const loading = ref(false);
const canAccess = ref(true);
const tableData = ref<any[]>([]);

const loadAccess = async () => {
	const res = await useReport.problemFeedbackCanAccess();
	if (res.code === 200) {
		canAccess.value = !!res.data?.canAccess;
	}
};

const loadList = async () => {
	if (!canAccess.value) return;
	loading.value = true;
	try {
		const res = await useReport.problemFeedbackList();
		if (res.code === 200) {
			tableData.value = res.data || [];
		}
	} finally {
		loading.value = false;
	}
};

const onHandle = async (row: { id: number }) => {
	try {
		const { value } = await ElMessageBox.prompt('可选：填写处理备注', '标记已处理', {
			confirmButtonText: '确定',
			cancelButtonText: '取消',
			inputPlaceholder: '处理说明',
		});
		const res = await useReport.problemFeedbackHandle(row.id, value || '');
		if (res.code === 200) {
			ElMessage.success('已标记为已处理');
			await loadList();
		}
	} catch {
		/* 用户取消 */
	}
};

onMounted(async () => {
	await loadAccess();
	await loadList();
});
</script>

<style scoped lang="scss">
.feedback-container {
	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	.mb15 {
		margin-bottom: 15px;
	}
}
</style>
