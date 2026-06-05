package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class EmployeeLeave {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id; // 主键自增id
    private String name; // 姓名
    private Long employeeId; // 员工ID
    private Integer leaveType; // 请假类型（0: 年假, 1: 病假, 2: 事假）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startDate; // 请假开始日期
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endDate; // 请假结束日期
    private double leaveDays; // 请假天数
    private String department; // 部门名称
    private String ntNumber; // NT账号
    private String jobNumber; // 工号
    private String remarks; // 备注
    private Integer isApproved; // 是否已审核（0: 未审核, 1: 已审核）
    private String comments; // 领导审批评论

    /** 为 true 时：与本次区间重叠的旧请假记录将被删除后写入新记录（非表字段） */
    @TableField(exist = false)
    private Boolean replaceOverlapping;
}