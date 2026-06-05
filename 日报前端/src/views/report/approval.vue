<template>
  <div class="approval-container">
    <el-card>
      <template #header>
        <h1>请假审批</h1>
      </template>
      <el-tabs type="border-card">
        <el-tab-pane v-if="hasLowers" label="一级下属">
          <el-table :data="lowers" style="width: 100%">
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
            <el-table-column label="审批" width="180">
              <template #default="scope">
                <el-button v-if="scope.row.isApproved !== 1" size="small" type="success" @click="showApprovalDialog(scope.row)">审批</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane v-if="hasAllLowers" label="所有下属">
          <el-table :data="allLowers" style="width: 100%">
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
            <el-table-column label="审批" width="180">
              <template #default="scope">
                <el-button v-if="scope.row.isApproved !== 1" size="small" type="success" @click="showApprovalDialog(scope.row)">审批</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="所有请假记录">
          <div>
            <el-radio-group v-model="viewMode" size="small" v-if="hasAllLowers">
              <el-radio-button label="all">所有</el-radio-button>
              <el-radio-button label="unapproved">未审核</el-radio-button>
              <el-radio-button label="approved">已审核</el-radio-button>
            </el-radio-group>
            <el-table :data="allLeaveRecords" style="width: 100%">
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
              <el-table-column v-if="!isEmployee" label="审批" width="180">
                <template #default="scope">
                  <el-button v-if="scope.row.isApproved !== 1" size="small" type="success" @click="showApprovalDialog(scope.row)">审批</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 审批确认对话框 -->
    <el-dialog title="审批确认" v-model="dialogVisible" width="30%">
      <span>确定要审批“{{ selectedRecord.name }}”请假 {{ selectedRecord.leaveDays }} 天吗？</span>
      <el-input v-model="leaveComment" placeholder="请输入请假意见" type="textarea" :rows="4" style="margin-top: 10px;"></el-input>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmApprove">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { useReportApi } from '/@/api/report/index';
import { Local } from '/@/utils/storage';

export default {
  name: 'Approval',
  data() {
    return {
      lowers: [],
      allLowers: [],
      allLeaveRecords: [],
      dialogVisible: false,
      selectedRecord: null,
      leaveComment: '',
      ntNumber: '', // 当前登录用户的ntNumber
      viewMode: 'all', // 默认显示所有记录，可选值: 'all', 'approved', 'unapproved'
      hasLowers: false, // 标志变量，用于判断是否有下属
      hasAllLowers: false, // 标志变量，用于判断是否有所有下属
      isEmployee: true,//假设开始是普通员工
    };
  },
  created() {
    this.fetchUserInfo();
    this.fetchLowers();
    this.fetchAllLowers();
    this.fetchAllLeaveRecords();
    this.fetchAllLeaved();
    this.fetchAllLeaveing();
  },
  watch: {
    viewMode: {
      handler(newVal) {
        this.fetchAllLeaveRecords();
      },
      immediate: true,
    },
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

    formatDateRange(startDate, endDate) {
      const start = new Date(startDate).toLocaleDateString();
      const end = new Date(endDate).toLocaleDateString();
      return `${start} - ${end}`;
    },

    async fetchAllLeaved() {
      try {
        const response = await useReportApi().getLeaveRecords();
        console.log('Get Leave Records Response:', response.data);
        this.allLeaved = response.data;
      } catch (error) {
        console.error('获取已审核请假记录失败:', error);
      }
    },

    async fetchAllLeaveing() {
      try {
        const response = await useReportApi().getAllLeaving();
        this.allLeaving = response.data;
        console.log('Get Leave Records Response:', response.data);
      } catch (error) {
        console.error('获取正在审核的请假记录失败:', error);
      }
    },

    async fetchLowers() {
      try {
        const response = await useReportApi().getLowers({
          ntNumber: this.ntNumber,
          date: '2021-10-01'
        });
        console.log('Get Lowers Response:', response.data); // 打印响应数据
        this.lowers = response.data;

        // 设置标志变量
        this.hasLowers = this.lowers && this.lowers.length > 0;

        // 提取 ntNumber
        const lowerNtnumber = this.lowers.map(item => item.employee.ntNumber);
        console.log('Lower ntNumbers:', lowerNtnumber);

        // 获取请假记录
        const leaveRecordsLowers = await useReportApi().getLeaveRecordsByNtNumbers(lowerNtnumber);
        console.log('Leave Records:', leaveRecordsLowers);
        // 将请假记录附加到每个下属对象上
        // this.lowers.forEach(item => {
        //   item.leaveLowList = leaveRecordsLowers[item.employee.ntNumber] || [];
        // });
        this.lowers = leaveRecordsLowers.data;

      } catch (error) {
        console.error('获取一级下属失败:', error);
        this.hasLowers = false;
      }
    },

    async fetchAllLowers() {
      try {
        const response = await useReportApi().getAllLowers({
          ntNumber: this.ntNumber,
          date: '2021-10-01'
        });
        console.log('Get All Lowers Response:', response.data); // 打印响应数据
        this.allLowers = response.data;

        // 设置标志变量
        this.hasAllLowers = this.allLowers && this.allLowers.length > 0;

        // 提取 ntNumber
        const allLowerNtnumber = this.allLowers.map(item => item.employee.ntNumber);
        console.log('All Lower ntNumbers:', allLowerNtnumber);

        // 获取请假记录
        const leaveRecordsAllLowers = await useReportApi().getLeaveRecordsByNtNumbers(allLowerNtnumber);
        console.log('All Lower Leave Records:', leaveRecordsAllLowers);
        // 将请假记录附加到每个下属对象上
        // this.allLowers.forEach(item => {
        //   item.leaveRecords = leaveRecordsAllLowers[item.employee.ntNumber] || [];
        // });

        this.allLowers = leaveRecordsAllLowers.data;
      } catch (error) {
        console.error('获取所有下属失败:', error);
        this.hasAllLowers = false;
      }
    },

    async fetchAllLeaveRecords() {
      try {
        if (!this.hasLowers && !this.hasAllLowers) {
          // 如果一级下属和所有下属都为空，则获取当前登录用户的请假记录
          const response = await useReportApi().getAllLeaveReportByNtnumber({ ntNumber: this.ntNumber });
          this.allLeaveRecords = response.data;//

        } else {
          let response;
          if (this.viewMode === 'approved') {
            // 获取已审核的请假记录
            response = await useReportApi().getAllLeaved();
            console.log('Get Approved Leave Records:', response.data); // 调试信息
          } else if (this.viewMode === 'unapproved') {
            // 获取未审核的请假记录
            response = await useReportApi().getAllLeaving();
            console.log('Get Unapproved Leave Records:', response.data); // 调试信息
          } else {
            // 获取所有请假记录
            response = await useReportApi().getAllLeaveReport();
            console.log('Get All Leave Records:', response.data); // 调试信息
          }
          this.allLeaveRecords = response.data;
        }
      } catch (error) {
        console.error('获取请假记录失败:', error);
      }
    },

    async approveLeave(employeeId) {
      try {
        await this.approveLeaveRequest(employeeId, 1, '');
        this.$message.success('批准成功');
        this.fetchLowers();
        this.fetchAllLowers();
        this.fetchAllLeaveRecords(); // 刷新所有请假记录
      } catch (error) {
        console.error('批准请假失败:', error);
        this.$message.error('批准失败');
      }
    },

    async rejectLeave(employeeId) {
      try {
        await this.approveLeaveRequest(employeeId, 0, '');
        this.$message.success('拒绝成功');
        this.fetchLowers();
        this.fetchAllLowers();
        this.fetchAllLeaveRecords(); // 刷新所有请假记录
      } catch (error) {
        console.error('拒绝请假失败:', error);
        this.$message.error('拒绝失败');
      }
    },

    async approveLeaveRequest(leaveId, isApproved, comments) {
      console.log('Approve Leave Request:', leaveId, isApproved, comments); // 调试信息
      return useReportApi().approveLeave({ leaveId, comments, ntNumber: this.selectedRecord.ntNumber });
    },

    calculateLeaveReasonWidth() {
      this.$nextTick(() => {
        this.allLeaveRecords.forEach((record, index) => {
          const leaveReasonSpan = this.$refs.leaveReasonSpan[index];
          if (leaveReasonSpan) {
            const leaveReasonWidth = leaveReasonSpan.getBoundingClientRect().width;
            this.$set(record, 'leaveReasonWidth', leaveReasonWidth);
          }
        });
      });
    },

    showApprovalDialog(record) {
      console.log('Selected Record:', record); // 调试信息
      if (record) {
        this.selectedRecord = record;
        this.dialogVisible = true;
        this.leaveComment = ''; // 清空请假意见

        console.log('Dialog Visible:', this.dialogVisible); // 调试信息
      } else {
        console.error('Selected Record is null or undefined'); // 调试信息
      }
    },

    async confirmApprove() {
      // 点击之后需要将对话框关闭，dialogVisible设置为false
      this.dialogVisible = false;
      if (this.selectedRecord) {
        console.log('Confirm Approve:', this.selectedRecord, this.leaveComment); // 调试信息
        try {
          await this.approveLeaveRequest(this.selectedRecord.id, 1, this.leaveComment);
          this.$message.success('批准成功');
        } catch (error) {
          console.error('批准请假失败:', error);
          this.$message.error('批准失败');
        } finally {
          this.dialogVisible = false;
          this.selectedRecord = null;
          this.leaveComment = ''; // 清空请假意见
          this.fetchLowers();
          this.fetchAllLowers();
          this.fetchAllLeaveRecords(); // 刷新所有请假记录
        }
      } else {
        console.error('Selected Record is null or undefined'); // 调试信息
      }
    },

    getStatusText(isApproved) {
      return isApproved === 1 ? '已通过' : '审核中';
    },

    getStatusStyle(isApproved) {
      return isApproved === 1 ? { color: 'green' } : { color: 'blue' };
    },

    getStatusType(isApproved) {
      return isApproved === 1 ? 'success' : 'warning';
    }
  },
};
</script>
<style scoped>
.approval-container {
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

.el-dialog {
  border-radius: 10px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.el-input {
  margin-bottom: 10px;
}
</style>