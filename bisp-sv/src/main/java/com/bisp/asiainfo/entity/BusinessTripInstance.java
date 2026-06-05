package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("business_trip_instance")
public class BusinessTripInstance {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private String ntNumber;
    private String name;
    private Long directiveId;
    private String companionNt;
    private String companionName;
    private String destination;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate;
    private Integer durationDays;
    private String dayCountMode;
    private Long leaveId;
    private Integer lapId;
    private Long noticeId;
    private String workflowStatus;
    private String parseSnapshot;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
