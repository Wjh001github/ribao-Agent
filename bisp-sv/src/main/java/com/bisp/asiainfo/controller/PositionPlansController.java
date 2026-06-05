package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.entity.ClassifyTree;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.PositionPlan;
import com.bisp.asiainfo.entity.vo.PositionPlanTreeVO;
import com.bisp.asiainfo.service.ClassifyTreeService;
import com.bisp.asiainfo.service.PositionPlansService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/positionPlans")
public class PositionPlansController {

	@Autowired
	private PositionPlansService positionPlansService;
	@Autowired
	private ClassifyTreeService classifyTreeService;

	//获取当前登录用户在该天的所有工作内容
//	@RequestMapping(value = "/getClassifyStringOnDay")
//	public AjaxResult getClassifyStringOnDay(@RequestParam String date){
//		//将data转换为yyyy-MM-dd格式
//		date = date.replace("-","/");
//		Employee currentUser = UserInfo.getCurrentUser();
//		Map<String, Object> classifyString = positionPlansService.getClassifyStringOnDay(currentUser.getNtNumber(),date);
//		return AjaxResult.success("操作成功",classifyString);
//	}

	/**
	 *
	 * 根据nt账号获取岗位计划分类列表
	 * @return
	 */
	@RequestMapping(value = "/getClassifyList")
	public AjaxResult getclassifyListByNt(){
		Employee currentUser = UserInfo.getCurrentUser();
		Map<String, Object> planClassifyList = positionPlansService.getclassifyListByNt(currentUser.getNtNumber());
		return AjaxResult.success("操作成功",planClassifyList);
	}

	/**
	 * 查询工作类型树结构
	 */
	@RequestMapping(value = "/getClassifyTree")
	public AjaxResult getClassifyTree(){
		List<ClassifyTree> classifyTree = classifyTreeService.getTree();
		return AjaxResult.success("操作成功",classifyTree);
	}

	/**
	 * 添加岗位的工作种类
	 * 类型名称、加权和系数
	 */
	@RequestMapping(value = "/addClassify")
	public AjaxResult addClassify(@RequestBody PositionPlanTreeVO positionPlanTreeVO){
		return positionPlansService.addClassify(positionPlanTreeVO);
	}

}
