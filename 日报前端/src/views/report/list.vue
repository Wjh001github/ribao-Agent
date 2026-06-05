<template>
	<div class="table-demo-container layout-padding">
		<div class="table-demo-padding layout-padding-view layout-padding-auto">
			<div class="months-title">{{ department }} {{ state.tableData.date[0] }} 至 {{ state.tableData.date[1] }} 日报情况</div>

			<TableSearch :search="state.tableData.search" @search="onSearch" :date="state.tableData.date" @childDateResponse="handleDateResponse" />
			<Table
				ref="tableRef"
				v-bind="state.tableData"
				class="table-demo"
				@pageChange="onTablePageChange"
				@sortHeader="onSortHeader"
				@row-click="rowClick"
			/>
		</div>
		<el-drawer v-model="drawerVisible" :show-close="false" size="50%">
			<template #header="{ close, titleId, titleClass }">
				<h4 :id="titleId" :class="titleClass">{{ currentUserName }}（{{ currentNtNumber }}）日报情况</h4>
				<el-button type="primary" @click="load()" link>再看五条</el-button>
				<el-button type="danger" @click="close" link> 关闭 </el-button>
			</template>
			<div
				v-infinite-scroll="load"
				class="infinite-list"
				style="overflow: auto"
				v-if="state2.tableData.data.length"
				infinite-scroll-distance="50"
				infinite-scroll-delay="300"
				infinite-scroll-immediate="false"
			>
				<el-card shadow="hover" v-for="(i, k) in state2.tableData.data" :key="k" class="infinite-list-item mt15">
					<template #header>
						<div class="card-top-header">
							<span>
								{{ i.dailyReport.jobDate }} 工作耗时：
								<el-tag effect="dark" type="primary">{{ i.dailyWorkDetailList.reduce((acc: any, item: any) => acc + item.jobDuration, 0) }}</el-tag>
								小时
							</span>
						</div>
					</template>
					<el-table ref="tableRefDetails" :data="i.dailyWorkDetailList" border class="module-table-uncollected">
						<el-table-column
							v-for="(item, index) in state2.tableData.header"
							:key="index"
							show-overflow-tooltip
							:prop="item.prop"
							:width="item.width"
							:label="item.label"
							align="center"
						>
						</el-table-column>
					</el-table>

					<!-- <div v-if="ReportTotalTime" class="btm-btm-edit"><el-button type="primary" @click="editReport">修改</el-button></div> -->
				</el-card>
			</div>
			<div v-else style="display: flex; justify-content: center; line-height: 40px">暂无数据</div>
		</el-drawer>
	</div>
</template>

<script setup lang="ts" name="makeTableDemo">
import { defineAsyncComponent, reactive, ref, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { useRoute } from 'vue-router';
const useReport = useReportApi();
// 定义变量内容
const route = useRoute();
import { formatDate, getMonthDay } from '/@/utils/formatTime';
const drawerVisible = ref(false);
// 引入组件
const Table = defineAsyncComponent(() => import('/@/components/table/index.vue'));
const TableSearch = defineAsyncComponent(() => import('/@/views/make/tableDemo/reportsearch.vue'));
const department = ref('');
const monthDays = ref(0);
// 定义变量内容
const tableRef = ref<RefType>();
const tableRefDetails = ref();
const state = reactive<RePortTableState>({
	tableData: {
		// 列表数据（必传）
		data: [],
		// 表头内容（必传，注意格式）
		header: [
			{ key: 'deptName', colWidth: '120', title: '部门', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'name', colWidth: '100', title: '姓名', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'ntNumber', colWidth: '100', title: '账户', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'jobNumber', colWidth: '80', title: '工号', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'jobDate', colWidth: '120', title: '日期', type: 'text', isCheck: true, align: 'center' },
			{ key: 'content', colWidth: '150', title: '工作类型', type: 'text', isCheck: true, align: 'center' },
			{ key: 'jobDuration', colWidth: '80', title: '时长', type: 'text', isCheck: true, align: 'center' },
			{ key: 'completionStatus', colWidth: '110', title: '完成百分比', type: 'text', isCheck: true, align: 'center' },
			{ key: 'jobDescribe', colWidth: '', title: '工作内容', type: 'text', isCheck: true },
			{ key: 'weightDuration', colWidth: '100', title: '加权时长', type: 'text', isCheck: true, align: 'center' },
			// { key: 'totalDuration', colWidth: '100', title: '总时长', type: 'text', isCheck: true , align:"center"},
			// { key: 'totalWeightDuration', colWidth: '120', title: '总加权时长', type: 'text', isCheck: true , align:"center"},
			{ key: 'processStatus', colWidth: '100', title: '查阅状态', type: 'text', isCheck: true, align: 'center' },
			{ key: 'processComments', colWidth: '100', title: '查阅意见', type: 'text', isCheck: true, align: 'center' },
			{ key: 'correlationdmp', colWidth: '120', title: '是否关联DMP', type: 'text', isCheck: true, align: 'center' },
		],

		// 配置项（必传）
		config: {
			total: 0, // 列表总数
			loading: true, // loading 加载
			isBorder: true, // 是否显示表格边框
			isSerialNo: true, // 是否显示表格序号
			isSelection: true, // 是否显示表格多选
			isOperate: false, // 是否显示表格操作栏
		},
		// 搜索表单，动态生成（传空数组时，将不显示搜索，注意格式）
		search: [
			{ label: '人员信息', prop: 'name', placeholder: '请输入姓名或账户或工号', required: false, type: 'input' },
			{ label: '日期', prop: 'jobDate', placeholder: '请选择', required: false, type: 'date', width: '6' },
			{ label: '内容描述', prop: 'jobDescribe', placeholder: '请输入内容', required: false, type: 'input' },
			{
				label: '填报情况',
				prop: 'status',
				placeholder: '请选择填报情况',
				required: false,
				type: 'select',

				options: [
					{ value: '0', label: '已填' },
					{ value: '1', label: '未填' },
				],
			},
		],
		// 搜索参数（不用传，用于分页、搜索时传给后台的值，`getTableData` 中使用）
		param: {
			pageNum: 1,
			pageSize: 20,
		},
		// 打印标题
		printName: '日报数据打印',
		date: [],
		department: '',
		name: '',
		jobDescribe: '',
	},
});

const state2 = reactive<TableRulesState>({
	tableData: {
		data: [],
		header: [
			{ prop: 'content', width: '180', label: '工作类型', type: 'input' },
			{ prop: 'jobDuration', width: '130', label: '耗时(单位小时)', type: 'input' },
			{ prop: 'completionStatus', width: '130', label: '完成度(单位%)', type: 'input' },
			{ prop: 'jobDescribe', width: '', label: '工作内容', type: 'textarea' },
		],
		option: [],
	},
});

const count = ref(0);
const loading = ref(true);
const currentNtNumber = ref('');
const currentUserName = ref('');
const load = async () => {
	if (loading.value) {
		count.value += 5;
		await xiangqingALL(count.value, currentNtNumber.value);
	} else {
		return false;
	}
};

const handleDateResponse = (response: any) => {
	console.log(response);
	state.tableData.date = response;
};
const rowClick = (row: any) => {
	drawerVisible.value = true;
	currentNtNumber.value = row.ntNumber;
	currentUserName.value = row.name;
	state2.tableData.data = [];
	if (row.content != '') {
		xiangqingALL(0, row.ntNumber);
	}
	console.log(row);
};

// 获取当天数据
const xiangqingALL = (limit?: number, ntNumber?: string) => {
	useReport
		.getDailyReportByDateAndNt({
			ntNumber: ntNumber,
			// ntNumber: 'tianfeng',
			limit: limit ? limit : 0,
		})
		.then((res) => {
			if (res.data.length > 0) {
				res.data.forEach((item: any) => {
					state2.tableData.data.push(item);
				});
			} else {
				loading.value = false;
				ElMessage({
					type: 'warning',
					message: '已经没有数据了！',
				});
			}
		})
		.catch(() => {
			loading.value = false;
		});
};
// 初始化列表数据
const getTableData = (startDate?: string, endDate?: string, page?: number, pageSize?: number, content?: String, name?: String, status?: String) => {
	state.tableData.config.loading = true;
	state.tableData.data = [];
	useReport
		.queryReports({
			startDate: startDate,
			endDate: endDate,
			deptName: department.value == '整体项目' ? '区域' : department.value,
			queryName: name,
			jobDescribe: content,
			page: page,
			pageSize: pageSize,
			status: status,
		})
		.then((res) => {
			state.tableData.config.loading = false;
			state.tableData.data = [];
			state.tableData.data = res.data.dailyReportList;
			state.tableData.data.forEach((item: any) => {
				if (item.processStatus == 0) {
					item.processStatus = '未查阅';
					item.processComments = '';
				} else if (item.processStatus == 1) {
					item.processStatus = '已查阅';
				}
			});
			state.tableData.config.total = res.data.total;
			console.log(res);
		})
		.catch(() => {
			state.tableData.config.loading = false;
		});

	// 数据总数（模拟，真实从接口取）
};
// 搜索点击时表单回调
let reportStatus = ref('0');
const onSearch = (data: EmptyObjectType) => {
	state.tableData.name = data.name;
	state.tableData.jobDescribe = data.jobDescribe;
	reportStatus.value = data.status;
	state.tableData.param = Object.assign({}, state.tableData.param, { ...data });
	// tableRef.value.clearSelection();
	tableRef.value.pageReset();

	// getTableData(data.jobDate[0], data.jobDate[1], 1, 20,data.jobDescribe,data.name);
};

// // 分页改变时回调
// const onTablePagesizeChange = (page: TableDemoPageType) => {
// 	state.tableData.param.pageNum = page.pageNum;
// 	state.tableData.param.pageSize = page.pageSize;
// 	// getTableData();
// 	getTableData(
// 		state.tableData.date[0].toString(),
// 		state.tableData.date[1].toString(),
// 		page.pageNum,
// 		page.pageSize,
// 		state.tableData.content,
// 		state.tableData.name
// 	);
// 	console.log('分页页面回调', page);
// };
// 分页改变时回调
const onTablePageChange = (page: TableDemoPageType) => {
	state.tableData.param.pageNum = page.pageNum;
	state.tableData.param.pageSize = page.pageSize;
	// getTableData();
	getTableData(
		state.tableData.date[0].toString(),
		state.tableData.date[1].toString(),
		1,
		page.pageSize * page.pageNum,
		state.tableData.jobDescribe,
		state.tableData.name,
		reportStatus.value
	);
	// console.log('分页改变时回调', page);
};
// 拖动显示列排序回调
const onSortHeader = (data: TableHeaderType[]) => {
	state.tableData.header = data;

	// console.log('拖动显示列排序回调');
};
// 页面加载时
onMounted(() => {
	if (typeof route.query.name === 'string') {
		department.value = route.query.name;
	}
	if (typeof route.query.date === 'string') {
		state.tableData.date = [route.query.date, route.query.date];
	}
	// console.log(JSON.stringify(route.query.));
	// monthDays.value = getMonthDay(parseInt(formatDate(new Date(date.value), 'YYYY')), parseInt(formatDate(new Date(date.value), 'mm')));
	getTableData(state.tableData.date[0].toString(), state.tableData.date[1].toString(), 1, 20, '', '', '0');
});
</script>

<style scoped lang="scss">
.table-demo-container {
	.table-demo-padding {
		padding: 15px;
		.table-demo {
			flex: 1;
			overflow: hidden;
		}
		.months-title {
			line-height: 40px;
			border-bottom: 1px solid #ddd;
			margin-bottom: 20px;
			align-items: center;
			display: flex;
			padding-bottom: 10px;
			font-weight: 600;
			font-size: large;
			color: #333;
		}
	}
}

.infinite-list-item {
	margin: 10px;
	color: var(--el-color-primary);
}
infinite-list-item + .list-item {
	margin-top: 10px;
}
</style>
