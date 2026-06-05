package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.bisp.asiainfo.dao.*;
import com.bisp.asiainfo.entity.*;
import com.bisp.asiainfo.entity.request.ReportRequestDto;
import com.bisp.asiainfo.entity.vo.*;
import com.bisp.asiainfo.service.DailyReportService;
import com.bisp.asiainfo.service.DailyWorkDetailService;
import com.bisp.asiainfo.service.SysHolidayService;
import com.bisp.base.core.domain.AjaxResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DailyReportServiceImpl implements DailyReportService {

	private static final Logger log = LoggerFactory.getLogger(DailyReportServiceImpl.class);

	@Autowired
	DailyReportDao dailyReportDao;
	@Autowired
	DailyWorkDetailService dailyWorkDetailService;
	@Autowired
	DailyWorkDetailDao dailyWorkDetailDao;
	@Autowired
	EmployeeDao employeeDao;
	@Autowired
	PositionPlanDao positionPlanDao;
	@Autowired
	DepartmentPositionDao departmentPositionDao;
	@Autowired
	private SysHolidayService sysHolidayService;
	@Autowired
	MonthlyReportDao monthlyReportDao;

	@Override
	public List<DailyReportVO> getDailyReportByDate(String ntNumber,Date date) {
		List<DailyReportVO> dailyReportVOList = new ArrayList<>();
		DailyReportVO dailyReportVO = new DailyReportVO();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String formatData = sdf.format(date);
		DailyReport dailyReport = dailyReportDao.selectOne(new QueryWrapper<DailyReport>().eq("job_date", formatData).eq("nt_number",ntNumber).orderByDesc("job_date"));
		dailyReportVO.setDailyReport(dailyReport);
		if (dailyReport != null) {
			Long dailyReportId = dailyReport.getId();
			List<DailyWorkDetail> dailyWorkDetails = dailyWorkDetailService.list(new QueryWrapper<DailyWorkDetail>().eq("job_id", dailyReportId).orderByAsc("sort"));
			dailyReportVO.setDailyWorkDetailList(dailyWorkDetails);
			dailyReportVOList.add(dailyReportVO);
		}
		return dailyReportVOList;
	}

	@Override
	public List<DailyReportVO> getDailyReportOneWeek(String ntNumber) {
		List<DailyReportVO> dailyReportVOList = new ArrayList<>();
		LocalDate oneWeekAgo = LocalDate.now().minusDays(7);
		List<DailyReport> dailyReports = dailyReportDao.selectList(new QueryWrapper<DailyReport>().ge("job_date", oneWeekAgo).eq("nt_number",ntNumber).orderByDesc("job_date"));
		if (dailyReports != null && dailyReports.size() > 0){
			dailyReports.forEach(dailyReport -> {
				DailyReportVO dailyReportVO = new DailyReportVO();
				dailyReportVO.setDailyReport(dailyReport);
				Long dailyReportId = dailyReport.getId();
				List<DailyWorkDetail> dailyWorkDetails = dailyWorkDetailService.list(new QueryWrapper<DailyWorkDetail>().eq("job_id",dailyReportId).orderByAsc("sort"));
				dailyReportVO.setDailyWorkDetailList(dailyWorkDetails);
				dailyReportVOList.add(dailyReportVO);
			});
		}
		return dailyReportVOList;
	}

	@Override
	public List<DailyReportVO> getReportBySort(String ntNumber,Integer startNum) {
		List<DailyReportVO> dailyReportVOList = new ArrayList<>();
		List<DailyReport> dailyReports = dailyReportDao.getDailyReportBySort(ntNumber,startNum);
		if (dailyReports != null && dailyReports.size() > 0){
			dailyReports.forEach(dailyReport -> {
				DailyReportVO dailyReportVO = new DailyReportVO();
				dailyReportVO.setDailyReport(dailyReport);
				Long dailyReportId = dailyReport.getId();
				List<DailyWorkDetail> dailyWorkDetails = dailyWorkDetailService.list(new QueryWrapper<DailyWorkDetail>().eq("job_id",dailyReportId).orderByAsc("sort"));
				dailyReportVO.setDailyWorkDetailList(dailyWorkDetails);
				dailyReportVOList.add(dailyReportVO);
			});
		}
		return dailyReportVOList;
	}


	@Override
	public List<Map<String,Object>> getDailyReportDatesByMonth(int year, int month, String ntNumber, Integer status) {
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		QueryWrapper<DailyReport> queryWrapper = new QueryWrapper<>();
		queryWrapper.between("job_date", LocalDate.of(year, month, 1),
				LocalDate.of(year, month, LocalDate.of(year, month, 1).lengthOfMonth()))
				.eq("nt_number",ntNumber);


		if (status != null) {
			queryWrapper.eq("process_status", status);
		}

		queryWrapper.orderByDesc("job_date");


		List<DailyReport> reports = dailyReportDao.selectList(queryWrapper);

		List<Map<String,Object>> returnList = new ArrayList<>();
		for (DailyReport report : reports) {
			HashMap<String,Object> map = new HashMap<>();
			map.put("name",report.getId());
			map.put("audit",report.getProcessStatus());
			map.put("date",dateFormat.format(report.getJobDate()));
			returnList.add(map);
		}
		return returnList;
	}


	public List<LowerReportVO> getLowerDailyReportWeek(Employee employee, Integer status){
		List<LowerReportVO> lowerReportVOS = new ArrayList<>();
		Long empID = employee.getId();
		List<Employee> lowers = employeeDao.selectList(new QueryWrapper<Employee>().eq("reviewer_id", empID));
		lowers.forEach(lower -> {
			LowerReportVO lowerReportVO = new LowerReportVO();
			lowerReportVO.setEmployee(lower);
			List<DailyReportVO> reportWeek = getReportWeek(lower.getNtNumber(), status);
			lowerReportVO.setDailyReportVOList(reportWeek);
			lowerReportVOS.add(lowerReportVO);
		});
		return lowerReportVOS;
	}


	public List<LowerReportVO> getLowerDailyReportMonth(Employee employee, Integer status){
		List<LowerReportVO> lowerReportVOS = new ArrayList<>();
		Long empID = employee.getId();
		List<Employee> lowers = employeeDao.selectList(new QueryWrapper<Employee>().eq("reviewer_id", empID));
		lowers.forEach(lower -> {
			LowerReportVO lowerReportVO = new LowerReportVO();
			lowerReportVO.setEmployee(lower);
			List<DailyReportVO> reportWeek = getReportMonth(lower.getNtNumber(), status);
			lowerReportVO.setDailyReportVOList(reportWeek);
			lowerReportVOS.add(lowerReportVO);
		});
		return lowerReportVOS;
	}

	// 获取当周信息
	public List<DailyReportVO> getReportWeek(String ntNumber,Integer status){
		List<DailyReportVO> dailyReportVOList = new ArrayList<>();

		LocalDate now = LocalDate.now();
		LocalDate startOfWeek = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		LocalDate endOfWeek = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

		QueryWrapper<DailyReport> queryWrapper = new QueryWrapper<>();

		queryWrapper.between("job_date", startOfWeek, endOfWeek)
				.eq("nt_number",ntNumber);

		if (status != null) {
			queryWrapper.eq("process_status", status);
		}

		queryWrapper.orderByDesc("job_date");

		List<DailyReport> dailyReports = dailyReportDao.selectList(queryWrapper);

		if (dailyReports != null && dailyReports.size() > 0){
			dailyReports.forEach(dailyReport -> {
				DailyReportVO dailyReportVO = new DailyReportVO();
				dailyReportVO.setDailyReport(dailyReport);
				Long dailyReportId = dailyReport.getId();
				List<DailyWorkDetail> dailyWorkDetails = dailyWorkDetailService.list(new QueryWrapper<DailyWorkDetail>().eq("job_id",dailyReportId).orderByAsc("sort"));
				dailyReportVO.setDailyWorkDetailList(dailyWorkDetails);
				dailyReportVOList.add(dailyReportVO);
			});
		}
		return dailyReportVOList;
	}


	// 获取当月信息
	public List<DailyReportVO> getReportMonth(String ntNumber, Integer status){

		LocalDate now = LocalDate.now();
		LocalDate startOfMonth = now.withDayOfMonth(1);
		LocalDate endOfMonth = now.withDayOfMonth(now.lengthOfMonth());
		List<DailyReportVO> dailyReportVOList = new ArrayList<>();


		QueryWrapper<DailyReport> queryWrapper = new QueryWrapper<>();

		queryWrapper.between("job_date", startOfMonth, endOfMonth)
				.eq("nt_number",ntNumber);

		if (status != null) {
			queryWrapper.eq("process_status", status);
		}

		queryWrapper.orderByDesc("job_date");

		List<DailyReport> dailyReports = dailyReportDao.selectList(queryWrapper);

		if (dailyReports != null && dailyReports.size() > 0){
			dailyReports.forEach(dailyReport -> {
				DailyReportVO dailyReportVO = new DailyReportVO();
				dailyReportVO.setDailyReport(dailyReport);
				Long dailyReportId = dailyReport.getId();
				List<DailyWorkDetail> dailyWorkDetails = dailyWorkDetailService.list(new QueryWrapper<DailyWorkDetail>().eq("job_id",dailyReportId).orderByAsc("sort"));
				dailyReportVO.setDailyWorkDetailList(dailyWorkDetails);
				dailyReportVOList.add(dailyReportVO);
			});
		}
		return dailyReportVOList;
	}


	public AjaxResult toReview(Long reportId,String comments) {
		DailyReport dailyReport = dailyReportDao.selectOne(new QueryWrapper<DailyReport>().eq("id", reportId));
		if (dailyReport == null){
			return AjaxResult.error("查询日报失败",null);
		}
		dailyReport.setProcessStatus(1);
		if (comments != null){
			dailyReport.setProcessComments(comments);
		}
		int updateById = dailyReportDao.updateById(dailyReport);
		if (updateById > 0) {
			return AjaxResult.success("操作成功",null);
		} else {
			return AjaxResult.error("操作失败",null);
		}
	}


	private static Double convertToDouble(Object obj) {
		if (obj == null) {
			return null;
		} else if (obj instanceof Double) {
			return (Double) obj;
		} else if (obj instanceof Integer) {
			return ((Integer) obj).doubleValue();
		} else if (obj instanceof String) {
			try {
				return Double.parseDouble((String) obj);
			} catch (NumberFormatException e) {
				// 处理转换失败的情况
				return null;
			}
		} else {
			// 其他类型无法转换
			return null;
		}
	}

	@Override
	public AjaxResult addDailyReport(Employee employee,List<HashMap<String,Object>> dailyWorkDetailList,Date date) {
		try {
			// 生成日报主体获取ID
			DailyReport dailyReport = new DailyReport();
			dailyReport.setName(employee.getName());
			dailyReport.setJobNumber(employee.getJobNumber());
			dailyReport.setNtNumber(employee.getNtNumber());
			if (date == null){
				// 检查是否已经添加过日报
				List<DailyReportVO> dailyReportByDate = getDailyReportByDate(employee.getNtNumber(),new Date());
				if (dailyReportByDate != null && dailyReportByDate.size() > 0){
					return AjaxResult.error("今日已添加日报",null);
				}
				dailyReport.setJobDate(new Date());
			}else {
				// 判断是否已经填报过
				DailyReport report = dailyReportDao.selectOne(new QueryWrapper<DailyReport>().eq("nt_number", employee.getNtNumber()).eq("job_date", date));
				if (report != null){
					return AjaxResult.error("该日期已添加日报",null);
				}
				// 判断提交日期距离补录日期是否超过一周
				// 判断是否不超过当前时间
				Calendar now = Calendar.getInstance();
				Calendar inputDate = Calendar.getInstance();
				inputDate.setTime(date);
				if (inputDate.after(now)) {
					return AjaxResult.error("日期超过当前时间",null);
				}
				// 判断不超过一周
				Calendar sevenDaysAgo = Calendar.getInstance();
				sevenDaysAgo.add(Calendar.DAY_OF_MONTH, -7);
				if (inputDate.before(sevenDaysAgo)){
					return AjaxResult.error("日期已超过一周，不能补录",null);
				}
				dailyReport.setJobDate(date);
			}
			dailyReport.setCreateTime(new Date());
			dailyReport.setCreateUser(employee.getId());
			dailyReport.setEditTime(new Date());
			dailyReport.setEditUser(employee.getId());
			dailyReport.setProcessStatus(0);
			dailyReport.setTotalDuration(0.0);
			dailyReport.setWeightDuration(0.0);
			dailyReport.setTotalWeightDuration(0.0);
			dailyReportDao.insert(dailyReport);
			Long dailyReportId = dailyReport.getId();

			// 解析日报详情
			List<DailyWorkDetail> dailyWorkDetails = new ArrayList<>();
			Integer sort = 1;
			for (HashMap<String, Object> dailyWorkDetailInfo : dailyWorkDetailList) {
				DailyWorkDetail dailyWorkDetail = new DailyWorkDetail();
				dailyWorkDetail.setJobId(dailyReportId);
				dailyWorkDetail.setContent((String) dailyWorkDetailInfo.get("content"));
				if (dailyWorkDetailInfo.get("jobDescribe") != null){
					dailyWorkDetail.setJobDescribe((String) dailyWorkDetailInfo.get("jobDescribe"));
				}else {
					dailyWorkDetail.setJobDescribe("");
				}
				dailyWorkDetail.setJobDuration(convertToDouble(dailyWorkDetailInfo.get("jobDuration")));
				// TODO 关联DMP
				dailyWorkDetail.setCorrelationdmp(0);
				dailyWorkDetail.setCompletionStatus((Integer) dailyWorkDetailInfo.get("completionStatus"));
				dailyWorkDetail.setSort(sort++);
				dailyWorkDetails.add(dailyWorkDetail);
			}
			dailyWorkDetailService.saveBatch(dailyWorkDetails);

			// 计算更新日报主体的时间字段
//		HashMap<String, Double> sumDuration = sumDuration(dailyWorkDetails, employee.getPostId());
//		if (sumDuration == null || sumDuration.isEmpty()){
//			return AjaxResult.error("计算加权时长失败",null);
//		}
//		dailyReport.setTotalDuration(sumDuration.get("totalDuration"));
//		dailyReport.setWeightDuration(sumDuration.get("weightDuration"));
//		dailyReport.setTotalWeightDuration(sumDuration.get("totalWeightDuration"));
			int updateById = dailyReportDao.updateById(dailyReport);
			if (updateById > 0){
				return AjaxResult.success("添加日报成功",null);
			}
			return AjaxResult.error("添加日报失败",null);
		}catch (Exception e){
			log.error("addDailyReport failed", e);
			// 删除预存的日报主体
			List<DailyReportVO> reportByDate = getDailyReportByDate(employee.getNtNumber(), new Date());
			if (reportByDate != null && reportByDate.size() > 0){
				reportByDate.forEach(dailyReportVO -> {
					dailyReportDao.deleteById(dailyReportVO.getDailyReport().getId());
					List<DailyWorkDetail> detailList = dailyReportVO.getDailyWorkDetailList();
					detailList.forEach(dailyWorkDetail -> {
						dailyWorkDetailService.removeById(dailyWorkDetail.getId());
					});
				});
			}
			return AjaxResult.error("添加日报失败",null);
		}
	}



	/**
	 * 判断给定的日期字符串是否在过去七天内
	 */
	public static boolean isWithinLastSevenDays(String jobDateStr) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate jobDate = LocalDate.parse(jobDateStr, formatter);
		LocalDate today = LocalDate.now();
		long daysBetween = ChronoUnit.DAYS.between(jobDate, today);
		return daysBetween >= 0 && daysBetween <= 7;
	}
	@Override
	@Transactional(rollbackFor = Exception.class)
	public AjaxResult updateDailyReport(Employee employee, Long reportId,List<HashMap<String,Object>> dailyWorkDetailList){
		// 查询出Report
		DailyReport dailyReport = dailyReportDao.selectById(reportId);
		if (dailyReport == null){
			return AjaxResult.error("日报不存在",null);
		}
		// 判断修改的是否是过去七天内的的日报
		SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		if (!isWithinLastSevenDays(simpleDateFormat.format(dailyReport.getJobDate()))){
			return AjaxResult.error("不能修改七天前的日报",null);
		}
		// 判断是否审核过
		if (dailyReport.getProcessStatus() == 1){
			return AjaxResult.error("已审核日报不能修改",null);
		}
		dailyReport.setEditTime(new Date());
		dailyReport.setEditUser(employee.getId());
		dailyReportDao.updateById(dailyReport);
		// 直接删除原有工作细节，重新添加
		dailyWorkDetailService.remove(new QueryWrapper<DailyWorkDetail>().eq("job_id", reportId));
		// 解析日报详情
		List<DailyWorkDetail> dailyWorkDetails = new ArrayList<>();
		Integer sort = 1;
		for (HashMap<String, Object> dailyWorkDetailInfo : dailyWorkDetailList) {
			DailyWorkDetail dailyWorkDetail = new DailyWorkDetail();
			dailyWorkDetail.setJobId(reportId);
			dailyWorkDetail.setContent((String) dailyWorkDetailInfo.get("content"));
			if (dailyWorkDetailInfo.get("jobDescribe") != null){
				dailyWorkDetail.setJobDescribe((String) dailyWorkDetailInfo.get("jobDescribe"));
			}else {
				dailyWorkDetail.setJobDescribe("");
			}
			dailyWorkDetail.setJobDuration(convertToDouble(dailyWorkDetailInfo.get("jobDuration")));
			// TODO 关联DMP
			dailyWorkDetail.setCorrelationdmp(0);
			dailyWorkDetail.setCompletionStatus((Integer) dailyWorkDetailInfo.get("completionStatus"));
			dailyWorkDetail.setSort(sort++);
			dailyWorkDetails.add(dailyWorkDetail);
		}
		dailyWorkDetailService.saveBatch(dailyWorkDetails);

		// 计算更新日报主体的时间字段
//		HashMap<String, Double> sumDuration = sumDuration(dailyWorkDetails, employee.getPostId());
//		if (sumDuration == null || sumDuration.isEmpty()){
//			return AjaxResult.error("计算加权时长失败",null);
//		}
//		dailyReport.setTotalDuration(sumDuration.get("totalDuration"));
//		dailyReport.setWeightDuration(sumDuration.get("weightDuration"));
//		dailyReport.setTotalWeightDuration(sumDuration.get("totalWeightDuration"));
		int updateById = dailyReportDao.updateById(dailyReport);
		if (updateById > 0){
			return AjaxResult.success("修改日报成功",null);
		}
		return AjaxResult.error("修改日报失败",null);
	}

	public HashMap<String,Double> sumDuration(List<DailyWorkDetail> dailyWorkDetails,Long postId){
		HashMap<String,Double> result = new HashMap<>();
		// 总时长
		Double totalDuration = 0.0;
		// 加权时长 岗位级别方案加权×系数×工作详情时长
		Double weightDuration = 0.0;
		// 总加权时长
		Double totalWeightDuration = 0.0;
		for (DailyWorkDetail dailyWorkDetail : dailyWorkDetails) {
			//通过工作内容去查询对应的岗位级别方案
			PositionPlan plan = positionPlanDao.selectOne(new QueryWrapper<PositionPlan>()
					.eq("classify", dailyWorkDetail.getContent()).eq("post_id", postId));
			if (plan == null){
				return result;
			}
			totalDuration += dailyWorkDetail.getJobDuration();
			weightDuration += dailyWorkDetail.getJobDuration() * plan.getWeight() * plan.getCoefficient();
		}
		totalWeightDuration = totalDuration + weightDuration;
		result.put("totalDuration",totalDuration);
		result.put("weightDuration",weightDuration);
		result.put("totalWeightDuration",totalWeightDuration);
		return result;
	}

	@Override
	public HashMap<String,Object> getReportProportion(Date date) {
		List<HashMap<String,Object>> deptList = new ArrayList<>();
		if (date == null){
			date = new Date();
		}
		HashMap<String,Object> result = new HashMap<>();
		// 没有传部门默认查看所有部门,除了区域id=1
		List<DepartmentPosition> allPostPlan = departmentPositionDao.getAllPostPlan();
		for (DepartmentPosition departmentPosition : allPostPlan) {
			String deptName = departmentPosition.getDept();
			// 查看传入日期没有请假的人员
			List<Employee> employeesByDeptName = employeeDao.getEmpByDeptAndDate(deptName, date);
//			List<Employee> employeesByDeptName = employeeDao.getEmployeesByDeptName(deptName);
			List<String> ntNumbers = employeesByDeptName.stream().map(Employee::getNtNumber).collect(Collectors.toList());
			HashMap<String, Object> reportProportion = getReportProportion(ntNumbers, deptName, date);
			deptList.add(reportProportion);
		}
		// 最后加上一个总情况
		List<Employee> employees = employeeDao.getEmpByDate(date);
//		List<Employee> employees = employeeDao.selectList(new QueryWrapper<Employee>().eq("status",1));
		List<String> ntNumbers = employees.stream().map(Employee::getNtNumber).collect(Collectors.toList());
		HashMap<String, Object> reportProportion = getReportProportion(ntNumbers, "所有部门", date);
		deptList.add(reportProportion);
		result.put("deptList",deptList);
		return result;
	}

	@Override
	public HashMap<String,Object> queryLateReports(YearMonth date,Integer page,Integer pageSize,String deptName) {
		HashMap<String,Object> result = new HashMap<>();
		// 地区名并分页
		PageHelper.startPage(page,pageSize);
		// 当前存储的最新日期
		LocalDate queryDate = LocalDate.now().minusDays(1);
		// 如果最新日期不在传入日期内，则取传入月份的最后一天为查询日期
		if (queryDate.getMonthValue() != date.getMonthValue()) {
			queryDate = date.atEndOfMonth();
		}
		List<MonthlyReport> monthlyReports = null;
		Boolean deptExist = false;
		if (deptName != null && !deptName.equals("") && !deptName.equals("区域")){
			deptExist = true;
		}
		if (deptExist){
			monthlyReports = monthlyReportDao.getMonthlyReportByDept(queryDate, deptName);
		}else if (deptName.equals("区域")){
			monthlyReports = monthlyReportDao.getMonthlyReport(queryDate);
		}
		if (monthlyReports != null && monthlyReports.size() > 0){
			PageInfo<MonthlyReport> monthlyReport = new PageInfo<>(monthlyReports);
			result.put("reportSumList",monthlyReport.getList());
			result.put("sumNum",monthlyReport.getTotal());
			result.put("workDays",monthlyReport.getList().get(0).getWorkDays());
			result.put("lawDays",monthlyReport.getList().get(0).getLawDays());
		}
		return result;
	}

	// 查询某年某月工作日的天数
	public List<LocalDate> getWorkDays(LocalDate startMonth, LocalDate endMonth) {
		List<SysHoliday> workDaysByDates = sysHolidayService.getWorkDays(startMonth, endMonth);
		List<LocalDate> workDays = workDaysByDates.stream()
				.map(SysHoliday::getDate)
				.map(date -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
				.collect(Collectors.toList());
		return workDays;
	}

	@Override
	public HashMap<String,Object> getReportExcel(ReportRequestDto reportRequestDto) {
		HashMap<String,Object> result = new HashMap<>();
		// 部门、姓名、账号、工号  employee
		QueryWrapper<Employee> employeeQueryWrapper = new QueryWrapper<>();
		if (reportRequestDto.getDeptName() != null && !reportRequestDto.getDeptName().equals("区域")){
			List<DepartmentPosition> dept = departmentPositionDao.selectList(new QueryWrapper<DepartmentPosition>().eq("dept", reportRequestDto.getDeptName()));
			employeeQueryWrapper.in("post_id", dept.stream().map(DepartmentPosition::getId).collect(Collectors.toList()));
		}
		if (reportRequestDto.getName() != null){
			employeeQueryWrapper.like("name", reportRequestDto.getName());
		}
		if (reportRequestDto.getNtNumber() != null){
			employeeQueryWrapper.eq("nt_number", reportRequestDto.getNtNumber());
		}
		if (reportRequestDto.getJobNumber() != null){
			employeeQueryWrapper.eq("job_number", reportRequestDto.getJobNumber());
		}
		// 筛选正常状态的员工
		employeeQueryWrapper.eq("status",1);
		// 筛选请假


		List<Employee> employees = employeeDao.selectList(employeeQueryWrapper);
		if (reportRequestDto.getDeptName() != null || reportRequestDto.getQueryName() != null){
			if (employees.size() == 0){
				return result;
			}
		}
		List<String> ntNumbers = employees.stream()
				.map(Employee::getNtNumber)
				.collect(Collectors.toList());
		int offset = (reportRequestDto.getPage() - 1) * reportRequestDto.getPageSize();
		List<DeptDailyReportVO> dailyReportVOList = dailyWorkDetailDao.queryReport(reportRequestDto.getJobDescribe(), reportRequestDto.getStartDate(),
				reportRequestDto.getEndDate(), ntNumbers,
				reportRequestDto.getPageSize(), offset);

		Integer total = dailyWorkDetailDao.queryReportTotal(reportRequestDto.getJobDescribe(), reportRequestDto.getStartDate(),
				reportRequestDto.getEndDate(), ntNumbers);
		result.put("dailyReportList", dailyReportVOList);
		result.put("total", total);
		return result;
	}

	@Override
	public HashMap<String,Object> getUnReportedExcel(ReportRequestDto reportRequestDto) {
		HashMap<String,Object> result = new HashMap<>();
		// 部门、姓名、账号、工号  employee
		QueryWrapper<Employee> employeeQueryWrapper = new QueryWrapper<>();
		if (reportRequestDto.getDeptName() != null && !reportRequestDto.getDeptName().equals("区域")){
			List<DepartmentPosition> dept = departmentPositionDao.selectList(new QueryWrapper<DepartmentPosition>().eq("dept", reportRequestDto.getDeptName()));
			employeeQueryWrapper.in("post_id", dept.stream().map(DepartmentPosition::getId).collect(Collectors.toList()));
		}
		if (reportRequestDto.getName() != null){
			employeeQueryWrapper.like("name", reportRequestDto.getName());
		}
		if (reportRequestDto.getNtNumber() != null){
			employeeQueryWrapper.eq("nt_number", reportRequestDto.getNtNumber());
		}
		if (reportRequestDto.getJobNumber() != null){
			employeeQueryWrapper.eq("job_number", reportRequestDto.getJobNumber());
		}
		// 筛选正常状态的员工
		employeeQueryWrapper.eq("status",1);

		List<Employee> employees = employeeDao.selectList(employeeQueryWrapper);
		if (reportRequestDto.getDeptName() != null || reportRequestDto.getQueryName() != null){
			if (employees.size() == 0){
				return result;
			}
		}
		List<String> ntNumbers = employees.stream()
				.map(Employee::getNtNumber)
				.collect(Collectors.toList());
		int offset = (reportRequestDto.getPage() - 1) * reportRequestDto.getPageSize();
		List<DeptDailyReportVO> unreportedDates = dailyReportDao.getUnreportedDates(
				reportRequestDto.getStartDate(),reportRequestDto.getEndDate(), offset, reportRequestDto.getPageSize(), ntNumbers);

		Integer num = dailyReportDao.getUnreportedDatesNum(reportRequestDto.getStartDate(),reportRequestDto.getEndDate(),ntNumbers);
		result.put("dailyReportList", unreportedDates);
		result.put("total", num);
		return result;
	}

	//查看并计算比例
	public HashMap<String,Object> getReportProportion(List<String> ntNumbers,String dept, Date date) {
		HashMap<String, Object> result = new HashMap<>();

		Integer totalEmpCount = 0;
		Double reportProportion = 0.0;
		if (ntNumbers != null){
			result.put("deptName",dept);
			totalEmpCount = ntNumbers.size();
		}
		TotalReportSumVO totalReportsByDept = dailyReportDao.getTotalReportsByDept(ntNumbers, date);
		Integer totalReports = totalReportsByDept.getTotalReports() == null ? 0 : totalReportsByDept.getTotalReports();
		Integer processStatus = totalReportsByDept.getProcessStatus() == null ? 0 : totalReportsByDept.getProcessStatus();
		// 防止除数为零的情况
		if (totalEmpCount == 0) {
			return null;
		}
		Double process = 1.0;
		if (totalReports != 0) {
			// TODO 修改类型
			process = (double) processStatus / (double) totalReports;
		}
		Double processProportion = Math.round(process * 100.0) / 100.0;
		result.put("commit",totalReports);
		result.put("sumNumber",totalEmpCount);
		result.put("unCommit",totalEmpCount-totalReports);
		result.put("processCount",processStatus);
		result.put("processProportion",processProportion);
		return result;
	}

}
