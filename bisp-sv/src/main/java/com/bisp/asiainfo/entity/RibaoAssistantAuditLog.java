package com.bisp.asiainfo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("ribao_assistant_audit_log")
public class RibaoAssistantAuditLog {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String sessionId;
    private String triggerNt;
    private String rawUtterance;
    private String parsedJson;
    private Long directiveId;
    private Long businessTripInstanceId;
    private Long leaveId;
    private Integer lapId;
    private Long noticeId;
    private String actionType;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
