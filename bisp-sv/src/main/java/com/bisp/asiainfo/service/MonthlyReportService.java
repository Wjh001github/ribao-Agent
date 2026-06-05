package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.MonthlyReport;

import java.time.LocalDate;

public interface MonthlyReportService extends IService<MonthlyReport> {
    void updateMonthlyReport(LocalDate date);
}
