<!-- src/views/report/apply.vue -->
<template>
  <div class="home-container layout-pd" >
    <!-- ... -->
    <!-- 直接展示的请假表单 -->
    <div class="leave-form-container" >
      <h2>请假申请</h2>
      <p style="font-weight: 400;  margin-top :100px">请选择请假日期：</p>
      <div style="display: flex; align-items: center; margin-top: 30px;">
        <el-date-picker
          v-model="startDate"
          type="date"
          placeholder="开始日期"
          size="large"
          style="width: 48%; margin-right: 2%;"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD HH:mm:ss"
          :clearable="false"
          :editable="false"
          :disabled-date="disabledStartDate"
        />
        <el-date-picker
          v-model="endDate"
          type="date"
          placeholder="结束日期"
          size="large"
          style="width: 48%;"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD HH:mm:ss"
          :clearable="false"
          :editable="false"
          :disabled-date="disabledEndDate"
        />
      </div>
      <el-form-item label="请假类型:" class="short-form-item" style="margin-top: 20px;">
        <el-select v-model="leaveType" placeholder="请选择请假类型">
          <el-option label="年假" value="0"></el-option>
          <el-option label="病假" value="1"></el-option>
          <el-option label="事假" value="2"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="请假说明:" class="short-form-item" style="margin-top: 20px;">
        <el-input v-model="remarks" placeholder="请输入请假说明"></el-input>
      </el-form-item>
      <div style="margin-top: 30px;">
        <el-button @click="cancelLeave">取消</el-button>
        <el-button type="primary" @click="confirmLeave">确认请假</el-button>
        <el-button type="info" @click="viewLeaveHistory">查看请假历史</el-button>
      </div>
    </div>
    <!-- 添加 el-dialog 组件 -->
    <el-dialog
      title="请假历史记录"
      v-model="dialogVisible"
      width="80%"
      :before-close="handleClose"
    >
      <el-table :data="leaveHistory" style="width: 100%">
        <el-table-column prop="name" label="姓名" width="180"></el-table-column>
        <el-table-column label="请假类型" width="180">
          <template #default="scope">
            {{ leaveTypeMap[scope.row.leaveType] }}
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" width="180"></el-table-column>
        <el-table-column prop="endDate" label="结束日期" width="180"></el-table-column>
        <el-table-column prop="remarks" label="请假说明"></el-table-column>
        <el-table-column prop="comments" label="审批意见"></el-table-column>
      </el-table>
      <div class="leave-days-summary">
        <p>总请假天数（排除节假日）: {{ totalLeaveDays }} 天</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    <!-- 移除 LeaveHistoryComponent -->
    <!-- <LeaveHistoryComponent :leaveHistory="leaveHistory" /> -->
    <!-- ... -->
  </div>
</template>

<script lang="ts">
import { ref, onMounted, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { formatDate } from '/@/utils/formatTime';

const useReport = useReportApi();

export default {
  name: 'PersonnelManagement',
  setup() {
    const startDate = ref<string>(''); // 用于存储开始日期
    const endDate = ref<string>(''); // 用于存储结束日期
    const leaveType = ref('0'); // 请假类型
    const remarks = ref(''); // 请假说明
    const currentPerson = ref<any>(null); // 定义 currentPerson 变量
    const dialogVisible = ref(false); // 模态框显示状态
    const leaveHistory = ref([]); // 存储请假历史记录
    const totalLeaveDays = ref<number>(0); // 总请假天数

    // 从本地存储中获取当前用户信息
    onMounted(() => {
      const currentUser = JSON.parse(localStorage.getItem('user') || '{}');
      if (currentUser) {
        currentPerson.value = {
          name: currentUser.name,
          id: currentUser.id,
          deptName: currentUser.dept,
          ntNumber: currentUser.userName,
          jobNumber: currentUser.jobNumber,
        };
      }
    });

    const confirmLeave = async () => {
      if (!startDate.value || !endDate.value) {
        ElMessage.error('请假开始和结束日期不能为空');
        return;
      }
      if (!remarks.value) {
        ElMessage.error('请假说明不能为空');
        return;
      }

      const start = new Date(startDate.value);
      const end = new Date(endDate.value);

      if (isNaN(start.getTime()) || isNaN(end.getTime())) {
        ElMessage.error('请假日期无效');
        return;
      }

      const leaveData = {
        name: currentPerson.value.name, // 员工姓名
        employeeId: currentPerson.value.id, // 员工ID
        leaveType: leaveType.value, // 请假类型
        startDate: formatDate(start, "YYYY-mm-dd HH:MM:SS"), // 请假开始日期
        endDate: formatDate(end, "YYYY-mm-dd HH:MM:SS"), // 请假结束日期
        department: currentPerson.value.deptName, // 部门名称
        ntNumber: currentPerson.value.ntNumber, // NT账号
        jobNumber: currentPerson.value.jobNumber, // 工号
        remarks: remarks.value, // 请假说明
        replaceOverlapping: true,
      };

      try {
        const response = await useReport.addLeave(leaveData);
        if (response.code === 200) {
          ElMessage.success(response.msg || '请假记录添加成功');
          // 这里可以刷新人员列表或执行其他操作
        } else {
          ElMessage.error(`请假记录添加失败: ${response.message}`);
        }
      } catch (error) {
        console.error('添加请假记录时发生错误:', error);
        ElMessage.error('添加请假记录失败');
      }
    };

    const cancelLeave = () => {
      // 清空输入字段
      startDate.value = '';
      endDate.value = '';
      leaveType.value = '0';
      remarks.value = '';
    };

    const viewLeaveHistory = () => {
      // 打开模态框
      dialogVisible.value = true;
      fetchLeaveHistory();
    };

    // 获取请假历史记录
    const fetchLeaveHistory = async () => {
      try {
        const response = await useReport.getAllLeaveReportByNtnumber({ ntNumber: currentPerson.value.ntNumber });
        if (response.code === 200) {
          leaveHistory.value = response.data;
          fetchTotalLeaveDays();
        } else {
          console.error(`获取请假历史记录失败: ${response.message}`);
        }
      } catch (error) {
        console.error('获取请假历史记录时发生错误:', error);
      }
    };

    // 获取总请假天数
    const fetchTotalLeaveDays = async () => {
      try {
        const response = await useReport.countTotalLeaveDays({ ntNumber: currentPerson.value.ntNumber });
        if (response.code === 200) {
          totalLeaveDays.value = response.data;
        } else {
          console.error(`获取总请假天数失败: ${response.message}`);
        }
      } catch (error) {
        console.error('获取总请假天数时发生错误:', error);
      }
    };

    // 禁用过去的日期
    const disabledStartDate = (time: Date) => {
      return time.getTime() < Date.now() - 86400000;
    };

    // 禁用结束日期在开始日期之前的日期
    const disabledEndDate = (time: Date) => {
      if (startDate.value) {
        return time.getTime() < new Date(startDate.value).getTime() - 86400000;
      }
      return time.getTime() < Date.now() - 86400000;
    };

    // 监听 startDate 和 endDate 的变化
    watch(startDate, (newStartDate) => {
      if (newStartDate && endDate.value && new Date(newStartDate).getTime() > new Date(endDate.value).getTime()) {
        endDate.value = '';
      }
    });

    watch(endDate, (newEndDate) => {
      if (newEndDate && startDate.value && new Date(newEndDate).getTime() < new Date(startDate.value).getTime()) {
        startDate.value = '';
      }
    });

    // 计算属性，用于映射 leaveType 数字到汉字描述
    const leaveTypeMap = {
      '0': '年假',
      '1': '病假',
      '2': '事假',
    };

    return {
      startDate,
      endDate,
      leaveType,
      remarks,
      confirmLeave,
      cancelLeave,
      viewLeaveHistory,
      dialogVisible,
      leaveHistory,
      totalLeaveDays,
      leaveTypeMap,
      disabledStartDate,
      disabledEndDate,
      handleClose() {
        dialogVisible.value = false;
      },
    };
  },
};
</script>

<style scoped>
.leave-form-container {
  width: 1200px;
  margin: 0 auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.el-date-editor--date.el-input__inner {
  padding: 0 10px;
}

.el-date-editor .el-input__inner {
  background: none;
  border: none;
  outline: none;
}

.short-form-item {
  margin-bottom: 20px;
}

.leave-days-summary {
  margin-top: 20px;
  text-align: right;
}
</style>