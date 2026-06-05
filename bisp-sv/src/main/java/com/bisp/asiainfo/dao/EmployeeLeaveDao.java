package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.EmployeeLeave;
import com.bisp.asiainfo.entity.OverlapPeriod;
import com.bisp.base.core.domain.AjaxResult;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.aspectj.weaver.loadtime.Aj;

import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface EmployeeLeaveDao extends BaseMapper<EmployeeLeave> {
    @Delete("delete from employee_leave where id = #{id}")
    boolean deleteLeaveByEmpId(int id);

    @Select("SELECT date " +
            "FROM sys_holiday\n" +
            "WHERE type = 'WORKDAY' AND date BETWEEN #{startDate} AND #{endDate}")
    List<Date> getWorkListNormal(String startDate, String endDate);

    @Select("SELECT date " +
            "FROM sys_holiday " +
            "WHERE type IN ('HOLIDAY', 'WEEKEND') AND date BETWEEN #{startDate} AND #{endDate}")
    List<Date> getHolidayList(Date startDate, Date endDate);


    @Select("SELECT start_date,end_date FROM employee_leave WHERE nt_number=#{ntNumber} ORDER BY start_date")
    Map<String, Date> getWorkListLeave(String ntNumber);

    @Select("SELECT\n" +
            "    start_date AS overlap_start_date,\n" +
            "    end_date AS overlap_end_date\n" +
            "FROM employee_leave\n" +
            "WHERE nt_number = #{ntNumber}\n" +
            "  AND ((#{start} < end_date)\n" +
            "    AND (#{end} > start_date))")
    List<OverlapPeriod> findWhetherReport(String ntNumber, Date start, Date end);

    @Select("SELECT id, start_date, end_date FROM employee_leave WHERE nt_number = #{ntNumber} " +
            "AND start_date < #{end} AND end_date > #{start}")
    List<EmployeeLeave> findOverlappingLeaves(@Param("ntNumber") String ntNumber,
                                              @Param("start") Date start,
                                              @Param("end") Date end);


    @Select("SELECT\n" +
            "    id,\n" +
            "    DATEDIFF(end_date, start_date) + 1 AS total_days\n" +
            "FROM\n" +
            "    employee_leave\n" +
            "WHERE\n" +
            "        id = #{id};")
    AjaxResult countLeaveDaysHaveHoliday(int id);

    @Select("SELECT SUM(leave_days) AS total_leave_days\n" +
            "FROM employee_leave\n" +
            "WHERE nt_number = #{ntNumber};\n")
    int countTotalDays(String ntNumber);


    @Select("SELECT * \n" +
            "FROM \n" +
            "    employee_leave el\n" +
            "LEFT JOIN \n" +
            "    employee_role er ON el.approver_id = er.id\n" +
            "WHERE \n" +
            "    el.nt_number = #{ntNumber};\n")
    List<EmployeeLeave> getAllLeaveByNtNumber(String ntNumber);




        List<EmployeeLeave> getLeaveRecordsByNtNumberAndDateRange(String name,String ntNumber, String startDate, String endDate);



//
//    @Select("SELECT\n" +
//            "    start_date,\n" +
//            "    end_date\n" +
//            "FROM\n" +
//            "    employee_leave\n" +
//            "WHERE\n" +
//            "        nt_number = #{ntNumber}\n" +
//            "ORDER BY\n" +
//            "    start_date DESC\n" +
//            "LIMIT 1;")
//    HashMap<Date,String> getTheLatestLeaveOne(String ntNumber);
//
//    @Select("SELECT\n" +
//            "    start_date,\n" +
//            "    end_date\n" +
//            "FROM\n" +
//            "    employee_leave\n" +
//            "WHERE\n" +
//            "        nt_number = #{ntNumber};")
//    List<Date> getAllLeaveTimer(String ntNumber);
}
