package com.bisp.asiainfo.entity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.bisp.asiainfo.entity.DailyReport;
import com.bisp.asiainfo.entity.DailyWorkDetail;
import com.bisp.asiainfo.entity.Employee;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;


@Data
public class DeptDailyReportVO {
    //部门、 人员、账号、工号、日期、 工作内容、时长、完成百分比、工作描述、 加权时长、总时长、总加权时长、审核 状态、审核意见、是否关联DMP
    private String deptName;
    //0：已提交，1：未提交，
    private Integer status;
    private Long reportId;
    private Long jobId;
    private String content;
    private String jobDescribe;
    private Double jobDuration;
    private Integer correlationdmp;
    private Integer completionStatus;
    private Integer sort;
    private Long detailId;
    private String name;
    private String jobNumber;
    private String ntNumber;
//    @JsonFormat(pattern = "yyyy-MM-dd")
    private String jobDate;
    private Double weightDuration;
    private Double totalDuration;
    private Double totalWeightDuration;
    private Integer processStatus;
    private String processComments;
}
