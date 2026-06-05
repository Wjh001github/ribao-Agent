package com.bisp.asiainfo.entity.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReportRequestDto {

    private LocalDate startDate;
    private LocalDate endDate;
    private String deptName;
    private String queryName;
    private String name;
    private String ntNumber;
    private String jobNumber;
    private String jobDescribe;
    private Integer page;
    private Integer pageSize;
    private Integer status;

}
