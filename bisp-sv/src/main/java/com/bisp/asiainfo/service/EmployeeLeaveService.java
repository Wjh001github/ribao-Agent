package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.EmployeeLeave;
import com.bisp.base.core.domain.AjaxResult;

import java.time.LocalDate;
import java.util.List;

public interface EmployeeLeaveService extends IService<EmployeeLeave> {

    AjaxResult addEmployeeLeave(EmployeeLeave employeeLeave);

    /** @param replaceOverlapping 为 true 时删除与新区间重叠的旧请假再新增 */
    AjaxResult addEmployeeLeave(EmployeeLeave employeeLeave, boolean replaceOverlapping);

    //根据id删除员工请假记录
    abstract boolean deleteLeaveByEmpId(int id);

    List<LocalDate> getRequiredReportDays(String startDate, String endDate, String ntNumber);

    AjaxResult updateByNtNumber(String startDate, String endDate, int id);

    AjaxResult countLeaveDays(String ntNumber);

    AjaxResult countLeaveDaysHaveHoliday(int id);

    List<EmployeeLeave> getAllLeaveByNtNumber(String ntNumber);

    List<EmployeeLeave> getLeaveRecordsByNtNumberAndDateRange(String name,String ntNumber, String startDate, String endDate);

    int countTotalDays(String ntNumber);

    AjaxResult approveLeave(String ntNumber,int leaveId, String comments);
}
