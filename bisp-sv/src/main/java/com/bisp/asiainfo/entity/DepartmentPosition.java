package com.bisp.asiainfo.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("department_position_info")
public class DepartmentPosition {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private String post;
	private String dept;
	private String scheme;
}
