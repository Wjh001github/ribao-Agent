package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.*;
import com.bisp.asiainfo.entity.*;
import com.bisp.asiainfo.entity.vo.PositionPlanTreeVO;
import com.bisp.asiainfo.entity.vo.PositionPlanVO;
import com.bisp.asiainfo.service.PositionPlansService;
import com.bisp.asiainfo.service.UserHabitService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PositionPlansServiceImpl extends ServiceImpl<PositionPlanDao, PositionPlan> implements PositionPlansService {

	@Autowired
	EmployeeDao employeeDao;
	@Autowired
	DepartmentPositionDao departmentPositionDao;
	@Autowired
	UserHabitService userHabitService;
	@Autowired
	PositionPlanDao positionPlanDao;
	@Autowired
	SysConfigDao sysConfigDao;
	@Autowired
	DailyWorkDetailDao dailyWorkDetailDao;
	/**
	 * 根据岗位id获取岗位方案
	 */
	public List<PositionPlan> getPostPlanByPostId(Long postId) {
		return baseMapper.selectList(new QueryWrapper<PositionPlan>().eq("post_id", postId));
	}

	@Override
	public Map<String, Object> getclassifyListByNt(String ntNumber) {
		List<Employee> employees = employeeDao.selectByNt(ntNumber);
		HashMap<String, Object> returnMap = new HashMap<>();
		SysConfig sysConfig = sysConfigDao.selectOne(new QueryWrapper<SysConfig>().eq("name", "total_time"));
		returnMap.put("TotalTime", sysConfig != null ? sysConfig.getValue() : "8");
		List<Map<String, Object>> planClassifyList = new ArrayList<>();
		if (employees != null && employees.size() > 0) {
			if (employees.size() == 1) {
				Employee employee = employees.get(0);
				// 获取岗位方案
				List<PositionPlan> postPlansByPostId = positionPlanDao.selectList(new QueryWrapper<PositionPlan>()
						.eq("post_id",employee.getPostId()));
				// 添加字段
				for (PositionPlan positionPlan : postPlansByPostId) {
					Map<String, Object> map = new HashMap<>();
					map.put("checked",false);
					map.put("jobDuration",0);
					map.put("jobDescribe","");
					map.put("completionStatus",0);
					map.put("name",positionPlan.getId());
					map.put("content",positionPlan.getClassify());
					planClassifyList.add(map);
				}
				returnMap.put("classifyList", planClassifyList);
			}
		}
		return returnMap;
	}

	@Override
	public List<Map<String, Object>> getclassifyListByNtContainsHabits(String ntNumber) {
		List<Employee> employees = employeeDao.selectByNt(ntNumber);
		// 结果列表
		List<Map<String, Object>> planClassifyList = new ArrayList<>();
		Integer sort = 1;
		if (employees != null && employees.size() > 0) {
			if (employees.size() == 1) {
				Employee employee = employees.get(0);
				// 获取用户习惯
				Boolean exHabit = false;
				List<UserHabit> userHabits = userHabitService.list(new QueryWrapper<UserHabit>().eq("user_id", employee.getId()));
				if (userHabits != null && userHabits.size() > 0){
					exHabit = true;
				}
				// 获取岗位方案
				List<PositionPlanVO> postPlanAndHabitsByPostId = positionPlanDao.getPostPlanAndHabitsByPostId(employees.get(0).getPostId(),employees.get(0).getId());
				// 添加字段
				for (PositionPlanVO positionPlanVO : postPlanAndHabitsByPostId) {
					Map<String, Object> map = new HashMap<>();
					map.put("title", positionPlanVO.getClassify());
					if (exHabit){
						if (positionPlanVO.getSubCount() != null){
							map.put("checked",true);
						}else {
							map.put("checked",false);
						}
					}else {
						map.put("checked",true);
					}
					map.put("timeConsuming",0);
					map.put("completeness",0);
					map.put("name",positionPlanVO.getId());
					map.put("id",positionPlanVO.getId());
					map.put("content","");
					map.put("sort",sort++);
					planClassifyList.add(map);
				}
			}
		}
		return planClassifyList;
	}

	@Override
	public AjaxResult addClassify(PositionPlanTreeVO positionPlanTreeVO) {
		ClassifyTree classifyTree = positionPlanTreeVO.getClassifyTree();
		PositionPlan positionPlan = positionPlanTreeVO.getPositionPlan();
		if (classifyTree.getLevel() != 3){
			return AjaxResult.error("只能添加三级分类",null);
		}
		DepartmentPosition departmentPosition = departmentPositionDao.selectById(positionPlan.getPostId());
		if (departmentPosition == null){
			return AjaxResult.error("岗位不存在",null);
		}
		PositionPlan plan = positionPlanDao.selectOne(new LambdaQueryWrapper<PositionPlan>()
				.eq(PositionPlan::getClassify, classifyTree.getName())
				.eq(PositionPlan::getPostId, positionPlan.getPostId()));
		if (plan != null){
			return AjaxResult.error("该工作种类已存在",null);
		}
		positionPlan.setClassify(classifyTree.getName());
		positionPlan.setCode(classifyTree.getCode());
		positionPlan.setParentId(classifyTree.getParentId());
		positionPlan.setParentClassify(classifyTree.getLevel());
		int insert = positionPlanDao.insert(positionPlan);
		if (insert > 0){
			return AjaxResult.success("添加成功",null);
		}
		return null;
	}

	@Override
	public Map<String, Object> getClassifyStringOnDay(String ntNumber, String date) {
		//获取日报确定的某一天的所有工作内容
		String queryReportOneDay = dailyWorkDetailDao.queryReport(ntNumber,date);

		return null;
	}
}
