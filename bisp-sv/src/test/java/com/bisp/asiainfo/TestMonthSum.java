package com.bisp.asiainfo;

import com.bisp.SpringBispApplication;
import com.bisp.asiainfo.service.MonthlyReportService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.time.LocalDate;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = SpringBispApplication.class)
public class TestMonthSum {

    @Autowired
    MonthlyReportService monthlyReportService;

    @Test
    public void test(){
        LocalDate date = LocalDate.of(2024, 10, 31);
        monthlyReportService.updateMonthlyReport(date);
    }
}
