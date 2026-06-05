<template>
  <div class="leave-history-container">
    <el-card>
      <template #header>
        <h1>请假历史</h1>
      </template>
      <el-table :data="leaveRecords" style="width: 100%">
        <el-table-column prop="name" label="姓名" width="180"></el-table-column>
        <el-table-column prop="startDate" label="起始日期" width="180">
          <template #default="scope">
            {{ formatDateRange(scope.row.startDate, scope.row.endDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="leaveDays" label="请假天数" width="120">
          <template #default="scope">
            {{ scope.row.leaveDays }}
          </template>
        </el-table-column>
        <el-table-column prop="department" label="部门" width="180">
          <template #default="scope">
            {{ scope.row.department }}
          </template>
        </el-table-column>
        <el-table-column prop="leaveReason" label="请假原因">
          <template #default="scope">
            <span ref="leaveReasonSpan" :style="{ '--leave-reason-width': `${scope.row.leaveReasonWidth}px` }">{{ scope.row.remarks }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="comments" label="审核意见" width="180">
          <template #default="scope">
            {{ scope.row.comments }}
          </template>
        </el-table-column>
        <el-table-column label="审核" width="180">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.isApproved)">
              {{ getStatusText(scope.row.isApproved) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import { useReportApi } from '/@/api/report/index';
import { Local } from '/@/utils/storage';

export default {
  name: 'LeaveHistoryComponent',
  data() {
    return {
      leaveRecords: [],
      ntNumber: '', // 当前登录用户的ntNumber
    };
  },
  created() {
    this.fetchUserInfo();
    this.fetchLeaveRecords();
  },
  methods: {
    fetchUserInfo() {
      const userInfos = Local.get('user');
      if (userInfos) {
        this.ntNumber = userInfos.userName; // 假设 userName 就是 ntNumber
      } else {
        console.error('用户信息未找到');
      }
    },

    async fetchLeaveRecords() {
      try {
        const response = await useReportApi().getAllLeaveReportByNtnumber({ ntNumber: this.ntNumber });
        this.leaveRecords = response.data;
      } catch (error) {
        console.error('获取请假记录失败:', error);
      }
    },

    formatDateRange(startDate, endDate) {
      const start = new Date(startDate).toLocaleDateString();
      const end = new Date(endDate).toLocaleDateString();
      return `${start} - ${end}`;
    },

    getStatusText(isApproved) {
      return isApproved === 1 ? '已通过' : '审核中';
    },

    getStatusType(isApproved) {
      return isApproved === 1 ? 'success' : 'warning';
    }
  },
};
</script>


<style scoped>
.leave-history-container {
  width: 100%;
  padding: 20px;
}

.el-card {
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.el-table {
  margin-top: 20px;
}

.el-table th,
.el-table td {
  font-size: 14px;
  color: #333;
}

.el-table .cell {
  position: relative;
}

.el-table .cell::after {
  content: '';
  position: absolute;
  right: 0;
  top: 0;
  bottom: 0;
  width: calc(100% - var(--leave-reason-width));
  background-color: lightgray;
}

.el-button {
  margin-right: 10px;
}

.el-button:last-child {
  margin-right: 0;
}
</style>