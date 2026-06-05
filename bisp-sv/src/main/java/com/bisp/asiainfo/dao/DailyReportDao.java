package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.DailyReport;
import com.bisp.asiainfo.entity.vo.DeptDailyReportVO;
import com.bisp.asiainfo.entity.vo.ReportedSum;
import com.bisp.asiainfo.entity.vo.TotalReportSumVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Mapper
public interface DailyReportDao extends BaseMapper<DailyReport> {

    @Select("SELECT * \n" +
            "FROM (\n" +
            "    SELECT *\n" +
            "    FROM daily_work_report a \n" +
            "    WHERE a.nt_number = #{ntNumber}\n" +
            "    ORDER BY a.job_date DESC\n" +
            ") AS ordered_reports\n" +
            "LIMIT 5 OFFSET #{startNum};")
    List<DailyReport> getDailyReportBySort(String ntNumber,Integer startNum);

    TotalReportSumVO getTotalReportsByDept(@Param("ntNumbers") List<String> ntNumbers, @Param("date") Date date);

    List<ReportedSum> getReportedSumByDept(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("pageSize") Integer pageSize,
            @Param("offset") Integer offset,
            @Param("deptName") String deptName);

    List<ReportedSum> getReportedSum(@Param("workDays") List<LocalDate> workDays,
                                     @Param("pageSize") Integer pageSize,
                                     @Param("offset") Integer offset);

    Integer getReportedSumNumByDept(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("pageSize") Integer pageSize,
            @Param("offset") Integer offset,
            @Param("deptName") String deptName);

    Integer getReportedSumNum(@Param("workDays") List<LocalDate> workDays);

    List<DeptDailyReportVO> getUnreportedDates(@Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate,
                                               @Param("offset") int offset,
                                               @Param("limit") int limit,
                                               @Param("ntNumbers") List<String> ntNumbers);

    Integer getUnreportedDatesNum(@Param("startDate") LocalDate startDate,
                                  @Param("endDate") LocalDate endDate,
                                  @Param("ntNumbers") List<String> ntNumbers);

    @Select("SELECT \n" +
            "    e.name AS employee_name,\n" +
            "    e.nt_number,\n" +
            "    e.job_number\n" +
            "FROM daily_work_report e\n" +
            "WHERE e.process_status = '1'\n" +
            "    AND e.nt_number NOT IN (\n" +
            "        SELECT DISTINCT nt_number \n" +
            "        FROM daily_work_report \n" +
            "        WHERE job_date = DATE_SUB(CURDATE(), INTERVAL 1 DAY)\n" +
            "    )\n" +
            "    AND EXISTS (\n" +
            "        SELECT 1 \n" +
            "        FROM sys_holiday sh\n" +
            "        WHERE sh.type = DATE_SUB(CURDATE(), INTERVAL 1 DAY)\n" +
            "            AND sh.type = 'WORKDAY'\n" +
            "    )")
    List<DailyReport> getStatus();
//查找48小时未审核的日报
    @Select("SELECT \n" +
            "    d.name AS employee_name,\n" +
            "    d.nt_number,\n" +
            "    d.job_number,\n" +
            "    d.job_date,\n" +
            "    d.create_time,\n" +
            "    TIMESTAMPDIFF(HOUR, d.create_time, NOW()) as hours_overdue\n" +
            "FROM daily_work_report d\n" +
            "WHERE d.process_status = 0\n" +
            "    AND d.create_time <= DATE_SUB(NOW(), INTERVAL 48 HOUR)\n" +
            "    AND EXISTS (\n" +
            "        SELECT 1 FROM sys_holiday sh \n" +
            "        WHERE DATE(d.create_time) = sh.date \n" +
            "            AND sh.type = 'WORKDAY'\n" +
            "    )\n" +
            "ORDER BY d.create_time ASC")
    List<DailyReport> getUnsubmittedEmployeesBy48Time(int i);
}

