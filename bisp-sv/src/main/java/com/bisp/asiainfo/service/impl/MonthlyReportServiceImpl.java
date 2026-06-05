package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.dao.MonthlyReportDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.MonthlyReport;
import com.bisp.asiainfo.entity.SysHoliday;
import com.bisp.asiainfo.service.MonthlyReportService;
import com.bisp.asiainfo.service.SysHolidayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MonthlyReportServiceImpl extends ServiceImpl<MonthlyReportDao, MonthlyReport> implements MonthlyReportService {

    @Autowired
    private MonthlyReportDao monthlyReportDao;
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private SysHolidayService sysHolidayService;

    @Override
    public void updateMonthlyReport(LocalDate date) {
        // 每个人的情况都要统计直接根据nt一条条统计过去
        // 1.查询状态正常的员工
        List<Employee> employees = employeeDao.selectList(new QueryWrapper<Employee>().eq("status", "1"));
        // 2.设置统计的日期
        LocalDate startDate = date.withDayOfMonth(1);
        LocalDate endDate = date.withDayOfMonth(date.lengthOfMonth());
        List<SysHoliday> workDaysByDates = sysHolidayService.getWorkDays(startDate, endDate);
        Integer lawDays = workDaysByDates.size();
        // 如果当前日期在传入日期内，则取当前日期为结束日期
//        LocalDate yesterday = LocalDate.now().minusDays(1);
        if (date.getMonthValue() == startDate.getMonthValue()) {
            endDate = date;
        }
        List<SysHoliday> workDays = sysHolidayService.getWorkDays(startDate, endDate);
        Integer workDaysNum = workDays.size();
        List<MonthlyReport> monthlyReports = new ArrayList<>();
        for (Employee employee : employees) {
            String ntNumber = employee.getNtNumber();
            MonthlyReport monthlyReport = monthlyReportDao.updateMonthlyReport(startDate, endDate, ntNumber);
            if (monthlyReport != null) {
                Integer unReported = monthlyReport.getUnReportCount();
                Integer lateCount = monthlyReport.getLateCount();
                Double lateRate = (double)(unReported + lateCount) / (double) workDays.size();
                Double roundedLateRate = Math.round(lateRate * 100.0) / 100.0;
                monthlyReport.setLateRate(roundedLateRate);
                monthlyReport.setLawDays(lawDays);
                monthlyReport.setWorkDays(workDaysNum);
                monthlyReport.setRecordDate(Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                monthlyReports.add(monthlyReport);
            }
        }
        this.saveBatch(monthlyReports);
        // 删除之前的数据，因为是月统计，所以不需要详细到每一天
        this.remove(new QueryWrapper<MonthlyReport>().between("record_date", startDate, endDate.minusDays(1)));
    }
}
