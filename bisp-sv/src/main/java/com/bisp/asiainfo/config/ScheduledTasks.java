package com.bisp.asiainfo.config;

import com.bisp.asiainfo.service.MonthlyReportService;
import com.bisp.asiainfo.service.SysHolidayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ScheduledTasks {

    @Autowired
    private MonthlyReportService monthlyReportService;
    @Autowired
    private SysHolidayService sysHolidayService;

    @Scheduled(cron = "0 0 0 * * ?") // 每天晚上12点执行
    public void updateUserHabitsTask() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        monthlyReportService.updateMonthlyReport(yesterday);
    }

    @Scheduled(cron = "0 0 0 30 12 *")
    public void updateHoliday() {
        sysHolidayService.saveHoliday(LocalDate.now().getYear()+1);
    }

}
