package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;

@Data
@TableName("daily_work_report")
public class DailyReport implements Serializable {
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private String name;
	private String jobNumber;
	private String ntNumber;
	@JsonFormat(pattern = "yyyy-MM-dd")
	private Date jobDate;
	private Double weightDuration;
	private Double totalDuration;
	private Double totalWeightDuration;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createTime;
	private Long createUser;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date editTime;
	private Long editUser;
	private Integer processStatus;
	private String processComments;

}
