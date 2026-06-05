<template>
	<div class="home-container layout-pd">
		<el-row :gutter="15" class="home-card-two mb15">
			<el-col :xs="24" :sm="12" :md="12" :lg="12" :xl="12" class="home-media" style="border-right: 1px solid var(--next-border-color-light)">
				<div class="home-card-item">
					<div class="home-card-item-title">
						整体填报情况
						<el-date-picker
							v-model="calendarValue"
							type="date"
							placeholder="选择日期"
							format="YYYY-MM-DD"monthly_report_sum
							value-format="YYYY-MM-DD"
							style="margin-left: 20px"
							ref="datePicker"
							@change="handleDateChange"
						/>
					</div>

					<div style="height: 100%" ref="homePieRef" @click="handlePieClick" class="pie"></div>
				</div>
			</el-col>
			<el-col :xs="24" :sm="12" :md="12" :lg="12" :xl="12" class="home-media">
				<div class="home-card-item">
					<div class="home-card-item-title">项目组填报情况</div>

					<div style="height: 100%" class="progress-list">
						<el-tooltip placement="top" v-for="(item,index) in state.progress" effect="light" :key="index">
							<template #content
								><strong>{{ item.deptName }}</strong
								>填报情况：<br />填报人数：{{ item.commit }}人 | 未填报人数：{{ item.unCommit }}人 | 已阅人数：{{ item.processCount }}人 | 总人数：{{ item.sumNumber }}人<br
							/></template>
							<div @click="handleProgressClick(item)">
								<div class="title">{{ item.deptName }}（{{ item.commit }} / {{ item.sumNumber }}）</div>
								<el-progress :percentage="item.percentage" :color="state.customColors" :stroke-width="12" :key="item.percentage" status="exception">
									<span>{{ item.percentage }}%</span>
								</el-progress>
							</div>
						</el-tooltip>
					</div>
				</div>
			</el-col>
		</el-row>
		<el-row :gutter="15" class="home-card-two mb15">
			<div class="home-card-item" style="height: 680px">
				<div class="home-card-item-title" style="height: 65px">
					填报不及时情况(月度)
					<el-date-picker
						v-model="calendarMonthValue"
						type="month"
						placeholder="选择日期"
						format="YYYY-MM"
						value-format="YYYY-MM"
						style="margin-left: 20px"
						ref="datePicker"
						@change="handleMonthChange"
					/>
				</div>
				<Table ref="tableRef" v-bind="stateTable.tableData" class="table-demo" @pageChange="onTablePageChange" @sortHeader="onSortHeader" />
			</div>
		</el-row>
	</div>
</template>

<script setup lang="ts" name="home">
import { reactive, onMounted, ref, watch, nextTick, onActivated, markRaw, defineAsyncComponent, toValue } from 'vue';
import * as echarts from 'echarts';
import { storeToRefs } from 'pinia';
import { useThemeConfig } from '/@/stores/themeConfig';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { ElLoading, ElMessage } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { formatDate, isWithinSevenDaysFromToday, isDaysFromToday, getYestday } from '/@/utils/formatTime';

import { Local } from '/@/utils/storage';
const useReport = useReportApi();
import router from '/@/router';
// 定义变量内容
const homePieRef = ref();
const storesTagsViewRoutes = useTagsViewRoutes();
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const { isTagsViewCurrenFull } = storeToRefs(storesTagsViewRoutes);
const fullscreenLoading = ref(false);
interface Dept {
	deptName: string;
	commit: number;
	sumNumber: number;
	unCommit: number;
	percentage: number;
	processCount: number;
}
interface SumList {
	name: string;
	jobDate: string;
	dept: string;
	jobNumber: string;
	ntNumber: string;
	lateRate: number;
	lateCount: number;
	unReportedCount: number;
}

interface DeptALL {
	value: number;
	name: string;
}

const state = reactive({
	global: {
		homeChartTwo: null,
		dispose: [null, '', undefined],
	} as any,

	myCharts: [] as EmptyArrayType,
	charts: {
		theme: '',
		bgColor: '',
		color: '#303133',
	},
	customColors: [
		{ color: '#f56c6c', percentage: 20 },
		{ color: '#e6a23c', percentage: 40 },
		{ color: '#5cb87a', percentage: 60 },
		{ color: '#1989fa', percentage: 80 },
		{ color: '#6f7ad3', percentage: 100 },
	],
	progress: [] as Dept[],
	allDept: [] as DeptALL[],
	reportNubmer: 0,
	reportBl: '0',

});
let calendarValue = ref(formatDate(new Date(), 'YYYY-mm-dd'));
const handleDateChange = (day: Date) => {
	if (day == null) {
		calendarValue.value = formatDate(new Date(), 'YYYY-mm-dd');
		getReportProportion();
	} else if (isDaysFromToday(new Date(day))) {
		return;
	} else {
		calendarValue.value = day.toString();
		getReportProportion();
	}
};
//#region 填报不及时情况(月度)
let calendarMonthValue = ref(formatDate(new Date(), 'YYYY-mm'));

const handleMonthChange = (month: Date) => {
	console.log(month);
	getReportTable(month.toString(), 1, 10);
};

const Table = defineAsyncComponent(() => import('/@/components/table/index2.vue'));
const department = ref('');
const monthDays = ref(0);
// 定义变量内容
const tableRef = ref<RefType>();
const stateTable = reactive<RePortTableState>(
    {
	tableData: {
		// 列表数据（必传）
		data: [],
		// 表头内容（必传，注意格式）
		header: [
			{ key: 'dept', colWidth: '120', title: '部门', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'name', colWidth: '100', title: '姓名', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'ntNumber', colWidth: '100', title: '账户', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'jobNumber', colWidth: '100', title: '工号', type: 'text', isCheck: true, fixed: true, align: 'center' },
			{ key: 'jobDate', colWidth: '', title: '未填报日期', type: 'text', isCheck: true },
			{ key: 'unReportedCount', colWidth: '120', title: '未提交次数', type: 'text', isCheck: true, align: 'center' },
			{ key: 'lateCount', colWidth: '120', title: '补录次数', type: 'text', isCheck: true, align: 'center' },
			{ key: 'lateRate', colWidth: '100', title: '延迟率', type: 'text', isCheck: true, align: 'center' , sortable:true },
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
		search: [],
		// 搜索参数（不用传，用于分页、搜索时传给后台的值，`getTableData` 中使用）
		param: {
			pageNum: 1,
			pageSize: 10,
		},
		// 打印标题
		printName: '未及时提交日报数据',
		date: [],
		department: '',
		name: '',
		jobDescribe: '',
	},
});

const onTablePageChange = (page: TableDemoPageType) => {
	stateTable.tableData.param.pageNum = page.pageNum;
	stateTable.tableData.param.pageSize = page.pageSize;
	stateTable.tableData.config.loading = true;
	getReportTable(calendarMonthValue.value, 1, page.pageSize * page.pageNum);

	console.log('分页改变时回调', page);
};
// 拖动显示列排序回调
const onSortHeader = (data: TableHeaderType[]) => {
	stateTable.tableData.header = data;
	// 检查排序的列和顺序

	console.log('拖动显示列排序回调');
};

const getReportTable = async (date: string, page: Number, pageSize: Number) => {
	useReport
		.queryLateReports({
			date: date,
			page: page,
			pageSize: pageSize,
			deptName: Local.get('user').dept,
			//sortField: sortField, // 添加排序字段
			//sortOrder: sortOrder, // 添加排序顺序
		})
		.then((res) => {
			stateTable.tableData.data.length = 0;
			if (res.code == 200 && res.data?.reportSumList?.length) {
				res.data.reportSumList.forEach((item: SumList) => {
					stateTable.tableData.data.push({
						lateRate: item.lateRate,
						name: item.name,
						jobDate: item.jobDate,
						lateCount: item.lateCount,
						unReportedCount: item.unReportedCount,
						dept: item.dept,
						jobNumber: item.jobNumber,
						ntNumber: item.ntNumber,
					});
				});
				stateTable.tableData.config.total = res.data.sumNum ?? 0;
			} else {
				stateTable.tableData.config.total = 0;
			}
		})
		.finally(() => {
			stateTable.tableData.config.loading = false;
		});
};
//#endregion 填报不及时情况(月度)

//#region 进度条
const percentage = ref(20);

const handleProgressClick = (item: any) => {
	if ((Local.get('user').dept == item.deptName || Local.get('user').dept == '项目二部') && Local.get('user').hasUnderLower) {
		const params: EmptyObjectType = { name: item.deptName, date: calendarValue.value };
		router.push({ path: '/report/list', query: params });
	} else {
		ElMessage.warning('没有查看权限');
		return;
	}
};
//#endregion

//#region 饼状图

const handlePieClick = () => {
	if (Local.get('user').dept == '项目二部' && Local.get('user').hasUnderLower) {
		const params: EmptyObjectType = { id: 'all', name: '整体项目', date: calendarValue.value };
		router.push({ path: '/report/list', query: params });
	} else {
		console.log('没有权限');
		ElMessage.warning('没有查看权限');
		return;
	}
	// router.push({ name: 'reportList', params: {  id: item.id,name: item.name }  });

	// router.push({
	// 	name: 'reportList',
	// 	query: params,
	// });
};
function getCirlPoint(x0: number, y0: number, r: number, angle: number) {
	let x1 = x0 + r * Math.cos((angle * Math.PI) / 180);
	let y1 = y0 + r * Math.sin((angle * Math.PI) / 180);
	return {
		x: x1,
		y: y1,
	};
}

let angle = 20; //角度，用来做简单的动画效果的

// 饼图
let dataValue = ref('0');

let color = ['#95d475', '#f3f3f3'];
const initPieChart = (data: DeptALL[], bilv: string) => {
	if (!state.global.dispose.some((b: any) => b === state.global.homeChartTwo)) state.global.homeChartTwo.dispose();
	state.global.homeChartTwo = markRaw(echarts.init(homePieRef.value, state.charts.theme));
	state.global.homeChartTwo.on('click', function (params: any) {
		// console.log(params);
	});
	let option = {
		// backgroundColor: '#002837',
		color: color,
		title: {
			text: `{v|${bilv}}{unit|%}\n{t|填报率}`,
			x: 'center',
			y: 'center',
			textStyle: {
				rich: {
					v: {
						fontSize: 40,
						color: '#333',
					},
					unit: {
						fontSize: 24,
						color: '#333',
					},
					t: {
						fontSize: 20,
						color: '#333',
					},
				},
			},
		},
		tooltip: {
			show: true,
			backgroundColor: 'rgba(13,5,30,.8)',
			borderWidth: 1,
			borderColor: '#32A1FF',
			padding: 10,
			textStyle: {
				color: '#fff',
			},
			confine: false,
			extraCssText: 'box-shadow: 2px 2px 4px 0px rgba(0,0,0,0.3);',

			formatter(params: { name: string; value: any; percent: any; }) {
				// console.log(params);
				if (params.name == '未填报人数') {
					return `未填报人数 : ${params.value}人<br/>未填报占比 : ${params.percent}%`;
				}else if(params.name == '填报人数'){
					return `${params.name} : ${params.value}人<br/>填报占比 : ${params.percent}%<br/>已查阅 : ${state.reportNubmer}人<br/>查阅占比 : ${state.reportBl}%`;
				} else {
					return '';
				}
			},
		},
		series: [
			/** 绘制内部圆弧-1 <right-top> */
			// {
			// 	type: 'custom',
			// 	coordinateSystem: 'none',
			// 	renderItem: (params, api) => {
			// 		return {
			// 			type: 'arc',
			// 			shape: {
			// 				cx: api.getWidth() / 2,
			// 				cy: api.getHeight() / 2,
			// 				r: (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.6,
			// 				startAngle: ((270 + angle) * Math.PI) / 180,
			// 				endAngle: ((360 + angle) * Math.PI) / 180,
			// 			},
			// 			style: {
			// 				fill: 'transparent',
			// 				stroke: '#32a1ff',
			// 				lineWidth: 2,
			// 			},
			// 			silent: true,
			// 		};
			// 	},
			// 	data: [0],
			// },
			// /** 绘制内部圆弧-2 <left-bottom> */
			// {
			// 	type: 'custom',
			// 	coordinateSystem: 'none',
			// 	renderItem: (params, api) => {
			// 		return {
			// 			type: 'arc',
			// 			shape: {
			// 				cx: api.getWidth() / 2,
			// 				cy: api.getHeight() / 2,
			// 				r: (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.6,
			// 				startAngle: ((90 + angle) * Math.PI) / 180,
			// 				endAngle: ((180 + angle) * Math.PI) / 180,
			// 			},
			// 			style: {
			// 				fill: 'transparent',
			// 				stroke: '#32a1ff',
			// 				lineWidth: 2,
			// 			},
			// 			silent: true,
			// 		};
			// 	},
			// 	data: [0],
			// },
			/** 绘制外部圆弧-1 <right-bottom> */
			{
				type: 'custom',
				coordinateSystem: 'none',
				renderItem: (params: any, api: { getWidth: () => number; getHeight: () => number }) => {
					return {
						type: 'arc',
						shape: {
							cx: api.getWidth() / 2,
							cy: api.getHeight() / 2,
							r: (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.66,
							startAngle: ((355 + -angle) * Math.PI) / 180,
							endAngle: ((120 + -angle) * Math.PI) / 180,
						},
						style: {
							fill: 'transparent',
							stroke: '#eeeeee',
							lineWidth: 2.6,
						},
						silent: true,
					};
				},
				data: [0],
			},
			/** 绘制外部圆弧-2 <left-top> */
			{
				type: 'custom',
				coordinateSystem: 'none',
				renderItem: (params: any, api: { getWidth: () => number; getHeight: () => number }) => {
					return {
						type: 'arc',
						shape: {
							cx: api.getWidth() / 2,
							cy: api.getHeight() / 2,
							r: (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.66,
							startAngle: ((175 + -angle) * Math.PI) / 180,
							endAngle: ((300 + -angle) * Math.PI) / 180,
						},
						style: {
							fill: 'transparent',
							stroke: '#eeeeee',
							lineWidth: 2.6,
						},
						silent: true,
					};
				},
				data: [0],
			},
			/** 绘制外部圆弧-1-开始圆点 <right-bottom> */
			{
				type: 'custom',
				coordinateSystem: 'none',
				renderItem: (params: any, api: { getWidth: () => number; getHeight: () => number }) => {
					let x0 = api.getWidth() / 2;
					let y0 = api.getHeight() / 2;
					let r = (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.66;
					return {
						type: 'circle',
						shape: {
							/** 角度355° 外弧1开始角度 */
							cx: x0 + r * Math.cos(((355 + -angle) * Math.PI) / 180),
							cy: y0 + r * Math.sin(((355 + -angle) * Math.PI) / 180),
							r: 4,
						},
						style: {
							fill: '#eeeeee',
							stroke: '#eeeeee',
						},
						silent: true,
					};
				},
				data: [0],
			},
			/** 绘制外部圆弧-2-开始圆点 <left-top> */
			{
				type: 'custom',
				coordinateSystem: 'none',
				renderItem: (params: any, api: { getWidth: () => number; getHeight: () => number }) => {
					let x0 = api.getWidth() / 2;
					let y0 = api.getHeight() / 2;
					let r = (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.66;
					return {
						type: 'circle',
						shape: {
							/** 角度175° 外弧2开始角度 */
							cx: x0 + r * Math.cos(((175 + -angle) * Math.PI) / 180),
							cy: y0 + r * Math.sin(((175 + -angle) * Math.PI) / 180),
							r: 4,
						},
						style: {
							fill: '#eeeeee',
							stroke: '#eeeeee',
						},
						silent: true,
					};
				},
				data: [0],
			},
			/** 刻度仪表盘 */
			{
				type: 'gauge',
				center: ['50%', '50%'],
				radius: '68.5%', // 错位调整此处
				startAngle: 0,
				endAngle: 360,
				axisLine: {
					show: false,
				},
				splitLine: {
					show: false,
				},
				axisTick: {
					splitNumber: 10,
					// length: 8,  // 刻度长度
					length: '4%',
					lineStyle: {
						color: 'rgba(0, 224, 219, 0.5)',
						width: 1.5,
					},
				},
				axisLabel: {
					show: false,
				},
			},
			/** 内心圆 */
			// {
			// 	type: 'custom',
			// 	coordinateSystem: 'none',
			// 	renderItem: (params, api) => {
			// 		return {
			// 			type: 'circle',
			// 			shape: {
			// 				cx: api.getWidth() / 2,
			// 				cy: api.getHeight() / 2,
			// 				r: (Math.min(api.getWidth(), api.getHeight()) / 2) * 0.38,
			// 				startAngle: ((175 + angle) * Math.PI) / 180,
			// 				endAngle: ((300 + angle) * Math.PI) / 180,
			// 			},
			// 			style: {
			// 				fill: 'transparent',
			// 				stroke: '#00374C80',
			// 				lineWidth: 2.6,
			// 			},
			// 			silent: true,
			// 		};
			// 	},
			// 	data: [0],
			// },

			{
				name: '',
				type: 'pie',
				radius: ['40%', '55%'],
				center: ['50%', '50%'], // 修改为居中
				avoidLabelOverlap: false,
				label: {
					color: '#fff',
					alignTo: 'labelLine',
					formatter: '{num| {b}：{c}人 \n\n占比：{d}%}',
					minMargin: 5,
					edgeDistance: 2,
					lineHeight: 15,
					rich: {
						num: {
							fontSize: 14,
							color: '#333',
						},
						zb: {
							fontSize: 14,
							color: '#333',
						},
					},
				},
				labelLine: {
					length: 15,
					length2: 40,
					maxSurfaceAngle: 80,
				},
				data: data,
			},
			/** 饼图 */
			// {
			// 	name: '已完成',
			// 	type: 'pie',
			// 	startAngle: 90,
			// 	z: 0,
			// 	label: {
			// 		position: 'center',
			// 	},
			// 	radius: ['56%', '44%'],
			// 	silent: true,
			// 	animation: false, // 关闭饼图动画
			// 	data: [
			// 		{
			// 			value: dataValue,
			// 			itemStyle: {
			// 				color: {
			// 					type: 'linear',
			// 					x: 0,
			// 					y: 0.2,
			// 					x2: 1,
			// 					y2: 0,
			// 					colorStops: [
			// 						{
			// 							offset: 0,
			// 							color: 'rgba(250, 100, 0, 1)',
			// 						},
			// 						{
			// 							offset: 0.5,
			// 							color: 'rgba(254, 219, 101, 1)',
			// 						},
			// 						{
			// 							offset: 1,
			// 							color: 'rgba(50, 197, 255, 1)',
			// 						},
			// 					],
			// 				},
			// 			},
			// 		},
			// 		{
			// 			name: '未完成',
			// 			value: 100 - dataValue,
			// 			label: {
			// 				show: true,
			// 			},
			// 			itemStyle: {
			// 				color: '#333',
			// 			},
			// 		},
			// 	],
			// },
			/** 饼图上刻度 */
			{
				type: 'gauge',
				center: ['50%', '50%'],
				radius: '63%', // 错位调整此处
				startAngle: 0,
				endAngle: 360,
				splitNumber: 12,
				axisLine: {
					show: false,
				},
				splitLine: {
					// length: 39,
					length: '50%',
					lineStyle: {
						width: 10,
						color: '#fff', // 不动
					},
				},
				axisTick: {
					show: false,
				},
				axisLabel: {
					show: false,
				},
			},
		],
	};
	// setInterval(() => {
	// 	angle = angle + 2;
	// 	state.global.homeChartTwo.setOption(option, true);
	// }, 100);
	state.global.homeChartTwo.setOption(option, true);

	state.myCharts.push(state.global.homeChartTwo);
};

//#endregion

// 批量设置 echarts resize
const initEchartsResizeFun = () => {
	nextTick(() => {
		for (let i = 0; i < state.myCharts.length; i++) {
			setTimeout(() => {
				state.myCharts[i].resize();
			}, i * 1000);
		}
	});
};

// 获取数据
const getReportProportion = () => {
	const loadingInstance1 = ElLoading.service({ lock: true, text: '加载中...', background: 'rgba(255, 255,255, 0.7)', target: '.home-container' });
	useReport
		.getReportProportion({
			date: calendarValue.value,
		})
		.then((res) => {
			if (res.code == 200 && res.data?.deptList != null) {
				state.progress.length = 0;
				state.allDept.length = 0;
				for (const item of res.data.deptList as Dept[]) {
					if (!item?.deptName) continue;
					if (item.deptName == '所有部门') {
						state.allDept.push(
							{ value: item.commit, name: '填报人数' },
							{ value: item.unCommit, name: '未填报人数' },
						);
						state.reportNubmer = item.processCount;
						state.reportBl =
							item.commit > 0 ? Math.ceil((item.processCount / item.commit) * 100).toString() : '0';
						dataValue.value =
							item.sumNumber > 0 ? Math.ceil((item.commit / item.sumNumber) * 100).toString() : '0';
						initPieChart(state.allDept, dataValue.value);
					} else {
						state.progress.push({
							deptName: item.deptName,
							commit: item.commit,
							sumNumber: item.sumNumber,
							unCommit: item.unCommit,
							processCount: item.processCount,
							percentage: item.sumNumber > 0 ? Math.ceil((item.commit / item.sumNumber) * 100) : 0,
						});
					}
				}
			}
		})
		.finally(() => {
			loadingInstance1.close();
			fullscreenLoading.value = false;
		});
};

// 批量设置 echarts resize
const initEchartsResize = () => {
	window.addEventListener('resize', initEchartsResizeFun);
};
// 页面加载时
onMounted(() => {
	getReportProportion();
	getReportTable(calendarMonthValue.value, 1, 10);
});
// 由于页面缓存原因，keep-alive
onActivated(() => {
	initEchartsResizeFun();
});
// 监听 pinia 中的 tagsview 开启全屏变化，重新 resize 图表，防止不出现/大小不变等
watch(
	() => isTagsViewCurrenFull.value,
	() => {
		initEchartsResizeFun();
	}
);
// 监听 pinia 中是否开启深色主题
watch(
	() => themeConfig.value.isIsDark,
	(isIsDark) => {
		nextTick(() => {
			state.charts.theme = isIsDark ? 'dark' : '';
			state.charts.bgColor = isIsDark ? 'transparent' : '';
			state.charts.color = isIsDark ? '#dadada' : '#303133';
			setTimeout(() => {
				initPieChart(state.allDept, dataValue.value);
			}, 500);
		});
	},
	{
		deep: true,
		immediate: true,
	}
);
</script>

<style scoped lang="scss">
$homeNavLengh: 8;
.home-container {
	overflow: hidden;
	.home-card-two {
		background: var(--el-color-white);
		border: 1px solid var(--next-border-color-light);

		.home-card-item {
			width: 100%;
			border-radius: 4px;
			transition: all ease 0.3s;
			padding: 20px;
			overflow: hidden;

			color: var(--el-text-color-primary);

			// &:hover {
			// 	box-shadow: 0 2px 12px var(--next-color-dark-hover);
			// 	transition: all ease 0.3s;
			// }
			&-icon {
				width: 70px;
				height: 70px;
				border-radius: 100%;
				flex-shrink: 1;
				i {
					color: var(--el-text-color-placeholder);
				}
			}
			&-title {
				font-size: 15px;
				font-weight: bold;
				height: 30px;
				line-height: 30px;
				display: flex;
				justify-content: space-between;
				align-items: center;
			}
			.pie {
				&:hover {
					cursor: pointer !important;
				}
				// color: #000;
				// div,
				// canvas {
				// 	&:hover {
				// 		box-shadow: 0 2px 12px var(--next-color-dark-hover);
				// 		transition: all ease 0.3s;
				// 		cursor: pointer;
				// 	}
				// }
			}
			.progress-list {
				display: flex;
				flex-direction: column;
				padding: 10px 0;
				& > div {
					cursor: pointer;
					flex: 1;
					.title {
						padding: 5px 0;
					}
				}
			}
		}
	}

	.home-card-two {
		.home-card-item {
			height: 480px;
			width: 100%;
			overflow: hidden;
			.home-monitor {
				height: 100%;
				.flex-warp-item {
					width: 25%;
					height: 111px;
					display: flex;
					.flex-warp-item-box {
						margin: auto;
						text-align: center;
						color: var(--el-text-color-primary);
						display: flex;
						border-radius: 5px;
						background: var(--next-bg-color);
						cursor: pointer;
						transition: all 0.3s ease;
						&:hover {
							background: var(--el-color-primary-light-9);
							transition: all 0.3s ease;
						}
					}
					@for $i from 0 through $homeNavLengh {
						.home-animation#{$i} {
							opacity: 0;
							animation-name: error-num;
							animation-duration: 0.5s;
							animation-fill-mode: forwards;
							animation-delay: calc($i/10) + s;
						}
					}
				}
			}
		}
	}
}
:deep(.table-demo .el-scrollbar__wrap) {
	height: 486px;
	overflow-y: auto;
}
</style>
