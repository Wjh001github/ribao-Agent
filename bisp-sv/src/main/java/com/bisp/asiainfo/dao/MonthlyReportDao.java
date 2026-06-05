package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.MonthlyReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface MonthlyReportDao extends BaseMapper<MonthlyReport> {

    MonthlyReport updateMonthlyReport(LocalDate startDate,LocalDate endDate,String ntNumber);

    @Select("select * from monthly_report_sum ms " +
            "where ms.dept = #{deptName} and ms.record_date = #{queryDate} " +
            "order by late_rate desc")
    List<MonthlyReport> getMonthlyReportByDept(LocalDate queryDate, String deptName);


    @Select("select * from monthly_report_sum ms " +
            "where ms.record_date = #{queryDate} " +
            "order by late_rate desc")
    List<MonthlyReport> getMonthlyReport(LocalDate queryDate);
}
