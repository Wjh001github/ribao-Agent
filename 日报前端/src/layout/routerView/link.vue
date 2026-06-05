<template>
  <div class="layout-padding layout-link-container">
    <div class="layout-padding-auto layout-padding-view">
      <div class="layout-link-warp">
        <i class="layout-link-icon iconfont icon-xingqiu"></i>
        <div class="layout-link-msg">页面 "{{ $t(state.title) }}" 已在新窗口中打开</div>
        <el-button class="mt30" round size="default" @click="onGotoFullPage">
          <i class="iconfont icon-lianjie"></i>
          <span>立即前往体验</span>
        </el-button>
        <!-- 展示日报信息 -->
        <div v-if="dailyReport" class="daily-report">
          <h3>{{ dailyReport.title }}</h3>
          <p>{{ dailyReport.content }}</p>
          <p>创建时间: {{ formatDate(dailyReport.createdAt) }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="layoutLinkView">
import { reactive, watch, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { verifyUrl } from '/@/utils/toolsValidate';
import { useReportApi } from '/@/api/report/index'; // 假设这是你的 API 方法


const {queryReports, getAllNotifications, createNotification, updateNotification, deleteNotification, addComment, getCommentsByNotificationId, deleteComment } = useReportApi();

// 定义变量内容
const route = useRoute();
const state = reactive<LinkViewState>({
  title: '',
  isLink: '',
});

const dailyReport = reactive({
  title: '',
  content: '',
  createdAt: '',
});

// 立即前往
const onGotoFullPage = () => {
  const { origin, pathname } = window.location;
  if (verifyUrl(<string>state.isLink)) window.open(state.isLink);
  else window.open(`${origin}${pathname}#${state.isLink}`);
};

// 获取日报数据
const fetchDailyReport = async () => {
  try {
    const response = await queryReports(); // 调用 API 获取日报数据
    dailyReport.title = response.title;
    dailyReport.content = response.content;
    dailyReport.createdAt = response.createdAt;
  } catch (error) {
    console.error('获取日报数据失败:', error);
  }
};

// 监听路由的变化，设置内容
watch(
  () => route.path,
  () => {
    state.title = <string>route.meta.title;
    state.isLink = <string>route.meta.isLink;
    fetchDailyReport(); // 每次路由变化时重新获取日报数据
  },
  {
    immediate: true,
  }
);

// 组件挂载时获取数据
onMounted(fetchDailyReport);

// 格式化日期
const formatDate = (date: string) => {
  const year = new Date(date).getFullYear();
  const month = String(new Date(date).getMonth() + 1).padStart(2, '0');
  const day = String(new Date(date).getDate()).padStart(2, '0');
  const hour = String(new Date(date).getHours()).padStart(2, '0');
  const minute = String(new Date(date).getMinutes()).padStart(2, '0');
  const second = String(new Date(date).getSeconds()).padStart(2, '0');
  return `${year}-${month}-${day} ${hour}:${minute}:${second}`;
};
</script>

<style scoped lang="scss">
.layout-link-container {
  .layout-link-warp {
    margin: auto;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    i.layout-link-icon {
      position: relative;
      font-size: 100px;
      color: var(--el-color-primary);
      &::after {
        content: '';
        position: absolute;
        left: 50px;
        top: 0;
        width: 15px;
        height: 100px;
        background: linear-gradient(
          rgba(255, 255, 255, 0.01),
          rgba(255, 255, 255, 0.01),
          rgba(255, 255, 255, 0.01),
          rgba(255, 255, 255, 0.05),
          rgba(255, 255, 255, 0.05),
          rgba(255, 255, 255, 0.05),
          rgba(235, 255, 255, 0.5),
          rgba(255, 255, 255, 0.05),
          rgba(255, 255, 255, 0.05),
          rgba(255, 255, 255, 0.05),
          rgba(255, 255, 255, 0.01),
          rgba(255, 255, 255, 0.01),
          rgba(255, 255, 255, 0.01)
        );
        transform: rotate(-15deg);
        animation: toRight 5s linear infinite;
      }
    }
    .layout-link-msg {
      font-size: 12px;
      color: var(--next-bg-topBarColor);
      opacity: 0.7;
      margin-top: 15px;
    }
  }
  .daily-report {
    margin-top: 20px;
    h3 {
      font-size: 18px;
      margin-bottom: 10px;
    }
    p {
      margin-bottom: 5px;
    }
  }
}
</style>