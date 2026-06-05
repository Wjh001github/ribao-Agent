<template>
  <div class="home-container layout-pd">
    <el-card shadow="hover">
      <template #header>
        <div>
          <div class="card-header">
            <h1>工作岗位管理</h1>
          </div>
        </div>
      </template>
      <!-- 新增工作类型的对话框 -->
      <el-dialog title="编辑工作类型" v-model="dialogVisible" @close="resetForm">
        <el-form :model="newWorkType" ref="newWorkTypeFormRef" label-width="110px">
          <el-form-item label="当前工作分类">
            <el-input v-model="currentJobResponsibilities" readonly />
          </el-form-item>
          <el-form-item label="追加工作分类" prop="jobResponsible">
            <el-cascader
              v-model="newJobResponsibilities" 
              :options="cascaderOptions"
              placeholder="请选择工作分类"
              @change="updateJobResponsibilities"
              filterable
              :show-all-levels="false"
              :props="{ value: 'id', label: 'name', children: 'children' }"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="dialogVisible = false">取 消</el-button>
          <el-button type="primary" @click="addOrUpdateWorkType">{{ isEditMode ? '确 定' : '新增' }}</el-button>
        </template>
      </el-dialog>
      <!-- 表格 -->
      <el-form ref="personnelFormRef" :model="state.jobData" size="default">
        <el-table
          ref="personnelTableRef"
          :data="paginatedData"
          stripe
          border
          class="module-table-personnel"
        >
          <el-table-column label="序号" width="60" align="center">
            <template #default="scope">
              {{ (currentPage - 1) * pageSize + scope.$index + 1 }}
            </template>
          </el-table-column>
          <el-table-column
            v-for="(item, index) in state.jobData.header"
            :key="index"
            show-overflow-tooltip
            :prop="item.prop"
            :width="item.width"
            :label="item.label"
            :min-width="item.minWidth"
            align="center"
          >
            <template v-slot:default="scope">
              <span v-if="item.prop === 'dept'">{{ scope.row.dept.join(',')}}</span>
              <span v-if="item.prop === 'workContent'">{{ scope.row.workContent.join(',') }}</span>
              <span v-if="item.prop === 'post'">{{ scope.row.post }}</span>
            </template>
            <template v-slot:header>
              <span v-if="item.isRequired" class="color-danger">*</span>
              <span class="pl5">{{ item.label }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="scope">
              <el-button text size="small" type="primary" @click="onEditPersonnel(scope.row)">追加工作</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
const useReport = useReportApi();
import { Local } from '/@/utils/storage';
import { join } from 'path';


// 定义工作类型的接口
interface WorkType {
  dept: string[];
  workContent: string[];
  post: string; // 新增岗位级别字段
}

// 状态定义
const currentPage = ref(1);
const pageSize = ref(10);
const dialogVisible = ref(false);
const isEditMode = ref(false);
const newWorkType = ref<WorkType>({ dept: [], workContent: [], post: '' });
const newJobResponsibilities = ref<number[]>([]); // 修改为 number[] 以匹配 id 类型

const currentJobResponsibilities = ref('');

const cascaderOptions = ref<any[]>([]);

// 初始化示例数据
const state = ref({
  jobData: {
    header: [
      { label: '部门', prop: 'dept', isRequired: true, width: '200px', minWidth: '80px' },
      { label: '岗位级别', prop: 'post', isRequired: true, width: '200px', minWidth: '80px'},
      { label: '所有工作分类', prop: 'workContent', isRequired: true, minWidth: '500px'},
    ],
    data: [] as WorkType[],
  },
});

// 计算分页数据
const paginatedData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return state.value.jobData.data.slice(start, start + pageSize.value);
});

// 获取工作种类树
const getClassifyTree = async () => {
  const response = await useReport.getClassifyTree();
  if (response.code === 200) {
    cascaderOptions.value = buildCascaderOptions(response.data);
    console.log('获取工作种类树成功:', cascaderOptions.value);
  } else {
    ElMessage.error('获取工作种类树失败');
  }
};

const buildCascaderOptions = (data: any[]): any[] => {
  const options: any[] = [];
  const map = new Map<number, any>();

  // 将所有节点放入映射表中
  data.forEach((item) => {
    map.set(item.id, { ...item, children: [] });
  });

  // 遍历所有节点，构建树状结构
  data.forEach((item) => {
    if (item.parentId === null) {
      options.push(map.get(item.id));
    } else {
      const parent = map.get(item.parentId);
      if (parent) {
        parent.children.push(map.get(item.id));
      }
    }
  });

  return options;
};

const resolveDeptForApi = () => {
  const user = Local.get('user') || {};
  const d = user.dept || '';
  if (d === '技术经理' || d === '技术研发部') return '技术研发部';
  if (d === '区域') return '区域';
  return d;
};

const normalizeWorkContent = (wc: unknown): string[] => {
  if (Array.isArray(wc)) return wc.map(String);
  if (typeof wc === 'string' && wc.length) return wc.split(/,\s*/).filter(Boolean);
  return [];
};

const getpostList = async () => {
  const deptName = resolveDeptForApi();
  useReport
    .countEmployeesByDeptAndPost({ deptName, page: '1', pageSize: '100'})
    .then((res) => {
      if (res.code === 200 && res.data?.list?.length) {
        const list = res.data.list.map((item: any) => {
          const department = item.post || deptName;
          return {
            dept: [department],
            workContent: normalizeWorkContent(item.workContent),
            post: item.dept || item.post,
          };
        });
        state.value.jobData.data = list; // 将格式化后的数据赋值给表格数据
        console.log(state.value.jobData.data); // 打印格式化后的数据
      }
    });
};

// 方法定义
const onEditPersonnel = (row: WorkType) => {
  isEditMode.value = true;
  newWorkType.value = { ...row };

  // 确保 workContent 是数组
  if (Array.isArray(row.workContent)) {
    currentJobResponsibilities.value = row.workContent.join(', ');
  } else {
    currentJobResponsibilities.value = String(row.workContent);
    newWorkType.value.workContent = [String(row.workContent)]; // 确保 workContent 是数组
  }

  // 确保 dept 是数组
  if (typeof newWorkType.value.dept === 'string') {
    newWorkType.value.dept = [newWorkType.value.dept];
  }

  newJobResponsibilities.value = [];
  dialogVisible.value = true;
};
const addOrUpdateWorkType = () => {
  try {
    if (!newWorkType.value.dept.length || !newJobResponsibilities.value.length || !newWorkType.value.post) {
      ElMessage.error('请填写所有必填字段');
      return;
    }

    // 确保 dept 是数组
    if (typeof newWorkType.value.dept === 'string') {
      newWorkType.value.dept = [newWorkType.value.dept];
    }

    if (isEditMode.value) {
      const index = state.value.jobData.data.findIndex(item => {
        // 确保 item.dept 是一个数组
        if (typeof item.dept === 'string') {
          console.warn('item.dept is a string, converting to array:', item.dept);
          item.dept = [item.dept];
        }
        return item.dept.join(',') === newWorkType.value.dept.join(',');
      });
      if (index !== -1) {
        // 确保 workContent 是数组
        if (!Array.isArray(state.value.jobData.data[index].workContent)) {
          state.value.jobData.data[index].workContent = [state.value.jobData.data[index].workContent];
        }
        // 确保 newJobResponsibilities 是一个有效的数组
        if (Array.isArray(newJobResponsibilities.value)) {
          state.value.jobData.data[index].workContent.push(...newJobResponsibilities.value);
          state.value.jobData.data[index].workContent = Array.from(new Set(state.value.jobData.data[index].workContent));
        } else {
          console.error('newJobResponsibilities is not an array:', newJobResponsibilities.value);
          return;
        }
      } else {
        console.error('Item not found:', newWorkType.value);
        return;
      }
    } else {
      state.value.jobData.data.push({ ...newWorkType.value, workContent: newJobResponsibilities.value });
    }
    resetForm();
    dialogVisible.value = false;
  } catch (error) {
    console.error('Error in addOrUpdateWorkType:', error);
  }
};
const updateJobResponsibilities = (value: number[]) => {
  newJobResponsibilities.value = value;
  console.log('Selected Job Responsibilities:', newJobResponsibilities.value);
};

const resetForm = () => {
  newWorkType.value = { dept: [], workContent: [], post: '' };
  newJobResponsibilities.value = [];
  currentJobResponsibilities.value = '';
};

onMounted(async () => {
  await getClassifyTree();
  await getpostList();
});
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>