package com.bisp.asiainfo.entity;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class WorkOrder {
    private Long ouid;
    private String woCode;
    private String woDesc;
    private String woEng;
    private Integer woState;
    private LocalDateTime woCreatetime;
    private LocalDateTime woEndtime;
    private String woUser;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
