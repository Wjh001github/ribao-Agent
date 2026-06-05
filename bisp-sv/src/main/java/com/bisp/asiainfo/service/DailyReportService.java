package com.bisp.asiainfo.service;


import com.bisp.asiainfo.entity.DailyReport;
import com.bisp.asiainfo.entity.DailyWorkDetail;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.request.ReportRequestDto;
import com.bisp.asiainfo.entity.vo.DailyReportVO;
import com.bisp.asiainfo.entity.vo.DeptDailyReportVO;
import com.bisp.asiainfo.entity.vo.LowerReportVO;
import com.bisp.base.core.domain.AjaxResult;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public interface DailyReportService {


	/**
	 * 根据日期查看员工的历史日报
	 * @param date
	 * @return
	 */
	public List<DailyReportVO> getDailyReportByDate(String ntNumber,Date date);

	/**
	 * 查询员工过去七天的历史日报
	 * @return
	 */
	public List<DailyReportVO> getDailyReportOneWeek(String ntNumber);

	/**
	 * 查询员工的分页日报
	 */
	public List<DailyReportVO> getReportBySort(String ntNumber,Integer startNum);


	/**
	 * 查询员工当月日报填报日期
	 * @param year
	 * @param month
	 * @return
	 */
	public List<Map<String,Object>> getDailyReportDatesByMonth(int year, int month, String ntNumber, Integer status);

	/**
	 * 查询下级的日报（可查询不同状态，每周）
	 * @param
	 * @param
	 * @param
	 * @return
	 */
	public List<LowerReportVO> getLowerDailyReportWeek(Employee employee, Integer status);



	/**
	 * 查询下级的日报（可查询不同状态，每月）
	 * @param
	 * @return
	 */
	public List<LowerReportVO> getLowerDailyReportMonth(Employee employee, Integer status);

	/**
	 * 审核日报
	 * @param reportId
	 * @param comments
	 * @return
	 */
	public AjaxResult toReview(Long reportId,String comments);

	/**
	 * 添加日报
	 */
	public AjaxResult addDailyReport(Employee employee, List<HashMap<String,Object>> dailyWorkDetailList,Date date);

	/**
	 * 修改日报
	 */
	public AjaxResult updateDailyReport(Employee employee, Long reportId,List<HashMap<String,Object>> dailyWorkDetailList);

	/**
	 * 传入日期部门查看填写比例
	 */
	public HashMap<String,Object> getReportProportion(Date date);

	/**
	 * 查询每月不及时填报情况
	 */
	public HashMap<String,Object> queryLateReports(YearMonth date, Integer page, Integer pageSize, String deptName);


	public HashMap<String,Object> getReportExcel(ReportRequestDto reportRequestDto);

	public HashMap<String,Object> getUnReportedExcel(ReportRequestDto reportRequestDto);
}
