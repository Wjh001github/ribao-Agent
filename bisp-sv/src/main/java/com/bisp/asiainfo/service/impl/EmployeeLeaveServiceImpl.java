package com.bisp.asiainfo.service.impl;

import com.ai.ipu.cache.redis.IRedisCache;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.dao.EmployeeLeaveDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeeLeave;
import com.bisp.asiainfo.entity.OverlapPeriod;
import com.bisp.asiainfo.service.EmployeeLeaveService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import com.bisp.base.core.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeeLeaveServiceImpl extends ServiceImpl<EmployeeLeaveDao, EmployeeLeave> implements EmployeeLeaveService {
    @Autowired
    private EmployeeLeaveDao employeeLeaveDao;
    @Autowired
    private EmployeeDao employeeDao;
    @Autowired
    private RedisCache redisCache;

    @Transactional
    public AjaxResult approveLeave(String ntNumber,int leaveId, String comments) {
        EmployeeLeave employeeLeave = employeeLeaveDao.selectOne(
                new QueryWrapper<EmployeeLeave>().eq("id", leaveId));
        if (employeeLeave == null) {
            return AjaxResult.error("没有该请假记录", null);
        }

        // 设置审核状态为已审核
        employeeLeave.setIsApproved(1);

        // 如果有评论，则设置评论
        if (comments != null) {
            employeeLeave.setComments(comments);
        }

        int updateById = employeeLeaveDao.updateById(employeeLeave);
        if (updateById > 0) {
            return AjaxResult.success("审批操作成功", null);
        } else {
            return AjaxResult.error("审批操作失败", null);
        }
    }

    @Override
    @Transactional
    public AjaxResult addEmployeeLeave(EmployeeLeave employeeLeave) {
        boolean replace = employeeLeave != null && Boolean.TRUE.equals(employeeLeave.getReplaceOverlapping());
        return addEmployeeLeave(employeeLeave, replace);
    }

    @Override
    @Transactional
    public AjaxResult addEmployeeLeave(EmployeeLeave employeeLeave, boolean replaceOverlapping) {
        Employee currentUser = UserInfo.getCurrentUser();
        // 校验开始时间是否早于结束时间
        if (employeeLeave.getStartDate().compareTo(employeeLeave.getEndDate()) > 0) {
            return AjaxResult.error("请假失败 原因：开始时间必须早于结束时间");
        }

        Employee target = currentUser;
        if (employeeLeave.getEmployeeId() != null && employeeLeave.getEmployeeId() > 0
                && !employeeLeave.getEmployeeId().equals(currentUser.getId())) {
            Employee requested = employeeDao.selectById(employeeLeave.getEmployeeId());
            if (requested == null || requested.getStatus() == null || requested.getStatus() != 1) {
                return AjaxResult.error("请假失败：目标员工不存在或已离职");
            }
            target = requested;
        }

        employeeLeave.setEmployeeId(target.getId());
        employeeLeave.setNtNumber(target.getNtNumber());
        employeeLeave.setJobNumber(target.getJobNumber());
        if (employeeLeave.getName() == null || employeeLeave.getName().trim().isEmpty()) {
            employeeLeave.setName(target.getName());
        }
        employeeLeave.setRemarks(employeeLeave.getRemarks());
        employeeLeave.setIsApproved(0);

        // 计算请假天数，包含节假日
        // long leaveDays = ChronoUnit.DAYS.between(startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate(), endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())+1;
        // 计算请假时间，不包含节假日
        // 生成 start 和 end 之间的所有日期
        List<Date> leaveDates = generateDatesBetween(employeeLeave.getStartDate(), employeeLeave.getEndDate());
        // 查询在请假时间段的假期列表
        List<Date> holidayDates = employeeLeaveDao.getHolidayList(employeeLeave.getStartDate(), employeeLeave.getEndDate());
        leaveDates.removeAll(holidayDates);
        int actualLeaveDays = leaveDates.size();
        // 有效的请假天数（除去节假日）
        employeeLeave.setLeaveDays(actualLeaveDays);
        //查询重叠的时间段
        List<OverlapPeriod> overlapPeriods = employeeLeaveDao.findWhetherReport(employeeLeave.getNtNumber(), employeeLeave.getStartDate(), employeeLeave.getEndDate());
        List<OverlapPeriod> allOverlaps = new ArrayList<>();

        for (OverlapPeriod period : overlapPeriods) {
            Date overlapStartDate = period.getStartDate();
            Date overlapEndDate = period.getEndDate();

            // 检查是否有重叠
            if (employeeLeave.getStartDate().before(overlapEndDate) && employeeLeave.getEndDate().after(overlapStartDate)) {
                Date actualOverlapStartDate = overlapStartDate.after(employeeLeave.getStartDate()) ? overlapStartDate : employeeLeave.getStartDate();
                Date actualOverlapEndDate = overlapEndDate.before(employeeLeave.getEndDate()) ? overlapEndDate : employeeLeave.getEndDate();
                allOverlaps.add(new OverlapPeriod(actualOverlapStartDate, actualOverlapEndDate));
            }
        }

        if (replaceOverlapping) {
            List<Long> replacedIds = removeOverlappingLeaves(
                    employeeLeave.getNtNumber(), employeeLeave.getStartDate(), employeeLeave.getEndDate());
            int insert = employeeLeaveDao.insert(employeeLeave);
            if (insert <= 0) {
                return AjaxResult.error("添加记录失败");
            }
            HashMap<String, Object> data = new HashMap<>();
            data.put("replacedLeaveIds", replacedIds);
            data.put("replacedCount", replacedIds.size());
            String msg = replacedIds.isEmpty() ? "添加记录成功" : "已覆盖 " + replacedIds.size() + " 条重叠请假并添加新记录";
            return AjaxResult.success(msg, data);
        }

        if (!allOverlaps.isEmpty()) {
            // 合并重叠的时间段
            Collections.sort(allOverlaps, Comparator.comparing(OverlapPeriod::getStartDate));
            List<OverlapPeriod> mergedOverlaps = new ArrayList<>();
            OverlapPeriod currentOverlap = allOverlaps.get(0);

            for (int i = 1; i < allOverlaps.size(); i++) {
                OverlapPeriod nextOverlap = allOverlaps.get(i);
                if (currentOverlap.getEndDate().after(nextOverlap.getStartDate()) || currentOverlap.getEndDate().equals(nextOverlap.getStartDate())) {
                    currentOverlap.setEndDate(nextOverlap.getEndDate());
                } else {
                    mergedOverlaps.add(currentOverlap);
                    currentOverlap = nextOverlap;
                }
            }
            mergedOverlaps.add(currentOverlap);

            // 构建错误信息
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            StringBuilder overlapTimes = new StringBuilder();
            for (OverlapPeriod period : mergedOverlaps) {
                String overlapStartDateStr = sdf.format(period.getStartDate());
                String overlapEndDateStr = sdf.format(period.getEndDate());
                if (overlapTimes.length() > 0) {
                    overlapTimes.append(", ");
                }
                overlapTimes.append(overlapStartDateStr).append(" 至 ").append(overlapEndDateStr);
            }
            return AjaxResult.error("请假失败 原因：请假时间有重叠，请核对后重新提交！重叠时间：" + overlapTimes.toString());
        }
        int insert = employeeLeaveDao.insert(employeeLeave);
        if (insert <= 0) {
            return AjaxResult.error("添加记录失败");
        }
        return AjaxResult.success("添加记录成功");
    }

    private List<Long> removeOverlappingLeaves(String ntNumber, Date start, Date end) {
        List<Long> replaced = new ArrayList<>();
        if (ntNumber == null || start == null || end == null) {
            return replaced;
        }
        List<EmployeeLeave> overlapping = employeeLeaveDao.findOverlappingLeaves(ntNumber, start, end);
        if (overlapping == null) {
            return replaced;
        }
        for (EmployeeLeave old : overlapping) {
            if (old.getId() != null) {
                employeeLeaveDao.deleteLeaveByEmpId(old.getId().intValue());
                replaced.add(old.getId());
            }
        }
        return replaced;
    }

    //根据id删除员工请假记录
    @Override
    public boolean deleteLeaveByEmpId(int id) {
        return employeeLeaveDao.deleteLeaveByEmpId(id);
    }

    //统计员工请假天数（带节假日）
    @Override
    public AjaxResult countLeaveDaysHaveHoliday(int id) {
        return employeeLeaveDao.countLeaveDaysHaveHoliday(id);
    }

    @Override
    public List<EmployeeLeave> getAllLeaveByNtNumber(String ntNumber) {
        String cacheKey = "employee_leave:list:"+ntNumber;
        List<Object> cacheList = redisCache.getCacheList(cacheKey);
        if (cacheList != null && !cacheList.isEmpty()) {
            return cacheList.stream().map(obj -> (EmployeeLeave) obj).collect(Collectors.toList());
        }
        Employee currentUser = UserInfo.getCurrentUser();
        currentUser.setNtNumber(ntNumber);
        return employeeLeaveDao.getAllLeaveByNtNumber(ntNumber);
    }

    @Override
    public List<EmployeeLeave> getLeaveRecordsByNtNumberAndDateRange(String name,String ntNumber, String startDate, String endDate) {
        return employeeLeaveDao.getLeaveRecordsByNtNumberAndDateRange(name,ntNumber,startDate,endDate);
    }


    @Override
    public int countTotalDays(String ntNumber) {
        return employeeLeaveDao.countTotalDays(ntNumber);
    }



    @Override
    public List<LocalDate> getRequiredReportDays(String startDate, String endDate, String ntNumber) {
        // 1.查出每个人正常工作日的日期列表
        List<Date> listNormal = employeeLeaveDao.getWorkListNormal(startDate, endDate);
        //将日期格式化为YYYY-MM-DD
        List<LocalDate> collect = listNormal.stream().map(date -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()).collect(Collectors.toList());
        // 2.根据姓名查出这个人在这个时间段请假的日期列表
        Map<String, Date> workLeave = employeeLeaveDao.getWorkListLeave(ntNumber);
        // 检查请假日期列表是否为空或长度不足
        if (workLeave == null || workLeave.size() < 1) {
            return null;
        }
        // 获取请假的起始时间和结束时间
        Date start = workLeave.get("start_date");
        Date end = workLeave.get("end_date");
        // 生成 start 和 end 之间的所有日期
        List<Date> leaveDates = generateDatesBetween(start, end);
        // 3.把请假的日期从工作日列表中移除，返回需要填写日报的日期列表
        collect.removeAll(leaveDates);
        return collect;
    }

    @Override
//    统计人员nt账号请假天数，但要排除节假日
    public AjaxResult countLeaveDays(String ntNumber) {
//       查出员工请假的起始时间
        Map<String, Date> startAndEnd = employeeLeaveDao.getWorkListLeave(ntNumber);
        Date start = startAndEnd.get("start_date");
        Date end = startAndEnd.get("end_date");
        // 生成 start 和 end 之间的所有日期
        List<Date> leaveDates = generateDatesBetween(start, end);
        //查询在请假时间段的假期列表
        List<Date> holidayDates = employeeLeaveDao.getHolidayList(start, end);
        leaveDates.removeAll(holidayDates);
        return AjaxResult.success(leaveDates.size());
    }


    @Transactional
    @Override
    public AjaxResult updateByNtNumber(String startDate, String endDate, int id) {
        EmployeeLeave employeeLeave = employeeLeaveDao.selectOne((new QueryWrapper<EmployeeLeave>().eq("id", id)));
        employeeLeave.setId((long) id);
        //将字符串日期格式转换为日期类型
        Date start = Date.from(LocalDate.parse(startDate).atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(LocalDate.parse(endDate).atStartOfDay(ZoneId.systemDefault()).toInstant());
        employeeLeave.setStartDate(start);
        employeeLeave.setEndDate(end);
        if (employeeLeaveDao.updateById(employeeLeave) == 1) {
            return AjaxResult.success("修改成功", null);
        }
        return AjaxResult.error("修改失败", null);
    }


    //    统计人员nt账号请假天数
    private List<Date> generateDatesBetween(Date start, Date end) {
        List<Date> dates = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(start);

        while (!calendar.getTime().after(end)) {
            dates.add(calendar.getTime());
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }

    //    统计人员nt账号请假天数
//    private List<LocalDate> generateDatesBetween(LocalDate start, LocalDate end) {
//        List<LocalDate> dates = new ArrayList<>();
//        LocalDate currentDate = start;
//
//        while (!currentDate.isAfter(end)) {
//            dates.add(currentDate);
//            currentDate = currentDate.plusDays(1);
//        }
//        return dates;
//    }
}
