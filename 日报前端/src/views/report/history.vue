<template>
	<div class="home-container layout-pd">
		<el-card shadow="hover" class="report">
			<el-tabs v-model="activeName" type="card" class="demo-tabs" @tab-click="handleClick">
				<el-tab-pane label="日历模式" name="first">
					<el-calendar v-model="calendarValue" ref="calendar" weeksFull>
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
								<div class="el-calendar-day__bottom flex gap-2" v-for="item in auditList.data" :key="item.id">
									<el-tag v-if="item.date == data.day" size="small" effect="dark" type="primary">已提交</el-tag>
									<el-tag v-if="item.date == data.day && item.audit == 1" size="small" effect="dark" type="success">已查阅</el-tag>
								</div>
							</div>
						</template>
					</el-calendar>

					<el-card shadow="hover" class="mt15">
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

								<block>
									<div v-for="item in auditList.data" :key="item.id">
										<el-button
											v-if="
												ReportTotalTime &&
												item.date == formatDate(calendarValue, 'YYYY-mm-dd') &&
												item.audit == 0 &&
												isWithinSevenDaysFromToday(new Date(item.date))
											"
											type="primary"
											@click="editReport(item.date)"
										>
											修改
										</el-button>
									</div>
								</block>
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
						<div v-for="item in auditList.data" class="btm-btm-edit" :key="item.id">
							<el-button
								v-if="
									ReportTotalTime &&
									item.date == formatDate(calendarValue, 'YYYY-mm-dd') &&
									item.audit == 0 &&
									isWithinSevenDaysFromToday(new Date(item.date))
								"
								type="primary"
								@click="editReport(item.date)"
							>
								修改
							</el-button>
						</div>
					</el-card>
				</el-tab-pane>
				<el-tab-pane label="列表模式" name="second">
					<div
						v-infinite-scroll="load"
						class="infinite-list"
						style="overflow: auto"
						v-if="state2.tableData.data.length"
						infinite-scroll-distance="50"
						infinite-scroll-delay="500"
					>
						<el-card shadow="hover" v-for="(i, k) in state2.tableData.data" :key="k" class="infinite-list-item mt15">
							<template #header>
								<div class="card-top-header">
									<span>
										{{ i.dailyReport.jobDate }} 工作耗时：
										<el-tag effect="dark" type="primary">{{
											i.dailyWorkDetailList.reduce((acc: any, item: any) => acc + item.jobDuration, 0)
										}}</el-tag>
										小时
									</span>
								</div>
							</template>
							<el-table ref="tableRef" :data="i.dailyWorkDetailList" border class="module-table-uncollected">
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

							<!-- <div v-if="ReportTotalTime" class="btm-btm-edit"><el-button type="primary" @click="editReport">修改</el-button></div> -->
						</el-card>
					</div>
					<div v-else>暂无数据</div>
				</el-tab-pane>
			</el-tabs>
		</el-card>
	</div>
</template>

<script setup lang="ts" name="reportHistory">
import { reactive, onMounted, ref, watch, nextTick, onActivated, markRaw } from 'vue';
import { storeToRefs } from 'pinia';
import { useRouter } from 'vue-router';
import { useThemeConfig } from '/@/stores/themeConfig';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { ElMessage, ElMessageBox } from 'element-plus';
import { CirclePlus, Edit, Minus, Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import type { TabsPaneContext } from 'element-plus';
import { formatDate, isWithinSevenDaysFromToday } from '/@/utils/formatTime';
const useReport = useReportApi();
import { Local } from '/@/utils/storage';
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const activeName = ref('first');
const router = useRouter();
const handleClick = (tab: TabsPaneContext, event: Event) => {
	// console.log(tab, event);
	// console.log(tab.paneName);
	if (tab.paneName == 'first') {
		xiangqing(formatDate(calendarValue.value, 'YYYY-mm-dd'));
	} else {
		if (state2.tableData.data.length == 0) {
			xiangqingALL(0);
		}
	}
};
// 定义变量内容
const tableRulesRef = ref<FormInstance>();
const tableRef = ref();
const TotalTime = ref();
const ReportTotalTime = ref(0);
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
const state2 = reactive<TableRulesState>({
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

const count = ref(0);
const loading = ref(true);
const load = () => {
	if (loading.value) {
		count.value += 5;
		xiangqingALL(count.value);
	} else {
		return false;
	}
};
import type { CalendarDateType, CalendarInstance } from 'element-plus';

const calendar = ref<CalendarInstance>();
const selectDate = (val: CalendarDateType) => {
	if (!calendar.value) return;
	calendar.value.selectDate(val);
	if (val == 'today') {
		getMonthDate(formatDate(new Date(), 'YYYY'), formatDate(new Date(), 'mm'));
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
			getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'));
		}
	} else {
		getMonthDate(formatDate(calendarValue.value, 'YYYY'), formatDate(calendarValue.value, 'mm'));
	}
};

const editReport = (date: string) => {
	console.log(formatDate(calendarValue.value, 'YYYY-mm-dd'));
	router.push({
		path: '/home',
		query: {
			date: date,
			dailyReportId: state.tableData.data[0].jobId,
		},
	});
};

// 获取当天数据
const xiangqing = (day: string, limit?: number) => {
	const isTrue = isWithinSevenDaysFromToday(new Date(day));
	calendarValue.value = new Date(day);
	getMonthDate(formatDate(new Date(day), 'YYYY'), formatDate(new Date(day), 'mm'));//
	if (new Date(day) > new Date()) {
		ElMessage({
			type: 'warning',
			message: '未来的事情未来做',
		});
		return;
	}
	if (isTrue) {
		useReport
			.getDailyReportByDateAndNt({
				date: day,
				ntNumber: Local.get('user').userName,
				limit: limit ? limit : 0,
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
					ElMessageBox.confirm(day === formatDate(new Date(), 'YYYY-mm-dd') ? '日报未填写，是否现在填写' : '日报未填写，是否补录?', 'Warning', {
						confirmButtonText: '确认',
						cancelButtonText: '取消',
						type: 'warning',
					})
						.then(() => {
							router.push({
								path: '/home',
								query: { date: formatDate(calendarValue.value, 'YYYY-mm-dd') },
							});
						})
						.catch(() => {
							ElMessage({
								type: 'warning',
								message: day === formatDate(new Date(), 'YYYY-mm-dd') ? '请及时填写日报' : '请及时补录日报！',
							});
						});
				}
			});
	} else {
		useReport
			.getDailyReportByDateAndNt({
				date: day,
				ntNumber: Local.get('user').userName,
				limit: limit ? limit : 0,
			})
			.then((res) => {
				if (res.code == 200 && res.data.length > 0) {
					state.tableData.data.length = 0;
					res.data[0].dailyWorkDetailList.forEach((item: any) => {
						ReportTotalTime.value += parseFloat(item.jobDuration);
						state.tableData.data.push(item);
					});
				} else {
					ElMessageBox.alert('超出7天不能补录日报', '警告', {
						type: 'warning',
						confirmButtonText: '确认',
					});
				}
			});
	}
};
// 获取当天数据
const xiangqingALL = (limit?: number) => {
	useReport
		.getDailyReportByDateAndNt({
			ntNumber: Local.get('user').userName,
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
		});
	console.log(state.tableData.data);
};

interface auditLists {
	date: string;
	audit: boolean;
}
// 获取月份数据
const getMonthDate = (year: string, month: string) => {
	//#region 获取分类列表
	useReport
		.getDailyReportDatesByMonthAndNt({
			year: year,
			month: month,
			// ntNumber: Local.get('user').userName,
			ntNumber: Local.get('user').userName,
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
const initHistoryPage = () => {
	getMonthDate(formatDate(new Date(), 'YYYY'), formatDate(new Date(), 'mm'));
	xiangqing(formatDate(new Date(), 'YYYY-mm-dd'));
};

// 页面加载时
onMounted(() => {
	nextTick(() => initHistoryPage());
});

// 从其它菜单首次进入时，transition 可能导致 onMounted 时容器未就绪
onActivated(() => {
	nextTick(() => initHistoryPage());
});
// 监听 pinia 中的 tagsview 开启全屏变化，重新 resize 图表，防止不出现/大小不变等
// watch(
// () => state.tableData.data,
// (New, Old) => {
// ReportTotalTime.value = 0;
// New.forEach((item) => {
// 	if (isNaN(parseFloat(item.timeConsuming))) {
// 		item.timeConsuming = 0;
// 	}
// 	if (isNaN(parseInt(item.completeness))) {
// 		item.completeness = 0;
// 	}
// 	ReportTotalTime.value = ReportTotalTime.value + parseFloat(item.timeConsuming);
// });
// },
// { deep: true }
// );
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
	.btm-btm-edit {
		margin-top: 20px;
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

	.infinite-list {
		height: calc(100vh - 220px);
		// height: 800px;
		padding: 0;
		margin: 0;
		list-style: none;
	}
	.infinite-list .infinite-list-item {
		background: var(--el-color-primary-light-9);
		margin: 10px;
		color: var(--el-color-primary);
	}
	.infinite-list .infinite-list-item + .list-item {
		margin-top: 10px;
	}
	:deep(.el-calendar-table .el-calendar-day) {
		height: 60px;
	}
}
</style>
