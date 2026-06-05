package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("employee_position_level_plan")
public class EmployeePosition {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private Long userId;
	private Long postId;
	private Double efficiencyLevel;
}
