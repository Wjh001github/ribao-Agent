package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.SysHoliday;

import java.time.LocalDate;
import java.util.List;

public interface SysHolidayService extends IService<SysHoliday> {

    /**
     * 获取指定时间区间的节假日
     */
    List<SysHoliday> getHolidayByDates(LocalDate startDate, LocalDate endDate);

    /**
     * 获取指定时间区间的工作日
     * @return
     */
    List<SysHoliday> getWorkDays(LocalDate startDate, LocalDate endDate);

    public void saveHoliday(int year);
}
