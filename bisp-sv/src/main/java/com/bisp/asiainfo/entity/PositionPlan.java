package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("position_level_plan")
public class PositionPlan {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private Long postId;
	private String classify;
	private Integer weight;
	private Double coefficient;
	private String code;
	private Long parentId;
	private Integer parentClassify;
}
