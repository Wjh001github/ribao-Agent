import request from '/@/utils/request';

// 在文件顶部定义类型
interface NotificationComment {
	id: number;
	content: string;
	notificationId: number;
	userId: number;
	createdAt: string;
}

interface LapInfo {
	lapId: number; // 报销记录ID
	name: string; // 报销人的姓名
	ntNumber: string; // 报销人的NT账号
	lapState: number; // 报销状态
	action: string; // 操作类型
	endTime: Date; // 报销结束时间
	duration: number; // 报销时长
	startTime: Date; // 报销开始时间
	reviewerId: number; // 报销人的ID，即日报的审核人ID
	postId: number; // 部门岗位ID，用于展示该员工的部门信息

}

interface PositionPlan {
	id: number;
	content: string;
	// 其他字段...
}
/**
 * （不建议写成 request.post(xxx)，因为这样 post 时，无法 params 与 data 同时传参）
 *
 * 日报api接口集合
 * 
 * @method addClassify 添加工作种类
 * @method getClassifyTree 查看工作种类树
 * @method addEmployeeLeave 添加请假记录
 * @method getLeaveList 查看请假记录
 * @method addDailyReport 添加日报
 * @method getClassifyList 查看工作内容
 * @method updateDailyReport 修改日报
 * @method addReview 审核日报
 * @method getDailyReportDatesByMonthAndNt 查看当月填报日期
 * @method getDailyReportByDateAndNt 查看对应日期日报
 * @method getLowers 获取一级下属
 * @method getAllLowers 获取所有下属
 */

const API = ''
// const API = '/gongzuoribao/api'
export function useReportApi() {

	return {

		//查询ID所对应的部门
		getIdByDept: () => {
			return request({
				url: API + '/employeePosition/getAll',
				method: 'get',
			})
		},

		// 查看审核人
		getRoleIsProjectManager: (params?: object) => {
			return request({
				url: API + '/employee/getRoleIsProjectManager',
				method: 'get',
				params,
			});
		},

		// 查看审核人
		getRoleManager: (deptName: string) => {
			return request({
				url: API + '/employee/getRoleIsProjectManager',
				method: 'get',
				params:{
					deptName
				}
			});
		},

		// 查询传入审核人id和postId查出对应的审核人姓名和自己所属的部门
		getReviewerNameAndDeptName: (reviewerId: string, postId: string) => {
			return request({
				url: API + '/employee/getReviewerNameAndDeptName',
				method: 'get',
				params: {
					reviewerId,
					postId
				}
			});
		},

		//查询传入ntnumber的报销单数据
		getLapByNtNumber: (ntNumber: string) => {
			return request({
				url: API + '/Lap/getntNumber',
				method: 'get',
				params: {
					ntNumber
				}
			});
		},

		// 查询传入ntNumber的用户职位和部门
		getPostByNtNumber: (ntNumber: string) => {
			return request({
				url: API + '/employee/findPostByNtNumber',
				method: 'get',
				params: {
					ntNumber
				},
			});
		},


		//情感分析
		getSentimentAnalysis: (text: string) => {
			return request({
				url: API + '/dailyReport/sentimentAnalysis',
				method: 'post',
				data: {
					text
				}
			});
		},
		// 查看对应日期日报
		getDailyReportByDateAndNt: (params?: object) => {
			return request({
				url: API + '/dailyReport/getDailyReportByDateAndNt',
				method: 'get',
				params,
			});
		},
		// 查看工作内容
		getClassifyList: (data?: object) => {
			return request({
				url: API + '/positionPlans/getClassifyList',
				method: 'get',
				data,
			});
		},


		//根据id查询用户信息
		getUserInfoById: (id: number) => {
			return request({
				url: API + '/findUserById/' + id,
				method: 'post',
				data: {
					id
				}
			});
		},

		// 添加报销单
		addLap: (lap: LapInfo) => {
			return request({
				url: API + '/Lap/add',
				method: 'post',
				data: lap,
			});
		},

		// 删除报销单
		deleteLap: (lapId: number) => {
			return request({
				url: API + `/Lap/delete/${lapId}`,
				method: 'post',
			})
		},

		// 更新报销单
		updateLap: (lap: LapInfo) => {
			return request({
				url: API + '/Lap/update',
				method: 'post',
				data: lap,
			});
		},

		// 获取单个报销单
		getLapById: (lapId: number) => {
			return request({
				url: API + `/Lap/get?id=${lapId}`,
				method: 'get',
			});
		},



		// 获取所有报销单
		getAllLaps: () => {
			return request({
				url: API + '/Lap/getAll',
				method: 'get',
			});
		},

		// 根据NT账号获取报销单
		getLapsByNtNumber: (ntNumber: string) => {
			return request({
				url: API + `/Lap/getByNtNumber?ntNumber=${ntNumber}`,
				method: 'get',
			});
		},

		// 根据审核人ID获取报销单
		getLapsByReviewerId: (reviewerId: number) => {
			return request({
				url: API + `/Lap/getByReviewerId?reviewerId=${reviewerId}`,
				method: 'get',
			});
		},

		// 根据部门岗位ID获取报销单
		getLapsByPostId: (postId: number) => {
			return request({
				url: API + `/Lap/getByPostId?postId=${postId}`,
				method: 'get',
			});
		},


		// 添加评论
		addComment: (comment: NotificationComment) => {
			return request({
				url: API + '/notifications/addComment',
				method: 'post',
				data: comment,
			});
		},

		// 获取公告的评论
		getCommentsByNotificationId: (id: number) => {
			return request({
				url: API + `/notifications/getCommentsByNotificationId/${id}`,
				method: 'post',
			});
		},

		// 删除评论
		deleteComment: (id: number) => {
			return request({
				url: API + `/notifications/deleteComment/${id}`,
				method: 'post',
			});
		},



		// 查询所有公告
		getAllNotifications: () => {
			return request({
				url: API + '/notifications/getAllNotifications',
				method: 'get',
			});
		},

		markNotificationsRead: (data: { id?: number; ids?: number[] }) => {
			return request({
				url: API + '/notifications/markAsRead',
				method: 'post',
				data,
			});
		},

		// 添加公告
		createNotification: (notification: Notification) => {
			return request({
				url: API + '/notifications/addNotice', // 修改路径
				method: 'post',
				data: notification,
			});
		},

		// 出差指令（领导下达）
		createBusinessTripDirective: (data: object) => {
			return request({
				url: API + '/businessTrip/directive',
				method: 'post',
				data,
			});
		},

		getActiveBusinessTripDirectives: () => {
			return request({
				url: API + '/businessTrip/directive/active',
				method: 'get',
			});
		},

		previewBusinessTrip: (data: object) => {
			return request({
				url: API + '/assistant/businessTrip/preview',
				method: 'post',
				data,
			});
		},

		executeBusinessTrip: (data: object) => {
			return request({
				url: API + '/assistant/businessTrip/execute',
				method: 'post',
				data,
			});
		},

		getBusinessTripInstance: (id: number) => {
			return request({
				url: API + `/assistant/businessTrip/instance/${id}`,
				method: 'get',
			});
		},

		// 查询公告
		getNotificationById: (id: number) => {
			return request({
				url: API + `/notifications/find/${id}`,
				method: 'get',
			});
		},

		// 更新公告
		updateNotification: (updatedNotification: Notification) => {
			return request({
				url: API + `/notifications/updateNotice`,
				method: 'post',
				data: updatedNotification,
			});
		},

		// 删除公告
		deleteNotification: (id: number) => {
			return request({
				url: API + `/notifications/deleteNotice/${id}`,
				method: 'post',
			});
		},

		//查询已通过审核的请假记录
		getEmpLeaved: (params: { ntNumber: string }) => {
			return request({
				url: API + '/employeeLeave/getEmpLeaved',
				method: 'get',
				params,
			});
		},
		//查询所有正在审核的请假记录
		////查询审核通过的请假记录
		getEmpLeaving(params?: object) {
			return request({
				url: API + '/employeeLeave/getEmpLeaving',
				method: 'get',
				params,
			});
		},
		//查询所有正在审核的请假记录
		getAllLeaving() {
			return request({
				url: API + '/employeeLeave/allLeaving',
				method: 'get',
			});
		},

		getAllLeaved() {
			return request({
				url: API + '/employeeLeave/allLeaved',
				method: 'get',
			});
		},



		getLeaveRecordsByNtNumbers(ntNumbers: string[]): Promise<{ [key: string]: any[] }> {
			return request({
				url: API + '/employeeLeave/getAllLeaveReportByNtnumbers',
				method: 'post',
				data: { ntNumbers },
			});
		},

		//请假审批
		approveLeave: (data: { employeeId: number; isApproved: boolean; comment: string }) => {
			return request({
				url: API + '/employeeLeave/approveLeave',
				method: 'post',
				data,
			});
		},

		//查询所有请假记录
		getAllLeaveReport: (params?: object) => {
			return request({
				url: API + '/employeeLeave/getAllLeaveReport',
				method: 'get',
				params,
			});
		},

		// 添加请假记录
		addLeave: (data: object) => {
			return request({
				url: API + '/employeeLeave/addLeave',
				method: 'post',
				data,
			});
		},

		// 统计请假天数（带节假日）
		countLeaveDaysHaveHoliday: (params: { id: number }) => {
			return request({
				url: API + '/employeeLeave/countLeaveDaysHaveHoliday',
				method: 'get',
				params,
			});
		},

		// 根据姓名统计请假的天数（排除节假日）
		countLeaveDays: (params: { ntNumber: string }) => {
			return request({
				url: API + '/employeeLeave/countDays',
				method: 'get',
				params,
			});
		},

		// 统计某员工所有的请假天数
		countTotalLeaveDays: (params: { ntNumber: string }) => {
			return request({
				url: API + '/employeeLeave/countTotalLeaveDays',
				method: 'get',
				params,
			});
		},

		// 查询某员工的所有请假记录
		getAllLeaveReportByNtnumber: (params: { ntNumber: string }) => {
			return request({
				url: API + '/employeeLeave/getAllLeaveReportByNtnumber',
				method: 'get',
				params,
			});
		},

		// 根据传入的起始时间来查询该员工在此起始时间的所有请假记录
		getLeaveByTime: (params: { name: string; ntNumber: string; startDate: string; endDate: string }) => {
			return request({
				url: API + '/employeeLeave/getLeaveByTime',
				method: 'get',
				params,
			});
		},

		// 根据用户的请假表的Id号来删除所有请假记录
		deleteLeaveById: (params: { id: number }) => {
			return request({
				url: API + '/employeeLeave/deleteLeaveById',
				method: 'get',
				params,
			});
		},

		// 根据ntNumber来统计用户在传入时间段填写日报的日期集合
		getWorkDays: (params: { startDate: string; endDate: string; ntNumber: string }) => {
			return request({
				url: API + '/employeeLeave/getWorkDays',
				method: 'get',
				params,
			});
		},

		// 根据ntNumber修改请假记录
		updateLeaveByNtNumber: (data: { startDate: string; endDate: string; id: number }) => {
			return request({
				url: API + '/employeeLeave/updateLeaveByNtNumber',
				method: 'post',
				data,
			});
		},

		// 查看工作种类树
		getClassifyTree: (params?: object) => {
			return request({
				url: API + '/positionPlans/getClassifyTree',
				method: 'get',
				params,
			});
		},
		// 添加工作种类
		addClassify: (data: object) => {
			return request({
				url: API + '/positionPlans/addClassify',
				method: 'post',
				data,
			});
		},

		// 添加日报
		addDailyReport: (data: object) => {
			return request({
				url: API + '/dailyReport/addDailyReport',
				method: 'post',
				data,
			});
		},


		// 修改日报
		updateDailyReport: (data: object) => {
			return request({
				url: API + '/dailyReport/updateDailyReport',
				method: 'post',
				data,
			});
		},
		// 审核日报
		addReview: (data: object) => {
			return request({
				url: API + '/dailyReport/addReview',
				method: 'post',
				data,
			});
		},
		// 查看当月填报日期
		getDailyReportDatesByMonthAndNt: (params?: object) => {
			return request({
				url: API + '/dailyReport/getDailyReportDatesByMonthAndNt',
				method: 'get',
				params,
			})
		},

		// 获取一级下属
		getLowers: (data: object) => {
			return request({
				url: API + '/employee/getLowers',
				method: 'post',
				data,
			});
		},
		// 获取所有下属
		getAllLowers: (data: object) => {
			return request({
				url: API + '/employee/getAllLowers',
				method: 'post',
				data,
			});
		},
		// 根据部门名称查看人员
		getByDept: (data: object) => {
			return request({
				url: API + '/employee/getByDept',
				method: 'post',
				data,
			});
		},
		// 重置人员密码
		resetPwdEmp: (params?: object) => {
			return request({
				url: API + '/employee/resetPwdEmp',
				method: 'get',
				params,
			});
		},
		// 添加修改人员
		updateUserById: (data: object) => {
			return request({
				url: API + '/employee/updateUserById',
				method: 'post',
				data,
			});
		},

		// 查看部门下的岗位
		countEmployeesByDeptAndPost: (params?: object) => {
			return request({
				url: API + '/department/countEmployeesByDeptAndPost',
				method: 'get',
				params,
			});
		},
		
		// 删除人员
		deleteById: (params?: object) => {
			return request({
				url: API + '/employee/deleteById',
				method: 'get',
				params,
			});
		},
		// 传日日期查看填写比例
		getReportProportion: (data: object) => {
			return request({
				url: API + '/dailyReport/getReportProportion',
				method: 'post',
				data,
			});
		},
		// 查询日报
		queryReports: (data: object) => {
			return request({
				url: API + '/dailyReport/queryReports',
				method: 'post',
				data,
			});
		},
		// 查询填报不及时的情况
		queryLateReports: (params?: object) => {
			return request({
				url: API + '/dailyReport/queryLateReports',
				method: 'get',
				params,
			});
		},
		problemFeedbackCanAccess: () => {
			return request({
				url: API + '/problemFeedback/canAccess',
				method: 'get',
			});
		},
		problemFeedbackList: () => {
			return request({
				url: API + '/problemFeedback/list',
				method: 'get',
			});
		},
		problemFeedbackHandle: (id: number, comment?: string) => {
			return request({
				url: API + `/problemFeedback/handle/${id}`,
				method: 'post',
				params: { comment },
			});
		},

	};
}