package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("monthly_report_sum")
public class MonthlyReport {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    String name;
    String jobNumber;
    String ntNumber;
    String dept;
    Integer reportCount;
    String reportDates;
    Integer unReportCount;
    String unReportDates;
    Integer lateCount;
    String lateDates;
    Double lateRate;
    Integer lawDays;
    Integer workDays;
    @JsonFormat(pattern = "yyyy-MM-dd")
    Date recordDate;
}
