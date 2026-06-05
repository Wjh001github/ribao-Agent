package com.bisp.asiainfo.entity.vo;

import lombok.Data;

@Data
public class EmployeeShowVo {
    private Long id;
    private String name;
    private String jobNumber;
    private String ntNumber;
    private String phone;
    private String deptName;
    private Long postId;
    private Integer status;
    private String postName;
    private String scheme;
    private Integer efficiencyLevel;
    private String classifies;
    private Long reviewerId;
    private String reviewerName;
}
