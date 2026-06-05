<!-- src/views/report/LeaveHistory.vue -->
<template>
  <div class="leave-history-page">
    <LeaveHistoryComponent :leaveHistory="leaveHistory" :totalLeaveDays="totalLeaveDays" />
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, onMounted } from 'vue';
import { useReportApi } from '/@/api/report/index';
import LeaveHistoryComponent from './LeaveHistoryComponent.vue';

export default defineComponent({
  name: 'LeaveHistory',
  components: {
    LeaveHistoryComponent,
  },
  setup() {
    const leaveHistory = ref([]);
    const totalLeaveDays = ref(0);
    const reportApi = useReportApi();
    const currentPerson = ref<any>(null); // 定义 currentPerson 变量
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
      fetchLeaveHistory();
    });

    const fetchLeaveHistory = async () => {
      try {
        const response = await reportApi.getAllLeaveReportByNtnumber({ ntNumber: currentPerson.value.ntNumber });
        if (response.code === 200) {
          leaveHistory.value = response.data;
          // 计算总请假天数（排除节假日）
          totalLeaveDays.value = response.data.reduce((total, record) => total + record.leaveDays, 0);
        } else {
          console.error(`请假历史记录获取失败: ${response.message}`);
        }
      } catch (error) {
        console.error('获取请假历史记录时发生错误:', error);
      }
    };

    return {
      leaveHistory,
      totalLeaveDays,
    };
  },
});
</script>

<style scoped>
.leave-history-page {
  padding: 20px;
}
</style>