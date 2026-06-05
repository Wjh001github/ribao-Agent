package com.bisp.asiainfo.entity.vo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ReportedSum {
    String name;
    String jobNumber;
    String ntNumber;
    String deptName;
    Integer reportCount;
    String jobDates;
    Integer lateCount;
}
