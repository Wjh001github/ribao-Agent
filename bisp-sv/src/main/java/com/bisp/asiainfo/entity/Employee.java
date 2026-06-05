package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@TableName("employee_info")
public class Employee {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private String name;
	private String jobNumber;
	private String ntNumber;
	private String phone;
	private Long postId;
	private Long reviewerId;
	private Integer status; // 1: 在职, 0: 离职
	@JsonIgnore
	private String pwd;
}
