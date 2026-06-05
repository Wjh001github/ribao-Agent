package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;


import java.util.Date;

@Data
@TableName("lap_info")
public class LapInfo {

    @TableId(value = "lap_id", type = IdType.AUTO)
    private Integer lapId;

    @TableField("name")
    private String name;

    @TableField("nt_number")
    private String ntNumber;

    private String reviewerName;

    private String deptName;
    @TableField("lap_state")
    private int lapState;

    @TableField("action")
    private String action;

    @TableField("duration")
    private Double duration;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime; // 请假开始日期

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime; // 请假结束日期

    @TableField("reviewer_id")
    private Long reviewerId;

    @TableField("post_id")
    private Long postId;

    @TableField("reimbursement_content")
    private String reimbursementContent;

    // 添加一个方法来转换报销状态
    public String getLapStateDescription() {
        switch (this.lapState) {
            case 0:
                return "未报销";
            case 1:
                return "已报销";
            case 2:
                return "拒绝报销";
            default:
                return "报销状态异常请联系管理员";
        }
    }
}
