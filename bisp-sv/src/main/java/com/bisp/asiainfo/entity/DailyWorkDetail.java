package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("daily_work_detail")
public class DailyWorkDetail {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private Long jobId;
	private String content;
	private String jobDescribe;
	private Double jobDuration;
	private Integer correlationdmp;
	private Integer completionStatus;
	private Integer sort;

}
