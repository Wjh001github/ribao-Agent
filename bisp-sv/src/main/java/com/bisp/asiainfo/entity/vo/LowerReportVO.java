package com.bisp.asiainfo.entity.vo;

import com.bisp.asiainfo.entity.DailyReport;
import com.bisp.asiainfo.entity.Employee;
import lombok.Data;

import java.util.List;

@Data
public class LowerReportVO {
    Employee employee;
    List<DailyReportVO> dailyReportVOList;
}
