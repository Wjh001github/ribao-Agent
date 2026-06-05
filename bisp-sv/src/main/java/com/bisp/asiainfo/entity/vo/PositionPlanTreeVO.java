package com.bisp.asiainfo.entity.vo;

import com.bisp.asiainfo.entity.ClassifyTree;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.PositionPlan;
import lombok.Data;

@Data
public class PositionPlanTreeVO {
    private PositionPlan positionPlan;
    private ClassifyTree classifyTree;
}
