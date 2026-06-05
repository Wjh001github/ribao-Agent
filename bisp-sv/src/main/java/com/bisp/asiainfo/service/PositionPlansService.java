package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.PositionPlan;
import com.bisp.asiainfo.entity.vo.PositionPlanTreeVO;
import com.bisp.base.core.domain.AjaxResult;

import java.util.List;
import java.util.Map;

public interface PositionPlansService extends IService<PositionPlan> {
	List<PositionPlan> getPostPlanByPostId(Long positionId);

	Map<String, Object> getclassifyListByNt(String ntNumber);

	List<Map<String, Object>> getclassifyListByNtContainsHabits(String ntNumber);

	AjaxResult addClassify(PositionPlanTreeVO positionPlanTreeVO);

	Map<String, Object> getClassifyStringOnDay(String ntNumber, String date);
}
