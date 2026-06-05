package com.bisp.asiainfo.entity.request;

import lombok.Data;

@Data
public class EmployeeRequestDto {
    private String name;
    private String ntNumber;
    private String jobNumber;
    private String deptName;
    private Integer page;
    private Integer pageSize;
}
