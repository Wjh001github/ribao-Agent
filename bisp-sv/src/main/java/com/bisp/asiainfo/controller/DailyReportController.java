package com.bisp.asiainfo.controller;


import com.aliyun.nlp_automl20191111.models.RunPreTrainServiceResponse;

import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.alinlp.model.v20200629.GetPosChEcomResponse;
import com.aliyuncs.alinlp.model.v20200629.GetWsChGeneralRequest;
import com.aliyuncs.alinlp.model.v20200629.GetWsChGeneralResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.profile.DefaultProfile;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.SysHoliday;
import com.bisp.asiainfo.entity.request.ReportRequestDto;
import com.bisp.asiainfo.entity.vo.DailyReportVO;
import com.bisp.asiainfo.entity.vo.LowerReportVO;
import com.bisp.asiainfo.service.DailyReportService;
import com.bisp.asiainfo.service.SysHolidayService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
//import com.aliyuncs.alinlp.model.v20200629.GetSentimentRequest;
//import com.aliyuncs.alinlp.model.v20200629.GetSentimentResponse;

//import com.aliyuncs.alinlp.model.v20200629.GetSentimentRequest;



import javax.servlet.http.HttpSession;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@RestController
@RequestMapping(value = "/dailyReport")
public class DailyReportController {

	@Autowired
	DailyReportService dailyReportService;
	@Autowired
	private HttpSession session;
	@Autowired
	SysHolidayService sysHolidayService;

	@Value("${aliyun.accessKeyId}")
	private String accessKeyId;

	@Value("${aliyun.accessKeySecret}")
	private String accessKeySecret;

	@Value("${aliyun.regionId}")
	private String regionId;
	private final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

	//NLP自然语言情感分析
	@PostMapping("/sentimentAnalysis")
	public AjaxResult sentimentAnalysis(@RequestBody String text) throws ClientException {
//		String accessKeyId = System.getenv("NLP_AK_ENV");
//		String accessKeySecret = System.getenv("NLP_SK_ENV");
		DefaultProfile defaultProfile = DefaultProfile.getProfile(regionId,accessKeyId,accessKeySecret);
		IAcsClient client = new DefaultAcsClient(defaultProfile);
		//构造请求参数，其中GetPosChEcom是算法的actionName, 请查找对应的《API基础信息参考》文档并替换为您需要的算法的ActionName，示例详见下方文档中的：更换API请求
//		GetSentimentRequest getSentimentRequest = new GetSentimentRequest();
		GetWsChGeneralRequest request = new GetWsChGeneralRequest();
		request.setText(text);
		request.setServiceCode("alinlp");
//		request.setSysRegionId(regionId);
		request.setActionName("GetSaChGeneral");
		long start = System.currentTimeMillis();
		//获取请求结果，注意这里的GetPosChEcom也需要替换
		GetWsChGeneralResponse response = client.getAcsResponse(request);
		System.out.println(response.hashCode());
		System.out.println(response.getRequestId() + "\n" + response.getData() + "\n" + "cost:" + (System.currentTimeMillis()- start));
		return AjaxResult.success("操作成功", response.getData());
	}




//	@PostMapping("/sentimentAnalysis")
//	public AjaxResult sentimentAnalysis(@RequestBody String text) throws ClientException {
//		DefaultProfile profile = DefaultProfile.getProfile(regionId, accessKeyId, accessKeySecret);
//		IAcsClient client = new DefaultAcsClient(profile);
//
//		RunPreTrainServiceRequest request = new RunPreTrainServiceRequest();
//		request.setPredictContent(text);
//		request.setServiceName("sentiment");
//		try {
//			RunPreTrainServiceResponse response = client.getAcsResponse(request);
//			return AjaxResult.success("操作成功", response.getBody());
//		} catch (ClientException e) {
//			e.printStackTrace();
//			return AjaxResult.error(e.getMessage());
//		}
//	}




	/**
	 * 传入nt查看历史日报(包含状态)
	 */

	@RequestMapping(value = "/getDailyReportDatesByMonthAndNt")
	public AjaxResult getDailyReportDatesByMonth(@RequestParam int year, @RequestParam int month,@RequestParam String ntNumber) {
		List<Map<String, Object>> dailyReportDatesByMonth = dailyReportService.getDailyReportDatesByMonth(year, month, ntNumber, null);
		return AjaxResult.success("操作成功",dailyReportDatesByMonth);
	}

	/**
	 * 获取历史日报
	 * @param date
	 * @return
	 */
	@RequestMapping(value = "/getDailyReportByDateAndNt")
	public AjaxResult getDailyReportByDate(@RequestParam(required = false) String date,@RequestParam String ntNumber,@RequestParam(required = false) Integer limit) {
		if (date != null && !date.isEmpty()){
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date parsedDate = sdf.parse(date);
				List<DailyReportVO> dailyReportByDate = dailyReportService.getDailyReportByDate(ntNumber,parsedDate);
				return AjaxResult.success("操作成功",dailyReportByDate);
			} catch (ParseException e) {
				return AjaxResult.error("日期格式错误",null);
			}
		}else {
			if (limit == null){
				return AjaxResult.error("操作失败,请传入日期或数字",null);
			}
			return AjaxResult.success("操作成功",dailyReportService.getReportBySort(ntNumber,limit));
		}
	}



	/**
	 * 获取历史日报
	 * @param date
	 * @return
	 */
	@RequestMapping(value = "/getDailyReportByDate")
	public AjaxResult getDailyReportByDate(@RequestParam(required = false) String date) {
		Employee currentUser = UserInfo.getCurrentUser();
		String ntNumber = currentUser.getNtNumber();
		if (date != null && !date.isEmpty()){
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			try {
				Date parsedDate = sdf.parse(date);
				List<DailyReportVO> dailyReportByDate = dailyReportService.getDailyReportByDate(ntNumber,parsedDate);
				return AjaxResult.success("操作成功",dailyReportByDate);
			} catch (ParseException e) {
				return AjaxResult.error("日期格式错误",null);
			}
		}else {
			List<DailyReportVO> dailyReportOneWeek = dailyReportService.getDailyReportOneWeek(ntNumber);
			return AjaxResult.success("操作成功",dailyReportOneWeek);
		}
	}


	/**
	 * 获取当月日报填报日期
	 * @param month
	 * @return
	 */
	@RequestMapping(value = "/getDailyReportDatesByMonth")
	public AjaxResult getDailyReportDatesByMonth(@RequestParam int year, @RequestParam int month) {
		Employee currentUser = UserInfo.getCurrentUser();
		String ntNumber = currentUser.getNtNumber();
		List<Map<String, Object>> dailyReportDatesByMonth = dailyReportService.getDailyReportDatesByMonth(year, month, ntNumber, null);
		return AjaxResult.success("操作成功",dailyReportDatesByMonth);
	}



	/**
	 * 查看本周下属已审核/未审核/全部日报
	 * @param
	 * @return
	 */
	@RequestMapping(value = "/getLowerDailyReportOneWeek")
	public AjaxResult getLowerDailyReportByStatusOneWeek(@RequestParam(required = false) Integer status) {
		Employee currentUser = UserInfo.getCurrentUser();
		List<LowerReportVO> lowerDailyReport = dailyReportService.getLowerDailyReportWeek(currentUser, status);
		return AjaxResult.success("操作成功",lowerDailyReport);
	}


	/**
	 * 查看本月下属已审核/未审核/全部日报
	 * @param
	 * @return
	 */
	@RequestMapping(value = "/getLowerDailyReportOneMonth")
	public AjaxResult getLowerDailyReportByStatusOneMonth(@RequestParam(required = false) Integer status) {
		Employee currentUser = UserInfo.getCurrentUser();
		List<LowerReportVO> lowerDailyReport = dailyReportService.getLowerDailyReportMonth(currentUser, status);
		return AjaxResult.success("操作成功",lowerDailyReport);
	}


	/**
	 * 审核日报
	 * @param
	 * @return
	 */
	@PostMapping(value = "/addReview")
	public AjaxResult addReview(@RequestBody HashMap<String,Object> input) {
		Long reportId = Long.parseLong((String)input.get("reportId"));
		String comments = (String)input.get("comments");
		String key = reportId + "Reviewing";

		ReentrantLock lock = lockMap.computeIfAbsent(key, k -> new ReentrantLock());
		lock.lock();

		try {
			return dailyReportService.toReview(reportId, comments);
		}catch (Exception e){
			return AjaxResult.error("操作失败",null);
		}finally {
			lock.unlock();
		}
	}

	/**
	 * 添加日报
	 */
	@PostMapping(value = "/addDailyReport")
	public AjaxResult addDailyReport(@RequestBody HashMap<String,Object> input) {
		Employee currentUser = UserInfo.getCurrentUser();
		String key = currentUser.getNtNumber() + "adding";

		ReentrantLock lock = lockMap.computeIfAbsent(key, k -> new ReentrantLock());
		lock.lock();
		try {
			// 检查是否已经提交过
			String hasSubmitted = (String) session.getAttribute(key);
			System.out.println("=========="+hasSubmitted);
			if ("true".equals(hasSubmitted)) {
				return AjaxResult.error("请求已在处理，请勿重复提交！",null);
			}
			// 标记已提交
			session.setAttribute(key, "true");
			String date = (String) input.get("date");
			Date parsedDate = null;
			if (date != null && !date.isEmpty()) {
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				try {
					parsedDate = sdf.parse(date);
				} catch (Exception e) {
					return AjaxResult.error("日期格式错误",null);
				}
			}
			List<HashMap<String,Object>> dailyWorkDetailList = (List<HashMap<String,Object>>) input.get("dailyWorkDetailList");
			return dailyReportService.addDailyReport(currentUser, dailyWorkDetailList,parsedDate);
		}catch (Exception e){
			return AjaxResult.error("提交失败",null);
		}finally {
			session.removeAttribute(key);
			lock.unlock();
		}
	}


	/**
	 * 修改日报
	 */
	@PostMapping(value = "/updateDailyReport")
	public AjaxResult updateDailyReport(@RequestBody HashMap<String,Object> input) {
		Long reportId = Long.parseLong((String)input.get("reportId"));
		Employee currentUser = UserInfo.getCurrentUser();
		String key = currentUser.getNtNumber() + "updating";

		ReentrantLock lock = lockMap.computeIfAbsent(key, k -> new ReentrantLock());
		lock.lock();

		try {
			List<HashMap<String,Object>> dailyWorkDetailList = (List<HashMap<String,Object>>) input.get("dailyWorkDetailList");
			return dailyReportService.updateDailyReport(currentUser, reportId,dailyWorkDetailList);
		}catch (Exception e){
			return AjaxResult.error("操作失败",null);
		}finally {
			lock.unlock();
		}

	}


	/**
	 * 传日日期部门查看填写比例
	 */
	@PostMapping(value = "/getReportProportion")
	public AjaxResult getReportProportion(@RequestBody HashMap<String,Object> input) {
		String date = (String) input.get("date");
		Date parsedDate = null;
		if (date != null && !date.isEmpty()) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			try {
				parsedDate = sdf.parse(date);
			} catch (Exception e) {
				return AjaxResult.error("日期格式错误",null);
			}
		}
		HashMap<String, Object> reportProportion = dailyReportService.getReportProportion(parsedDate);
		if (reportProportion == null){
			return AjaxResult.error("该部门下无人员",null);
		}else {
			return AjaxResult.success("操作成功",reportProportion);
		}
	}

	/**
	 * 传入部门和日期查询每月日报
	 */
	@PostMapping("/queryReports")
	public AjaxResult queryReports(@RequestBody ReportRequestDto reportRequestDto) {
		// 默认日期范围为当天
		LocalDate today = LocalDate.now();
		if (reportRequestDto.getStartDate() == null) {
			reportRequestDto.setStartDate(today);
		}
		if (reportRequestDto.getEndDate() == null) {
			reportRequestDto.setEndDate(today);
		}
		// 默认页数1，条数10
		if (reportRequestDto.getPage() == null){
			reportRequestDto.setPage(1);
		}
		if (reportRequestDto.getPageSize() == null){
			reportRequestDto.setPageSize(10);
		}
		// 区分工号 NT账号 姓名
		if (reportRequestDto.getQueryName() != null){
			checkStringType(reportRequestDto, reportRequestDto.getQueryName());
		}
		// 填报情况不能为空
		if (reportRequestDto.getStatus() == null){
			return AjaxResult.error("填报情况不能为空",null);
		}
		HashMap<String, Object> reportExcel = null;
		if (reportRequestDto.getStatus() == 0){
			// 已填报
			reportExcel = dailyReportService.getReportExcel(reportRequestDto);
		}else if (reportRequestDto.getStatus() == 1){
			// 该时间段下无工作日，无未填报数据
			List<SysHoliday> workDays = sysHolidayService.getWorkDays(reportRequestDto.getStartDate(), reportRequestDto.getEndDate());
			if (workDays == null || workDays.isEmpty()){
				return AjaxResult.error("该时间段下无工作日，无未填报数据",null);
			}
			reportExcel = dailyReportService.getUnReportedExcel(reportRequestDto);
		}else {
			return AjaxResult.error("填报情况错误",null);
		}

		if (reportExcel == null){
			return AjaxResult.error("查询失败",null);
		}else {
			return AjaxResult.success("操作成功",reportExcel);
		}
	}

	/**
	 * 查询填报不及时的情况
	 * @param date
	 * @return
	 */
	@GetMapping("/queryLateReports")
	public AjaxResult queryLateReports(@RequestParam String date, @RequestParam Integer page,
									   @RequestParam  Integer pageSize, @RequestParam String deptName) {
		YearMonth parsedDate = null;
		if (date != null && !date.isEmpty()) {
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
			try {
				parsedDate = YearMonth.parse(date, formatter);
			} catch (Exception e) {
				return AjaxResult.error("日期格式错误",null);
			}
		}
		if (date == null){
			return AjaxResult.error("日期不能为空",null);
		}
		return AjaxResult.success("操作成功",dailyReportService.queryLateReports(parsedDate,page,pageSize,deptName));
	}


	public static ReportRequestDto checkStringType(ReportRequestDto reportRequestDto,String input) {
		// 判断是否为纯数字
		if (input.matches("\\d+")) {
			reportRequestDto.setJobNumber(input);
			return reportRequestDto;
		}

		// 判断是否包含英文字符
		if (input.matches(".*[a-zA-Z].*")) {
			reportRequestDto.setNtNumber(input);
			return reportRequestDto;
		}

		// 判断是否包含中文字符
		if (input.matches(".*[\\u4e00-\\u9fa5].*")) {
			reportRequestDto.setName(input);
			return reportRequestDto;
		}
		return reportRequestDto;
	}
}
