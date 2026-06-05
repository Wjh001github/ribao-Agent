package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("problem_feedback")
public class ProblemFeedback {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private String submitterName;
    private String submitterNt;
    private String department;
    private String title;
    private String content;
    private Integer status;
    private Long handlerId;
    private String handlerComment;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
