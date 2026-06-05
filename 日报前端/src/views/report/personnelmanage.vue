
<template>
	<div class="ios-page home-container layout-pd">
		<el-card class="ios-hero" shadow="never">
			<div class="ios-hero-row">
				<div>
					<h1 class="ios-hero-title">人员管理</h1>
					<p class="ios-hero-sub">维护团队成员、岗位与请假记录</p>
				</div>
			</div>
			<div class="ios-stat-row">
				<div class="ios-stat ios-stat--violet"><span class="ios-stat-label">人数</span><span class="ios-stat-num">{{ state.personnelData.data.length }}</span></div>
			</div>
		</el-card>
		<el-card class="ios-panel" shadow="hover">
			<template #header>
				<div>
				  <div class="card-header" >
					  <h2 class="panel-title">人员列表</h2>
                      
					  <el-button size="default"  type="primary" @click="onAddPersonnel">新增人员</el-button>
				  </div>
					
				</div>
			</template>

			<el-form ref="personnelFormRef" :model="state.personnelData" size="default">
				<el-table 
                 ref="personnelTableRef" 
                 :data="paginatedData"
       
                  stripe  
                  border 
                  class="module-table-personnel"
        
                 >
       
					<el-table-column label="序号" width="55"  align="center">
            <template #default="scope">
                <!-- {{ scope.$index + 1  }} -->
                {{ (currentPage - 1) * pageSize + scope.$index + 1 }}
            </template>
          </el-table-column>
					<el-table-column
						v-for="(item, index) in state.personnelData.header"
						:key="index"
						show-overflow-tooltip
						:prop="item.prop"
						:width="item.width"
						:label="item.label"
                        :min-width="item.minWidth"
                        align="center"
                       
					>

                    <template #default="scope">
                        <div @click="onEditPersonnel(scope.row)"> <!-- 点击事件 -->
                         <span>{{ scope.row[item.prop] }}</span> <!-- 显示当前列的值 -->
                        </div>
                   </template>
						<template v-slot:header>
							<span v-if="item.isRequired" class="color-danger">*</span>
							<span class="pl5">{{ item.label }}</span>
						</template>
						
					</el-table-column>
					<el-table-column  label="操作" width="200"  align="center"  fixed="right" >
						<template #default="scope">
							<el-button text size="small" type="primary" @click="onEditPersonnel(scope.row)">编辑</el-button>
                            <el-button text size="small" type="danger" @click="deletePersonnel(scope.row.id)">删除</el-button>
                           <!-- <el-button text size="small" type="danger" @click="openDeleteDialog(scope.row.id)">删除</el-button> -->
                            <el-button text size="small" type="warning" @click="openLeaveDialog(scope.row)" >请假</el-button>
                            <el-button text size="small" type="info" @click="resetPassword(scope.row)">重置密码</el-button>
				
            
						</template>
					</el-table-column>
				</el-table>
			</el-form>
<br>
      <!-- 分页 -->
			<el-pagination
				class="mt-4"
				:current-page="currentPage"
				:page-size="pageSize"
				:total="state.personnelData.data.length"
				:page-sizes="[ 10, 20, 30]"
				:layout=" 'total, sizes, prev, pager, next, jumper' "
				@current-change="handleCurrentChange"
				@size-change="handleSizeChange"
			/>
			
			<!-- <el-row class="flex mt15">
				<div class="flex-margin">
					<el-button
						size="default"
						type="success"
						@click="onSubmit(personnelFormRef)"
						:disabled="disabledinput"
					>提交人员信息</el-button>
				</div>
			</el-row> -->
		</el-card>

		<el-dialog
			v-model="dialogVisible"
			:title="isEditing ? '编辑人员' : '新增人员'"
			width="520px"
			append-to-body
			destroy-on-close
			align-center
			class="personnel-dialog"
		>
			<el-form :model="newPersonnel" ref="formRef" label-width="110px">
				<el-form-item label="姓名" prop="name">
					<el-input v-model="newPersonnel.name" />
				</el-form-item>
				<el-form-item label="工号" prop="id">
					<el-input v-model="newPersonnel.jobNumber" />
				</el-form-item>
				<el-form-item label="NT">
					<el-input v-model="newPersonnel.ntNumber" />
				</el-form-item>
				<el-form-item label="所属部门">
					<el-input v-model="newPersonnel.deptName" disabled />
				</el-form-item>
				<el-form-item label="岗位级别">
					<el-select v-model="newPersonnel.postName" placeholder="请选择岗位级别" filterable style="width: 100%" @change="onPostChange">
						<el-option v-for="item in postList" :key="item.id" :label="item.dept || item.post" :value="item.dept || item.post" />
					</el-select>
				</el-form-item>
				<el-form-item label="工作类型">
					<el-input v-model="newPersonnel.classifies" disabled />
				</el-form-item>
				<el-form-item label="方案套用编号">
					<el-input v-model="newPersonnel.scheme" disabled />
				</el-form-item>
				<el-form-item label="基础效能级别">
					<el-input v-model="newPersonnel.efficiencyLevel" />
				</el-form-item>
				<el-form-item label="审核人">
					<el-select v-model="newPersonnel.reviewerName" placeholder="请选择审核人" filterable style="width: 100%" @change="onReviewerChange">
						<el-option v-for="item in reviewerList" :key="item.id" :label="item.name" :value="item.name" />
					</el-select>
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="dialogVisible = false">取消</el-button>
				<el-button type="primary" @click="savePersonnel">确定</el-button>
			</template>
		</el-dialog>

		<el-dialog v-model="deleteDialogVisible" title="确认请假" width="480px" append-to-body destroy-on-close align-center>
			<p class="leave-tip">请选择请假日期</p>
			<el-date-picker
				v-model="dateRange"
				type="daterange"
				range-separator="至"
				start-placeholder="开始时间"
				end-placeholder="结束时间"
				style="width: 100%"
			/>
			<el-form label-width="90px" class="leave-form">
				<el-form-item label="请假类型">
					<el-select v-model="leaveType" placeholder="请选择请假类型" style="width: 100%">
						<el-option label="年假" value="0" />
						<el-option label="病假" value="1" />
						<el-option label="事假" value="2" />
					</el-select>
				</el-form-item>
				<el-form-item label="请假说明">
					<el-input v-model="remarks" placeholder="请输入请假说明" />
				</el-form-item>
			</el-form>
			<template #footer>
				<el-button @click="deleteDialogVisible = false">取消</el-button>
				<el-button type="primary" @click="confirmLeave">确认请假</el-button>
			</template>
		</el-dialog>
	</div>
</template>



<script lang="ts">

import {reactive, ref, onMounted , computed} from 'vue';
import { ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus';

import { ElMessage, ElMessageBox } from 'element-plus';
import { CirclePlus, Edit, Minus, CircleCloseFilled } from '@element-plus/icons-vue';
import type { FormInstance, ElDatePicker  } from 'element-plus';
import { useReportApi } from '/@/api/report/index';
import { formatDate, isWithinSevenDaysFromToday, isDaysFromToday, getYestday } from '/@/utils/formatTime';
const useReport = useReportApi();
import type { CalendarDateType, CalendarInstance } from 'element-plus';
import { Local } from '/@/utils/storage';
import { log } from 'util';
interface Personnel {
    id?: string;// 添加员工id
    phone: string; // 添加手机号
    postId: number; // 添加部门id
    reviewerId: number; // 添加审核人id
    name: string;
    jobNumber: string;
    ntNumber: string;
    // postName: string;
    // weight: string;
    postName: string;
    deptName: string;
    classifies: string;
    reviewerName: string;
    scheme: string;
    efficiencyLevel: string;
    status: string;
    
}

interface PersonnelData {
    header: Array<{ 
      label: string; 
      prop: keyof Personnel; 
      isRequired: boolean; 
      type?: string; 
      options?: Array<{ label: string; value: string }>;
      width?: string | number; // 添加 width 属性
      minWidth?: string | number; // 添加 minWidth 属性
     }>;
    data: Personnel[];
}

export default {
  name: 'PersonnelManagement',
  setup() {
    const resolveDeptForApi = () => {
      const user = Local.get('user') || {};
      const d = user.dept || '';
      if (d === '技术经理' || d === '技术研发部') return '技术研发部';
      return d;
    };

		 // 控制新增编辑弹窗可见性
	 const dialogVisible = ref(false);
     const deleteDialogVisible = ref(false); // 控制请假确认弹窗可见性
     const dateRange = ref([null, null]); // 用于存储选择的日期范围
    //  const deleteType = ref('permanent'); // 新增变量，用于存储选择的删除类型


     const leaveType = ref('0'); // 请假类型
     const remarks = ref(''); // 请假说明

const openLeaveDialog = (person: Personnel) => {
    currentPersonnel.value = person; // 保存当前要请假的人员
    // console.log(currentPersonnel.value)
    leaveType.value = '0'; // 默认请假类型
    remarks.value = ''; // 清空请假说明
    dateRange.value = [null, null]; // 清空日期范围
    // dateRange.value = [new Date(), new Date()]; // 设置默认日期为今天
    deleteDialogVisible.value = true; // 打开请假弹窗
};


   

    
 // 控制周期删除选项的显示
    // const showCycleDeleteOptions = ref(false);
       
        const startDate = ref(null);
        const endDate = ref(null);
        const dateRangeText = ref('');

        const currentPersonnel = ref<Personnel | null>(null);


      

        //   const cyclicConfirmDelete = (deleteType: string) => {
            
        //     if (deleteType === 'cyclic') {
        //       showCycleDeleteOptions.value = true; 
        //     } else {
        //       showCycleDeleteOptions.value = false; 
                
        //     }
            
        //     // deleteDialogVisible.value = false;
        //     // showCycleDeleteOptions.value = false;
            
        // };

        







        
        // 新增人员的模型
        const newPersonnel = ref<Personnel>({
            id: '', // 添加员工id
            phone: '',// 添加手机号
            postId: 0, // 添加部门id
            reviewerId: 0,// 添加审核人id
            name: '',
            jobNumber: '',
            ntNumber: '',
            // postName: '',
            // weight: '',
            postName: '',
            deptName: resolveDeptForApi(),
            classifies: '',
            scheme: '',
            efficiencyLevel: '',
            status: '',
            reviewerName: '',
            // workContent: '',
        });
        //hahhaha

        
        // 获取用户角色
const getUserRole = async () => {
  const ntNumber = Local.get('user').userName; // 从本地存储获取 ntNumber
  console.log('获取用户角色'+ntNumber);
  
  const response = await useReport.getPostByNtNumber(ntNumber);
  if (response.code === 200) {
    const role = response.data.role;
    if (role === '项目经理' || role === '项目管理' || role === '区域') {
      isJobManageVisible.value = true;
    } else {
      isJobManageVisible.value = false;
    }
  } else {
    ElMessage.error('获取用户角色失败');
    isJobManageVisible.value = false;
  }
};




    // 人员列表
    const state = ref<{personnelData:PersonnelData}>({
      personnelData: {
        header: [
          
		  { label: '姓名', prop: 'name',  isRequired: true , width: '90px', minWidth: '80px'},
		  { label: '工号', prop: 'jobNumber', isRequired: true, width: '100px', minWidth: '80px'},
		  { label: 'NT', prop: 'ntNumber',  isRequired: true , width: '100px', minWidth: '80px'},
          { label: '所属部门', prop: 'deptName', type: 'select', isRequired: true,width: '120px' },
          // { label: '岗位类型', prop: 'postName',isRequired: true, width: '100px', minWidth: '80px' },
          { label: '岗位级别', prop: 'postName',isRequired: true, width: '120px', minWidth: '80px' },
        //   { label: '加权时长', prop: 'weight', type: '', isRequired: true , width: '95px'},
          { label: '工作类型', prop: 'classifies', type: 'select', isRequired: true,  minWidth: '100px'},
          { label: '方案套用编号', prop: 'scheme', type: 'select', isRequired: true,  width: '130px', minWidth: '80px'},
          { label: '基础效能级别', prop: 'efficiencyLevel', type: 'select', isRequired: true,  width: '120px', minWidth: '80px' },
          { label: '状态', prop: 'status', type: 'select', isRequired: true,  width: '75px'},
		  { label: '审核人', prop: 'reviewerName', type: 'select', isRequired: true, width: '85px'},
        ],
        data: [
          // { name: '哈哈哈', id: '123456',  nt: '123456', joblevel: '项目经理', status: '在职',programNum: 'CRM-1-XMJL-001', level: '9.6' , reportType: '开发' , weight: '1', department: '项目二部', jobType: '开发自测',auditor: '熊作立',}, 
         
        ],
      },
    });

    //获取人员信息
  const getByDeptTable = async (deptName: string, page: string, pageSize: string) => {
	useReport
		.getByDept({
			
			deptName: resolveDeptForApi(),
            page: "1",
			pageSize: "200",
		})

		.then((res) => {
      console.log("hahaha")
      console.log(res)
      console.log("API 响应:", res); // 打印 API 响应

			if (res.code == 200 && res.data.employeeList != null) {
				
          state.value.personnelData.data = []; // 清空数据
          res.data.employeeList.forEach((item: Personnel)=> {
					state.value.personnelData.data.push({
            id: item.id, // 添加员工id
            phone: item.phone,// 添加手机号
            postId: item.postId, // 添加部门id
            reviewerId: item.reviewerId, // 添加审核人id
            

						
            name: item.name,
            jobNumber: item.jobNumber,
            ntNumber: item.ntNumber,
            // postName: item.postName, 
            // weight: item. weight, 
            postName: item.postName, 
            deptName: item.deptName, 
            classifies: item.classifies, 
            reviewerName:  item.reviewerName, 
            scheme: item.scheme, 
            efficiencyLevel: item.efficiencyLevel, 
            status: item.status == '1' ? '在职' : '休假', // 状态转换
					});
				});
        console.log('人员数据:', state.value.personnelData.data); // 打印人员数据
				// state.value.personnelData.config.loading = false;
				// state.value.personnelData.config.total = res.data.sumNum;
			}
		});
};

    const disabledinput = ref(false);
    const personnelFormRef = ref(null);
    const personnelTableRef = ref(null);


    // 分页状态
    const currentPage = ref(1);
    const pageSize = ref(10);

    // 计算分页数据
    const paginatedData = computed(() => {
      const start = (currentPage.value - 1) * pageSize.value;
      const end = start + pageSize.value;
      // return state.value.personnelData.data.slice(start, end);
      const dataSlice = state.value.personnelData.data.slice(start, end);
      console.log('分页数据:', dataSlice); // 检查分页数据
      return dataSlice;
    });
    console.log('人员数据:', state.value.personnelData.data);
    //hahaha
     // 点击新增人员按钮时打开弹窗
     const onAddPersonnel = () => {

            resetNewPersonnel();//哈哈哈
            newPersonnel.value.deptName = resolveDeptForApi();
            isEditing.value = false; // 设置为新增模式哈哈哈
            dialogVisible.value = true;
           
        };

    const isEditing = ref(true); // 新增一个标志来判断是否在编辑模式

//编辑人员弹窗显示设置
    const onEditPersonnel = (person: Personnel) => {
        console.log(person);
			newPersonnel.value = { ...person }; // 填充数据
            isEditing.value = true; // 设置为编辑模式...
			dialogVisible.value = true; // 显示弹窗
		};

		


//新增编辑人员
const savePersonnel = async () => {
    console.log('当前人员数据:', newPersonnel.value); // 调试信息

    // 根据 isEditing 的状态构建请求体
    const requestBody:any = {
        name: newPersonnel.value.name,
        efficiencyLevel: newPersonnel.value.efficiencyLevel,
        jobNumber: newPersonnel.value.jobNumber,
        ntNumber: newPersonnel.value.ntNumber,
        phone: newPersonnel.value.phone,
        postId: newPersonnel.value.postId, // 获取部门id
        reviewerId: newPersonnel.value.reviewerId // 获取审核人id
    };

    // 如果是编辑模式，添加 id
    if (isEditing.value) {
        console.log(newPersonnel.value.id);
        requestBody.id = newPersonnel.value.id; // 仅在编辑时传递 id
    }

    try {
        const response = await useReport.updateUserById(requestBody); // 使用同一个接口
        if (response.code === 200) {
            if (isEditing.value) {
                // 更新成功，更新本地数据
                const index = state.value.personnelData.data.findIndex(item => item.id === newPersonnel.value.id);
                if (index !== -1) {
                    state.value.personnelData.data[index] = { ...newPersonnel.value }; // 更新现有人员数据
                }
                ElMessage.success('人员信息更新成功');
            } else {
                // 新增人员成功，添加到本地数据
                // state.value.personnelData.data.push({ ...newPersonnel.value, id: response.data.id }); // 假设返回的响应中包含新人员的 id
                ElMessage.success('新增人员成功');
                 // 新增人员成功，不再直接插入数据，而是重新调用查询人员的接口
                //  ElMessage.success('新增人员成功');
                // // 重新调用查询人员的接口
                await getByDeptTable(Local.get('user').dept, "1", "200");
            }
        } else {
            ElMessage.error(`操作失败: ${response.message}`);
        }
    } catch (error) {
        console.error('操作人员信息时发生错误:', error);
        ElMessage.error('操作人员信息失败');
    }

    dialogVisible.value = false; // 关闭弹窗
    resetNewPersonnel(); // 清空表单
};

//删除接口调用
const deletePersonnel = async (id: string) => {
    try {
         // 弹出确认删除对话框
         await ElMessageBox.confirm('您确定要删除该员工吗？', '确认删除', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
        });


        const response = await useReport.deleteById({ id }); // 调用删除接口
        if (response.code === 200) {
            // 从人员列表中移除被删除的人员
            state.value.personnelData.data = state.value.personnelData.data.filter(person => person.id !== id);
            ElMessage.success('人员删除成功');
        } else {
            ElMessage.error(`删除失败: ${response.message}`);
        }
    } catch (error) {
        
        ElMessage.error('取消删除');
    }
};


// let getList=()=>{
//     let res=awiat()
//     listenerCount.value=res.data
    
// }



		
// 打开删除确认弹窗
        // const openDeleteDialog = (person: Personnel) => {
         
        // //     let res=await homeApi(person)
        // //     console.log(res);
        // //    if(res.coe==200){
        // //     $messgae.success('删除成功')
        // //     getList()
            
        // //    }
            
            
        //     currentPersonnel.value = person; // 保存当前要删除的人员
        //     // deleteDialogVisible.value = true; // 打开请假弹窗
            
        // };

// 确认请假
const confirmLeave = async () => {
    if (!dateRange.value[0] || !dateRange.value[1]) {
        ElMessage.error('请假开始和结束日期不能为空');
        return;
    }
    if (!remarks.value) {
        ElMessage.error('请假说明不能为空');
        return;
    }

    const currentPerson = currentPersonnel.value || {
    name: '',
    id: '',
    deptName: '',
    ntNumber: '',
    jobNumber: ''
};


 // 确保 dateRange 中的日期是有效的 Date 对象
    const startDate = new Date(dateRange.value[0]);
    const endDate = new Date(dateRange.value[1]);

    // 检查日期是否有效
    if (isNaN(startDate.getTime()) || isNaN(endDate.getTime())) {
        ElMessage.error('请假日期无效');
        return;
    }

    const leaveData = {
        name: currentPerson.name, // 员工姓名
        
        employeeId: currentPerson.id, // 员工ID
        leaveType: parseInt(leaveType.value, 10),
        // startDate: formatDate(dateRange.value[0],"YYYY-MM-DD"), // 请假开始日期
        // endDate: formatDate(dateRange.value[1],"YYYY-MM-DD"), // 请假结束日期
        startDate: formatDate(startDate, "YYYY-mm-dd HH:MM:SS"), // 请假开始日期
        endDate: formatDate(endDate, "YYYY-mm-dd HH:MM:SS"), // 请假结束日期
        // leaveDays: Math.ceil((dateRange.value[1] - dateRange.value[0]) / (1000 * 60 * 60 * 24)), 
        department: currentPerson.deptName, // 部门名称
        ntNumber: currentPerson.ntNumber, // NT账号
        jobNumber: currentPerson.jobNumber, // 工号
        remarks: remarks.value, // 请假说明
        replaceOverlapping: true,
    };
    console.log(leaveData)

    try {
        const response = await useReport.addLeave(leaveData);
        console.log(response+"1112121")
        if (response.code === 200) {
            ElMessage.success(response.msg || '请假记录添加成功');
            deleteDialogVisible.value = false; // 关闭请假弹窗
            currentPersonnel.value = null; // 清空当前人员
            // 这里可以刷新人员列表或执行其他操作
        } else {
            ElMessage.error(`请假记录添加失败: ${response.message}`);
        }
    } catch (error) {
        console.error('添加请假记录时发生错误:', error);
        ElMessage.error('添加请假记录失败');
    }
};

// const reviewerList = ref([]); // 创建审核人列表的响应式变量
// interface Reviewer {
//     id:number,
//     name:string,
//     jobNumber:string,
//     ntNumber:string,
//     phone: null,
//     postId: number,
//     reviewerId: number,
//     status: number
// }

// const reviewerList = ref<Reviewer>([]); // 创建审核人列表的响应式变量 注释掉 这个打开 下面注释掉
const reviewerList=ref<any>([]) 


const getReviewerList = async () => {
    const deptName = resolveDeptForApi();
    try {
        const response = await useReport.getRoleIsProjectManager({ deptName });
        if (response.code === 200 && response.data?.length) {
            reviewerList.value = response.data;
        } else {
            reviewerList.value = [];
        }
    } catch {
        reviewerList.value = [];
    }
};



interface Post {
    id: string;
    post: string;
    dept?: string;
    scheme: string;
    workContent: string;
}

const postList = ref<Post[]>([])
// 获取岗位（工作类型，方案套用编号）列表
const getpostList = async () => {
    // const deptName = '项目二部'
    const deptName = resolveDeptForApi(); 
      useReport
      .countEmployeesByDeptAndPost({ deptName , page:'1', pageSize:'200'})
    .then((res)=>{
        if (res.code === 200) {
            postList.value = res.data.list; 
            console.log(postList.value)

        }

    })
       
      
};
const onReviewerChange = (value: string) =>{
        const selectedPost = reviewerList.value.find(item => item.name === value);
        newPersonnel.value.reviewerId = selectedPost.id

}

const onPostChange = (value: string) => {
         const selectedPost = postList.value.find(item => (item.dept || item.post) === value);
         if (selectedPost) {
           newPersonnel.value.scheme = selectedPost.scheme; // 设置方案套用编号
           newPersonnel.value.classifies = selectedPost.workContent; // 设置工作类型
           newPersonnel.value.postId = parseInt(selectedPost.id); // 设置岗位ID
      } else {
        newPersonnel.value.scheme = ''; // 清空
        newPersonnel.value.classifies = ''; // 清空
        newPersonnel.value.postId = 0; // 设置岗位ID
       }
      };
       





//重置密码逻辑
const resetPassword = async (person: Personnel  ) => {
    try {
        const confirmation = await ElMessageBox.confirm(`您确定要重置 ${person.name} 的密码吗？`, '确认重置密码', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
        });

        if (confirmation) {
            console.log(`重置密码: ${person.name}`);
            const response = await useReport.resetPwdEmp({ ntNumber: person.ntNumber });
            
            if (response.code === 200) {
                ElMessage.success('密码重置成功');
                // 这里可以调用方法刷新人员列表
                await getByDeptTable(Local.get('user').dept, "1", "200");
            } else {
                ElMessage.error(`密码重置失败: ${response.message}`);
            }
        }
    } catch (error) {
        console.error('重置密码时发生错误:', error);
        ElMessage.error('重置密码已取消');
    }
};


onMounted(async () => {
    const deptName = resolveDeptForApi();
    // const deptName = '项目二部'; 
    const page = "1"; // 默认页码
    const pageSize = "10"; // 默认每页条数
    await getByDeptTable(deptName, "1", "200"); // 调用 getByDeptTable 函数
    await getReviewerList(); // 组件挂载时调用获取审核人列表
    await getpostList(); // 组件挂载时调用获取岗位列表
});






         // 重置新人员数据
        const resetNewPersonnel = () => {
            newPersonnel.value = {
                id: '', // 添加员工id
               phone: '',// 添加手机号
               postId: 0, // 添加部门id
               reviewerId: 0, // 添加审核人id
                name: '',
                jobNumber: '',
                ntNumber: '',
                
                // weight: '',
                deptName: resolveDeptForApi(),
                classifies: '',
                postName: '',
                scheme: '',
                efficiencyLevel: '',
                status: '',
                reviewerName: ''
            };
            
        };



    const handleCurrentChange = (newPage: number) => {
      currentPage.value = newPage;
    };

    const handleSizeChange = (newSize: number) => {
      pageSize.value = newSize;
    };




    return {
      state,
      disabledinput,
      personnelFormRef,
      personnelTableRef,
      onAddPersonnel,
      onEditPersonnel,
      remarks,
      leaveType,
      // handleDeletePersonnel,
      // onSubmit,
      dialogVisible,
      deleteDialogVisible,
      confirmLeave,
    //   addPersonnel,
      newPersonnel,
      savePersonnel,
      dateRange ,
      paginatedData,
      handleCurrentChange,
      handleSizeChange,
      currentPage,  
      pageSize ,   
      
      dateRangeText,
  
      startDate,
      endDate,
      resetPassword,
      openLeaveDialog,
      getReviewerList,
      reviewerList,
      deletePersonnel,getpostList,postList,onPostChange,onReviewerChange,
      isEditing,
    };
  },
};
</script>


<style scoped lang="scss">
@use './styles/ios-vibrant.scss';

.ios-hero-row {
	display: flex;
	justify-content: space-between;
	align-items: flex-start;
}
.ios-stat-row {
	display: flex;
	gap: 12px;
	margin-top: 16px;
}
.panel-title {
	margin: 0;
	font-size: 18px;
	font-weight: 600;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.leave-tip {
	margin: 0 0 12px;
	color: #636366;
}

.leave-form {
	margin-top: 16px;
}

:deep(.personnel-dialog .el-dialog__body) {
	max-height: 65vh;
	overflow-y: auto;
}

/* .el-dialog {
    z-index: 9999; 
} */
/* .center-text {
 
  text-align: center;
  
} */
/* .el-input {
    height: 30px;
}
.el-select{
  height: 30px;
} */


</style> 
