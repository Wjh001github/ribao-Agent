<template>
	<div class="home-container layout-pd">
		<el-card shadow="hover" class="report">
			<div>
				<el-radio-group v-model="lowerNtNumber" size="large" @change="radioChange">
					<el-radio-button v-for="item in auditList2.data" :key="item" :label="item.name" :value="item.ntNumber" />
				</el-radio-group>
			</div>
			<el-calendar v-model="calendarValue" ref="calendar">
				<template #header="{ date }">
					<span></span>
					<span>
						<strong>{{ date }}</strong>
					</span>
					<el-button-group>
						<el-button size="small" @click="selectDate('prev-month')">上个月</el-button>
						<el-button size="small" @click="selectDate('today')">今天</el-button>
						<el-button size="small" @click="selectDate('next-month')">下个月</el-button>
					</el-button-group>
				</template>
				<template #date-cell="{ data }">
					<div @click="xiangqing(data.day)" class="calendar-cell">
						<p :class="data.isSelected ? 'is-selected' : ''">
							<span>{{ data.day.split('-').slice(1).join('-') }}</span>
							<span> {{ data.isSelected ? '✔️' : '' }}</span>
						</p>
						<div class="el-calendar-day__bottom flex gap-2" v-for="item in auditList.data">
							<el-tag v-if="item.date == data.day" size="small" effect="dark" type="primary">已提交</el-tag>
							<el-tag v-if="item.date == data.day && item.audit == 1" size="small" effect="dark" type="success">已查阅</el-tag>
						</div>
					</div>
				</template>
			</el-calendar>

			<el-card shadow="hover" class="mt15 report-card">
				<template #header>
					<div class="card-top-header">
						<span>
							{{ formatDate(calendarValue, 'YYYY-mm-dd') }} 工作耗时：
							<el-tag effect="dark" type="primary">
								{{ state.tableData.data.reduce((acc: any, item: any) => acc + item.jobDuration, 0) }}
								<!-- {{ ReportTotalTime }} -->
							</el-tag>
							小时
						</span>
					</div>
				</template>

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
				<!-- <div v-for="item in auditList.data" class="btm-btm-edit" :key="item.date">
					<div v-if="item.audit == 0 && item.date == formatDate(calendarValue, 'YYYY-mm-dd')" class="flex gap-2 report-textarea">
						<el-input v-model="reportTextarea" style="width: 240px" :rows="2" type="textarea" placeholder="Please input" />
						<el-button class="el-button" type="primary" @click="report(item.date)"> 已阅 </el-button>
					</div>
				</div> -->
				<div class="btm-btm-edit">
					<div v-if="showReportConnt" class="flex gap-2 report-textarea">
						<el-input v-model="reportTextarea" style="width: 240px" :rows="2" type="textarea" placeholder="Please input" />
						<el-button class="el-button" type="primary" @click="report()"> 已阅 </el-button>
					</div>
				</div>
			</el-card>
		</el-card>
	</div>
</template>

<script setup lang="ts" name="home">
import { reactive, onMounted, ref, watch, nextTick, onActivated, markRaw } from 'vue';
import { useRouter } from 'vue-router';
import { useThemeConfig } from '/@/stores/themeConfig';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { ElMessage, ElMessageBox } from 'element-plus';
import { CirclePlus, Edit, Minus, Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { formatDate, isWithinSevenDaysFromToday } from '/@/utils/formatTime';
const useReport = useReportApi();
import { Local } from '/@/utils/storage';
const router = useRouter();

// 定义变量内容
const tableRef = ref();
const ReportTotalTime = ref(0);
const radio1 = ref(0);

const calendarValue = ref(new Date());

const state = reactive<TableRulesState>({
	tableData: {
		data: [],
		header: [
			{ prop: 'content', width: '200', label: '工作类型', type: 'input' },
			{ prop: 'jobDuration', width: '150', label: '耗时(单位小时)', type: 'input' },
			{ prop: 'completionStatus', width: '150', label: '完成度(单位%)', type: 'input' },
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

import type { CalendarDateType, CalendarInstance } from 'element-plus';

const calendar = ref<CalendarInstance>();
const reportTextarea = ref('已阅');
const showReportConnt = ref(false);
const selectDate = (val: CalendarDateType) => {
	if (!calendar.value) return;
	calendar.value.selectDate(val);
	if (val == 'today') {
		getMonthDate(formatDate(new Date(), 'YYYY'), formatDate(new Date(), 'mm'), lowerNtNumber.value);
	} else if (val == 'next-month') {
		if (
			formatDate(calendarValue.value, 'YYYY') == formatDate(new Date(), 'YYYY') &&
			formatDate(calendarValue.value, 'mm') > formatDate(new Date(), 'mm')
		) {
			ElMessage({
				type: 'warning',
				message: '未来的工作未来做！',
			});
			return;
		} else {
			getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'), lowerNtNumber.value);
		}
	} else {
		getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'), lowerNtNumber.value);
	}
};

const report = async () => {
	console.log(state.tableData.data[0].jobId);
	useReport
		.addReview({
			reportId: state.tableData.data[0].jobId.toString(),
			comments: reportTextarea.value,
		})
		.then((res) => {
			if (res.code == 200) {
				ElMessage({
					type: 'success',
					message: res.msg,
				});
				getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'), lowerNtNumber.value);
			}
		});
};
const radioChange = (ntNumber: string) => {
	if (
		formatDate(calendarValue.value, 'YYYY') == formatDate(new Date(), 'YYYY') &&
		formatDate(calendarValue.value, 'mm') > formatDate(new Date(), 'mm')
	) {
		ElMessage({
			type: 'warning',
			message: '未来的工作未来做！',
		});
		return;
	} else {
		lowerNtNumber.value = ntNumber;
		getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'), lowerNtNumber.value);
		xiangqing(formatDate(calendarValue.value, 'YYYY-mm-dd'));
	}
};

// 获取当天数据
const xiangqing = (day: string, limit?: number) => {
	const isTrue = isWithinSevenDaysFromToday(new Date(day));
	calendarValue.value = new Date(day);

	useReport
		.getDailyReportByDateAndNt({
			date: day,
			ntNumber: lowerNtNumber.value,
			limit: limit ? limit : 0,
		})
		.then((res) => {
			if (res.code == 200 && res.data.length > 0) {
				state.tableData.data.length = 0;
				res.data[0].dailyWorkDetailList.forEach((item: any) => {
					ReportTotalTime.value += parseFloat(item.jobDuration);
					state.tableData.data.push(item);
				});
				// auditList.data.forEach((item: any) => {
				// 	if (item.audit == 0 && item.date == formatDate(calendarValue.value, 'YYYY-mm-dd')) {
				// 		showReportConnt.value = true;
				// 	} else {
				// 		showReportConnt.value = false;
				// 	}
				// });
				showReportConnt.value = auditList.data.some((item: any) => {
					return item.audit == 0 && item.date == formatDate(calendarValue.value, 'YYYY-mm-dd')
				})? true:false
				console.log(showReportConnt.value);
			} else {
				state.tableData.data.length = 0;
				showReportConnt.value = false;
			}
		});
};

const getLowerList = () => {
	useReport
		.getLowers({
			date: formatDate(calendarValue.value, 'YYYY-mm-dd'),
			// ntNumber: 'tianfeng',
			ntNumber: Local.get('user').userName,
		})
		.then((res) => {
			if (res.code == 200 && res.data != null) {
				res.data.forEach((item: any) => {
					auditList2.data.push(item.employee);
				});
				lowerNtNumber.value = auditList2.data[0].ntNumber.toString();
				getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'), lowerNtNumber.value);
			}
		});
};
interface auditLists {
	date: string;
	audit: boolean;
}

let lowerNtNumber = ref('');
// 获取月份数据
const getMonthDate = (year: string, month: string, ntNumber: string) => {
	//#region 获取分类列表
	useReport
		.getDailyReportDatesByMonthAndNt({
			year: year,
			month: month,
			ntNumber: ntNumber,
		})
		.then((res) => {
			if (res.code == 200) {
				auditList.data.length = 0;
				res.data.forEach((item: auditLists) => {
					auditList.data.push({
						date: item.date,
						audit: item.audit,
					});
				});
			}
		});

	//#endregion
};
// 页面加载时
onMounted(async () => {
	await getLowerList();
});
</script>

<style scoped lang="scss">
$homeNavLengh: 8;
.home-container {
	overflow: hidden;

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
	}

	.is-selected {
		display: flex;
		justify-content: space-between;
	}
	:deep(.el-calendar-day__bottom) {
		span {
			display: flex;
			max-width: 60px;
			margin: 2px 5px 2px 0;
		}
	}

	.el-form-item--large {
		margin-bottom: 10px;
	}

	// .report-card {
	// 	padding-bottom: 110px;
	// }
	.btm-btm-edit {
		position: relative;
		// left: 40px;
		// right: 40px;
		// bottom: 40px;
		// z-index: 9;
		margin-top: 20px;
	}

	.report-textarea {
		// position: absolute;
		// bottom: 10px;
		// left: 15px;
		// right: 15px;

		flex-flow: column;
		.el-textarea {
			width: 100% !important;
		}
		.el-button {
			margin-top: 10px;
		}
	}
	:deep(.el-calendar-table .el-calendar-day) {
		height: 60px;
	}
}
</style>
