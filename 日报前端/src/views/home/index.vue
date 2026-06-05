<template>

    <div class="home-container layout-pd">
        <el-card shadow="hover">
            <template #header>
                <div class="card-header">
                    <span><strong>{{ date }}</strong> 工作共耗时 {{ ReportTotalTime }} 小时</span>
                    <el-button size="default" type="primary" @click="onAddRow" :icon="CirclePlus">增加一项工作</el-button>
                </div>
            </template>



            <el-form ref="tableRulesRef" :model="state.tableData" size="default">
                <el-table ref="tableRef" :data="state.tableData.data" border class="module-table-uncollected">
                    <el-table-column v-for="(item, index) in state.tableData.header" :key="index" show-overflow-tooltip
                        :prop="item.prop" :width="item.width" :label="item.label" :min-width="item.minWidth">
                        <template v-slot:header>
                            <span v-if="item.isRequired" class="color-danger">*</span>
                            <span class="pl5">{{ item.label }}</span>
                            <el-tooltip v-if="item.isTooltip" effect="dark" content="这是tooltip" placement="top">
                                <i class="iconfont icon-quanxian" />
                            </el-tooltip>
                        </template>
                        <template v-slot="scope">
                            <el-form-item :prop="`data.${scope.$index}.${item.prop}`"
                                :rules="[{ required: item.isRequired, message: '不能为空', trigger: `${item.type}` == 'input' ? 'blur' : 'change' }]">
                                <el-select v-if="item.type === 'select'" v-model="scope.row[item.prop]"
                                    placeholder="请选择" :disabled="disabledinput">
                                    <el-option v-for="sel in state.tableData.option" :key="sel.value" :label="sel.label"
                                        :value="sel.value" />
                                </el-select>
                                <el-input-number v-model.number="scope.row[item.prop]" v-else-if="item.type === 'input'"
                                    controls-position="right" min="0" max="12" step="0.5" :disabled="disabledinput">
                                    <template #decrease-icon>
                                        <el-icon>
                                            <Minus />
                                        </el-icon>
                                    </template>
                                    <template #increase-icon>
                                        <el-icon>
                                            <Plus />
                                        </el-icon>
                                    </template>
                                </el-input-number>
                                <el-input-number v-model.number="scope.row[item.prop]"
                                    v-else-if="item.type === 'input2'" controls-position="right" min="0" max="100"
                                    step="10" :disabled="disabledinput">
                                    <template #decrease-icon>
                                        <el-icon>
                                            <Minus />
                                        </el-icon>
                                    </template>
                                    <template #increase-icon>
                                        <el-icon>
                                            <Plus />
                                        </el-icon>
                                    </template>
                                </el-input-number>
                                <el-input :disabled="disabledinput" v-else-if="item.type === 'textarea'"
                                    v-model="scope.row[item.prop]" placeholder="请输入该项工作的概述" type="textarea"
                                    maxlength="50" show-word-limit autosize @input="updateAllJobDescriptions">
                                </el-input>
                            </el-form-item>
                        </template>
                    </el-table-column>
                    <el-table-column label="操作" width="80">
                        <template #default="scope">
                            <el-button text size="small" type="primary" @click="handleDelete(scope.$index, scope.row)">
                                删除 </el-button>
                        </template>
                    </el-table-column>
                </el-table>
            </el-form>


            <el-row class="flex mt15">
                <div class="flex-margin">
                    <el-button size="default" type="success" v-if="route.query.dailyReportId || xiugai"
                        @click="onValidate(tableRulesRef)" :disabled="disabledinput">修改日报</el-button>
                    <el-button size="default" type="success" v-else @click="onValidate(tableRulesRef)"
                        :disabled="disabledinput">提交日报</el-button>
                </div>
            </el-row>
        </el-card>
        <!-- 情感分析结果展示 -->
        <div class="sentiment-analysis" v-if="sentimentAnalysisResult">
            <p>{{ sentimentAnalysisResult }}</p>
        </div>
    </div>


</template>

<script setup lang="ts" name="home">
import { reactive, onMounted, ref, watch, nextTick, onActivated } from 'vue';
import { storeToRefs } from 'pinia';
import { useThemeConfig } from '/@/stores/themeConfig';
import { useTagsViewRoutes } from '/@/stores/tagsViewRoutes';
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus';
import { CirclePlus, Minus, Plus } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { useRoute } from 'vue-router';

import mittBus from '/@/utils/mitt';
import { Local } from '/@/utils/storage';
import { formatDate, isDaysFromToday, isWithinSevenDaysFromToday } from '/@/utils/formatTime';
const useReport = useReportApi();
const route = useRoute();
const storesTagsViewRoutes = useTagsViewRoutes();
const storesThemeConfig = useThemeConfig();
const { themeConfig } = storeToRefs(storesThemeConfig);
const { isTagsViewCurrenFull } = storeToRefs(storesTagsViewRoutes);
// 定义情感分析结果的响应式变量
const sentimentAnalysisResult = ref<string>('');
// 定义变量内容
const tableRulesRef = ref<FormInstance>();
const tableRef = ref();
const TotalTime = ref<number>();
const ReportTotalTime = ref<number>(0);
const date = ref<string>('');
const disabledinput = ref<boolean>(false);
const xiugai = ref<boolean>(false);
const reportId = ref<string>('0');
// 定义所有 jobDescribe 的拼接字符串
const allJobDescriptions = ref<string>('');

const state = reactive<TableRulesState>({
    tableData: {
        data: [],
        header: [
            { prop: 'content', width: '200', label: '工作类型', isRequired: true, type: 'select' },
            { prop: 'jobDuration', width: '150', label: '耗时(单位小时)', isRequired: true, type: 'input' },
            { prop: 'completionStatus', width: '150', label: '完成度(单位%)', isRequired: true, type: 'input2' },
            { prop: 'jobDescribe', width: '', label: '工作内容', isRequired: true, type: 'textarea', minWidth: '300' },
        ],
        option: [],
    },
});


// 更新所有 jobDescribe 的拼接字符串
const updateAllJobDescriptions = () => {
    allJobDescriptions.value = state.tableData.data.map(item => item.jobDescribe).join('\n');
    // fetchSentimentAnalysis(); // 调用情感分析方法
};

// 调用情感分析接口
const fetchSentimentAnalysis = async () => {
    try {
        const response = await useReport.getSentimentAnalysis(allJobDescriptions.value);
        if (response.code === 200) {
            // 将 data 字段解析为 JSON 对象
            const jsonData = JSON.parse(response.data);
            const sentimentData = jsonData.result;
            sentimentAnalysisResult.value = sentimentData.sentiment;
            // 根据 sentiment 更新情感分析结果
            if (sentimentData.sentiment === '负面') {
                sentimentAnalysisResult.value = '工作内容偏消极，注意休息。';
            } else if (sentimentData.sentiment === '正面') {
                sentimentAnalysisResult.value = '今天状态不错，继续保持。';
            } else if (sentimentData.sentiment === '中性') {
                sentimentAnalysisResult.value = '平稳的一天，继续加油。';
            }
        } else {
            console.error('获取情感分析结果失败1', response.msg);
        }
    } catch (error) {
        console.error('获取情感分析结果失败', error);
    }
};

// 表格验证
// 在 onValidate 方法中，在成功提交日报后调用 fetchSentimentAnalysis
const onValidate = (formEl: FormInstance | undefined) => {
    if (state.tableData.data.length <= 0) return ElMessage.warning('请先点击增加一项工作');
    const dateValue = Array.isArray(route.query.date) ? route.query.date[0] : route.query.date;
    if (dateValue) {
        const parsedDate = new Date(dateValue);

        if (!isWithinSevenDaysFromToday(new Date(parsedDate))) {
            ElMessage.success('超过填报规定日期！');
            return;
        }
        if (isDaysFromToday(new Date(parsedDate))) {
            ElMessage.success('未来的事情未来做！');
            return;
        }
    }
    if (!formEl) return;
    formEl.validate((valid) => {
        if (!valid) return ElMessage.warning('表格项必填未填');
        if (ReportTotalTime.value >= TotalTime.value) {
            ElMessage.success('超出正常工作时长');
            return;
        }
        disabledinput.value = true;
        state.tableData.data.forEach((item) => {
            state.tableData.option.forEach((item2) => {
                if (item.content === item2.value) {
                    item.content = item2.label;
                    item.name = item2.value;
                }
            });
        });

        console.log(state.tableData.data);
        if (route.query.dailyReportId || xiugai.value) {
            useReport
                .updateDailyReport({
                    date: route.query.date ? route.query.date : formatDate(new Date(), 'YYYY-mm-dd'),
                    dailyWorkDetailList: state.tableData.data,
                    reportId: route.query.dailyReportId ? route.query.dailyReportId : reportId.value,
                })
                .then((res) => {
                    console.log(res);
                    disabledinput.value = false;

                    if (res.code == 200) {
                        ElMessage.success('提交成功');
                        fetchSentimentAnalysis(); // 在这里调用 fetchSentimentAnalysis
                    } else {
                        ElMessage.success(res.msg);
                        return;
                    }
                });
            mittBus.emit('onCurrentContextmenuClick', Object.assign({}, { contextMenuClickId: 1, ...route }));
        } else {
            useReport
                .addDailyReport({
                    date: route.query.date ? route.query.date : formatDate(new Date(), 'YYYY-mm-dd'),
                    dailyWorkDetailList: state.tableData.data,
                })
                .then((res) => {
                    console.log(res);
                    disabledinput.value = false;

                    if (res.code == 200) {
                        ElMessage.success('提交成功');
                        fetchSentimentAnalysis(); // 在这里调用 fetchSentimentAnalysis
                    } else {
                        ElMessage.success(res.msg);
                        return;
                    }
                });
            mittBus.emit('onCurrentContextmenuClick', Object.assign({}, { contextMenuClickId: 1, ...route }));
        }
    });
};
// 新增一行
const onAddRow = () => {
    state.tableData.data.push({
        content: '',
        name: '',
        jobDuration: '',
        completionStatus: '100',
        jobDescribe: '',
    });
    
    tableRef.value.doLayout();
    nextTick(() => {
        tableRef.value.setScrollTop(1000000);
    });
};

const handleDelete = (index: number, row: any) => {
    state.tableData.data.splice(index, 1);
};

interface ClassifyItem {
    content: string;
    name: string;
    jobDescribe: string;
    completionStatus: number;
    jobDuration: string;
}

// 页面加载时
onMounted(() => {
    if (route.query.date) {
        date.value = route.query.date.toString();
    } else {
        date.value = formatDate(new Date(), 'YYYY-mm-dd');
    }

    // 获取分类列表
    useReport
        .getClassifyList()
        .then((res) => {
            TotalTime.value = res.data?.TotalTime ?? '8';
            const list = res.data?.classifyList;
            if (Array.isArray(list) && list.length > 0) {
                list.forEach((item: ClassifyItem) => {
                    state.tableData.option.push({
                        value: item.name,
                        label: item.content,
                    });
                });
            } else {
                ElMessage.warning('暂无可用工作类型，请联系管理员配置岗位方案');
            }
        })
        .catch((err) => {
            console.error('获取分类列表失败', err);
        });

    if (route.query.date || route.query.dailyReportId) {
        disabledinput.value = false;
        useReport
            .getDailyReportByDateAndNt({
                date: route.query.date,
                ntNumber: Local.get('user').userName,
            })
            .then((res) => {
                console.log(res);
                TotalTime.value = res.data.TotalTime;
                res.data[0].dailyWorkDetailList.forEach((item: ClassifyItem) => {
                    state.tableData.data.push({
                        content: item.content,
                        name: item.name,
                        completionStatus: item.completionStatus,
                        jobDescribe: item.jobDescribe,
                        jobDuration: item.jobDuration,
                    });
                });
                // 初始化 allJobDescriptions
                allJobDescriptions.value = state.tableData.data.map(item => item.jobDescribe).join('\n');
                fetchSentimentAnalysis(); // 调用情感分析方法
            })
            .catch((err) => {
                console.error('获取日报失败', err);
            });
    } else {
        useReport
            .getDailyReportByDateAndNt({
                date: formatDate(new Date(), 'YYYY-mm-dd'),
                ntNumber: Local.get('user').userName,
            })
            .then((res) => {
                console.log(res);
                TotalTime.value = res.data.TotalTime;
                disabledinput.value = false;
                if (res.data.length > 0) {
                    xiugai.value = true;
                    reportId.value = res.data[0].dailyWorkDetailList[0].jobId.toString();
                    res.data[0].dailyWorkDetailList.forEach((item: ClassifyItem) => {
                        state.tableData.data.push({
                            content: item.content,
                            name: item.name,
                            completionStatus: item.completionStatus,
                            jobDescribe: item.jobDescribe,
                            jobDuration: item.jobDuration,
                        });
                    });
                    // 初始化 allJobDescriptions
                    allJobDescriptions.value = state.tableData.data.map(item => item.jobDescribe).join('\n');
                    fetchSentimentAnalysis(); // 调用情感分析方法
                }
            })
            .catch((err) => {
                console.error('获取日报失败', err);
            });
    }
});

// 不用监听 state.tableData.data 的变化
watch(
    () => state.tableData.data,
    (newData) => {
        allJobDescriptions.value = newData.map(item => item.jobDescribe).join('\n');
        // fetchSentimentAnalysis(); // 调用情感分析方法
    },
    { deep: true }
);

// 监听 ReportTotalTime 的变化
watch(
    () => state.tableData.data,
    (New) => {
        ReportTotalTime.value = 0;
        New.forEach((item) => {
            if (isNaN(parseFloat(item.jobDuration))) {
                item.jobDuration = '0';
            }
            if (isNaN(parseInt(item.completionStatus))) {
                item.completionStatus = 0;
            }
            ReportTotalTime.value += parseFloat(item.jobDuration);
        });
    },
    { deep: true }
);






// 由于页面缓存原因，keep-alive
onActivated(() => { });

// 监听 pinia 中是否开启深色主题
watch(
    () => themeConfig.value.isIsDark,
    (isIsDark) => {
        nextTick(() => {
            setTimeout(() => { }, 500);
            setTimeout(() => { }, 700);
            setTimeout(() => { }, 1000);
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

    .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center; // 确保内容垂直居中对齐
    }

    :deep(.el-card__header) {
        padding: 15px 20px;
        background-color: #f8f8f8;
        border-bottom: 1px solid #ebeef5;
    }

    :deep(.el-card__body) {
        padding: 20px;
    }

    :deep(.el-table) {
        margin-top: 15px;
    }

    :deep(.el-table__header-wrapper) {
        th {
            background-color: #f8f8f8;
        }
    }

    :deep(.el-table__row) {
        td {
            padding: 12px 0;
        }
    }

    :deep(.el-form-item) {
        margin-bottom: 10px;
    }

    :deep(.el-input-number) {
        width: 100%;
    }

    :deep(.el-select) {
        width: 100%;
    }

    :deep(.el-textarea) {
        width: 100%;
    }

    :deep(.el-button) {
        margin-right: 10px;
    }

    :deep(.el-button--text) {
        padding: 0;
        margin-right: 5px;
    }

    .flex {
        display: flex;
        align-items: center;
    }

    .flex-margin {
        margin-left: auto;
    }

    .sentiment-analysis {
        margin-top: 20px;
        padding: 15px;
        background-color: #b0dd98;
        border-radius: 4px;
        border: 1px solid #e1f3d8;

        p {
            margin: 0;
            font-size: 14px;
            color: #606266;
        }

        .emotion-icon {
            margin-top: 10px;
            font-size: 24px;

            .el-icon {
                margin-right: 5px;
            }
        }
    }

    .el-icon-smile {
        color: #67c23a;
    }

    .el-icon-expressionless {
        color: #e6a23c;
    }

    .el-icon-cry {
        color: #f56c6c;
    }    

    
 
 
}


</style>