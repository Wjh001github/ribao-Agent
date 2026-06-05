package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("business_trip_directive")
public class BusinessTripDirective {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long issuerEmployeeId;
    private String issuerNtNumber;
    /** 逗号分隔的 NT 列表 */
    private String targetNtNumbers;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date anchorDate;
    private Integer durationDays;
    private String dayCountMode;
    private String destination;
    private String companionNt;
    private String rawText;
    private String source;
    private String status;
    private Long consumedByInstanceId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date expireAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
