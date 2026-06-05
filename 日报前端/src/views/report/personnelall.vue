<template>
	<div class="home-container layout-pd">
		<el-card shadow="hover" class="report">
			<div class="report-header">
				<el-radio-group v-model="radio1" size="large" @change="radioChange">
					<el-radio-button label="昨天" value="yesterday" />
					<el-radio-button label="今天" value="today" />
					<el-radio-button label="自定义时间" value="c" />
				</el-radio-group>

				<el-date-picker
					v-model="calendarValue"
					type="date"
					placeholder="自定义日期"
					format="YYYY-MM-DD"
					value-format="YYYY-MM-DD"
					style="margin-left: 20px"
					ref="datePicker"
					@change="handleDateChange"
				/>
				<div class="count">填报情况<strong>（ {{ auditList2.data.reduce((acc, item) => acc + (item.status === 1 ? 1 : 0), 0)}} / {{ auditList2.data.length }} ）</strong></div>
			</div>
			<el-row :gutter="15" class="personnel-list">
				<el-col :xs="24" :sm="12" :md="4" :lg="2" :xl="2" class="" v-for="(item, key) in auditList2.data" :key="key" @click="showReport(item)">
					<div class="flex-warp-item">
						<span class="name">{{ item.name }}</span>
						<el-tag v-if="item.status != 0" size="small" effect="dark" type="primary">已提交</el-tag>
					</div>
				</el-col>
			</el-row>
			<!-- <div @click="xiangqing(data.day)" class="calendar-cell">
						<p :class="data.isSelected ? 'is-selected' : ''">
							<span>{{ data.day.split('-').slice(1).join('-') }}</span>
							<span> {{ data.isSelected ? '✔️' : '' }}</span>
						</p>
						<div class="el-calendar-day__bottom flex gap-2" v-for="item in auditList.data">
							<el-tag v-if="item.date == data.day" size="small" effect="dark" type="primary">已提交</el-tag>
							<el-tag v-if="item.date == data.day && item.audit == 1" size="small" effect="dark" type="success">已审阅</el-tag>
						</div>
					</div> -->
		</el-card>

		<el-drawer v-model="drawer" :show-close="false" :size="600">
			<template #header="{ close, titleId, titleClass }">
				<h4 :id="titleId" :class="titleClass">{{ name }}({{ ntNumber }})</h4>
				<el-icon class="el-icon--left" @click="close"><CircleCloseFilled /></el-icon>
			</template>
			<div class="card-top-header">
				<span>
					{{ calendarValue }} 工作耗时：
					<el-tag effect="dark" type="primary" size="small">
						{{ state.tableData.data.reduce((acc: any, item: any) => acc + item.jobDuration, 0) }}
					</el-tag>
					小时
				</span>
			</div>

			<el-table ref="tableRef" :data="state.tableData.data" border class="module-table-uncollected">
				<el-table-column
					v-for="(item, index) in state.tableData.header"
					:key="index"
					show-overflow-tooltip
					:prop="item.prop"
					:width="item.width"
					:label="item.label"
				>
					<template v-slot="scope">
						<el-form-item :prop="`data.${scope.$index}.${item.prop}`">
							<el-input v-model.number="scope.row[item.prop]" v-if="item.type === 'input'" disabled> </el-input>
							<el-input v-else-if="item.type === 'textarea'" v-model="scope.row[item.prop]" type="textarea" disabled> </el-input>
						</el-form-item>
					</template>
				</el-table-column>
			</el-table>
		</el-drawer>
	</div>
</template>

<script setup lang="ts" name="home">
import { reactive, onMounted, ref, watch, nextTick, onActivated, markRaw } from 'vue';
import { useRouter } from 'vue-router';
import { useThemeConfig } from '/@/stores/themeConfig';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { ElMessage, ElMessageBox } from 'element-plus';
import { CirclePlus, Edit, Minus, CircleCloseFilled } from '@element-plus/icons-vue';
import type { FormInstance, ElDatePicker } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { formatDate, isWithinSevenDaysFromToday, isDaysFromToday, getYestday } from '/@/utils/formatTime';
const useReport = useReportApi();
import { Local } from '/@/utils/storage';
import type { CalendarDateType, CalendarInstance } from 'element-plus';

const router = useRouter();
// 定义变量内容
const drawer = ref(false);
const ReportTotalTime = ref(0);
const radio1 = ref('today');
let calendarValue = ref(formatDate(new Date(), 'YYYY-mm-dd'));
let ntNumber = ref('');
let name = ref('');
const showReport = (item: any) => {
	console.log(item);
	ntNumber.value = item.ntNumber;
	name.value = item.name;
	xiangqing(calendarValue.value, ntNumber.value);
	drawer.value = true;
};

const state = reactive<TableRulesState>({
	tableData: {
		data: [],
		header: [
			{ prop: 'content', width: '130', label: '工作类型', type: 'input' },
			{ prop: 'jobDuration', width: '130', label: '耗时(单位小时)', type: 'input' },
			{ prop: 'completionStatus', width: '130', label: '完成度(单位%)', type: 'input' },
			{ prop: 'jobDescribe', width: '', label: '工作内容', type: 'textarea' },
		],
		option: [],
	},
});

const auditList = reactive<auditList>({
	data: [],
	dailyWorkDetailList: [],
});
const auditList2 = reactive<auditList>({
	data: [],
	dailyWorkDetailList: [],
});

interface DatePickerInstance {
	focus(): void;
}
const calendar = ref<CalendarInstance>();
const datePicker = ref<DatePickerInstance | null>(null);
const radioChange = (day: string) => {
	if (day == 'c') {
		if (datePicker.value) {
			datePicker.value.focus();
		}
	} else if (day == 'today') {
		calendarValue.value = formatDate(new Date(), 'YYYY-mm-dd');
		getLowerList();
	} else {
		calendarValue.value = getYestday();
		getLowerList();
	}
};
const handleDateChange = (day: Date) => {
	if (isDaysFromToday(new Date(day))) {
		ElMessage.warning('只能选择今天之前的日期');
		return;
	} else {
		calendarValue.value = day.toString();
		getLowerList();
	}
};

// 获取当天数据
const xiangqing = (day: string, ntNumber: string) => {
	const isTrue = isWithinSevenDaysFromToday(new Date(day));
	useReport
		.getDailyReportByDateAndNt({
			date: day,
			ntNumber: ntNumber,
		})
		.then((res) => {
			if (res.code == 200 && res.data.length > 0) {
				state.tableData.data.length = 0;
				res.data[0].dailyWorkDetailList.forEach((item: any) => {
					ReportTotalTime.value += parseFloat(item.jobDuration);
					state.tableData.data.push(item);
				});
			} else {
				state.tableData.data.length = 0;
			}
		});
};

const getLowerList = () => {
	useReport
		.getAllLowers({
			date: calendarValue.value,
			// ntNumber: 'xiongzl',
			ntNumber: Local.get('user').userName,
		})
		.then((res) => {
			if (res.code == 200 && res.data != null) {
				auditList2.data.length = 0;
				res.data.forEach((item: any) => {
					auditList2.data.push({
						id: item.employee.id,
						jobNumber: item.employee.jobNumber,
						name: item.employee.name,
						ntNumber: item.employee.ntNumber,
						phone: item.employee.phone,
						postId: item.employee.postId,
						reviewerId: item.employee.reviewerId,
						status: item.status,
					});
					
				});
				lowerNtNumber.value = auditList2.data[0].ntNumber.toString();
			}
			console.log(res.data);
		});
};
interface auditLists {
	date: string;
	audit: boolean;
}

let lowerNtNumber = ref('');
// 获取月份数据
// const getMonthDate = (year: string, month: string, ntNumber: string) => {
// 	//#region 获取分类列表
// 	useReport
// 		.getDailyReportDatesByMonthAndNt({
// 			year: year,
// 			month: month,
// 			ntNumber: ntNumber,
// 		})
// 		.then((res) => {
// 			if (res.code == 200) {
// 				auditList.data.length = 0;
// 				res.data.forEach((item: auditLists) => {
// 					auditList.data.push({
// 						date: item.date,
// 						audit: item.audit,
// 					});
// 				});
// 			}
// 		});

// 	//#endregion
// };
// 页面加载时
onMounted(async () => {
	getLowerList();
	// getMonthDate(formatDate(new Date(calendarValue.value), 'YYYY'), formatDate(new Date(calendarValue.value), 'mm'), lowerNtNumber.value);
	// getMonthDate(formatDate(new Date(), 'YYYY'), formatDate(new Date(), 'mm'));
	// xiangqing(formatDate(new Date(), 'YYYY-mm-dd'));
});

// 由于页面缓存原因，keep-alive
onActivated(() => {});
</script>

<style scoped lang="scss">
$homeNavLengh: 8;
.home-container {
	overflow: hidden;
	.report-header {
		display: flex;
		align-items: center;
		.picker-option {
			margin-left: 20px !important;
		}
		.count {
			margin-left: 20px;
		}
	}
	.personnel-list {
		margin: 20px;
		border: 1px solid #e4e7ed;
		.flex-warp-item {
			display: flex;
			flex-flow: column;
			align-items: center;
			.name {
				margin-bottom: 10px;
			}
		}
		& > div {
			border: 1px solid #e4e7ed;
			padding: 30px 20px;
		}
	}

	.card-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
	}
	.demo-tabs > .el-tabs__content {
		padding: 32px;
		color: #6b778c;
		font-size: 32px;
		font-weight: 600;
	}
	.calendar-cell {
		width: 100%;
		height: 100%;
	}
	:deep(.el-calendar__body) {
		padding: 12px 0 35px;
	}
	.card-top-header {
		display: flex;
		justify-content: space-between;
		align-items: center;
		padding: 0 10px;
		height: 40px;
	}

	.is-selected {
		display: flex;
		justify-content: space-between;
	}
	:deep(.el-calendar-day__bottom) {
		flex-flow: column-reverse;
		span {
			display: flex;
			max-width: 60px;
			margin: 2px 0;
		}
	}

	.cell.current .text {
		background: #626aef;
		color: #fff;
	}
}
</style>
