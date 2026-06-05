package com.bisp.asiainfo.controller;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeeLeave;
import com.bisp.asiainfo.service.EmployeeLeaveService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import com.bisp.base.core.redis.RedisCache;
import com.bisp.base.utils.StringUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

@RestController
@RequestMapping(value = "/employeeLeave")
public class  EmployeeLeaveController {
    @Autowired
    private EmployeeLeaveService employeeLeaveService;
    private final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    RedisCache redisCache;

    public EmployeeLeaveController(EmployeeLeaveService employeeLeaveService, ObjectMapper objectMapper) {
        this.employeeLeaveService = employeeLeaveService;
        this.objectMapper = objectMapper;
    }

    //查询已审核的请假记录
    @GetMapping("/allLeaved")
    public AjaxResult getAllLeaved() {
        List<EmployeeLeave> employeeLeaveList = employeeLeaveService.list(
                new LambdaQueryWrapper<EmployeeLeave>()
                .eq(EmployeeLeave::getIsApproved, 1));
        return AjaxResult.success("查询成功", employeeLeaveList);
    }
    //查询未审核的请假记录
    @GetMapping("/allLeaving")
    public AjaxResult getAllLeaving() {
        List<EmployeeLeave> employeeLeaveList = employeeLeaveService.list
                (new LambdaQueryWrapper<EmployeeLeave>()
                .eq(EmployeeLeave::getIsApproved, 0));
        return AjaxResult.success("查询成功", employeeLeaveList);
    }

    //请假的审核
    @PostMapping(value = "/approveLeave")
    public AjaxResult approveLeave(@RequestBody HashMap<String, Object> input) {
        String ntNumber = (String) input.get("ntNumber");
        int leaveId = (int) input.get("leaveId");
        String comments = (String) input.get("comments");
        String key = ntNumber + "Approving";

        ReentrantLock lock = lockMap.computeIfAbsent(key, k -> new ReentrantLock());
        lock.lock();

        try {
            return employeeLeaveService.approveLeave(ntNumber, leaveId, comments);
        } catch (Exception e) {
            return AjaxResult.error("操作失败", null);
        } finally {
            lock.unlock();
        }
    }

    //getAllLeaveReportByNtNumbers
    //获取到ntnumber的列表,然后批量的根据列表里的ntnumber来查询该员工的所有请假记录
    @PostMapping("/getAllLeaveReportByNtnumbers")
    public AjaxResult getAllLeaveReportByNtnumbers(@RequestBody String requestBody) {
        try {
            // 尝试解析为包含 ntNumbers 的对象
            Map<String, Object> requestMap = objectMapper.readValue(requestBody, Map.class);
            List<String> ntNumbers = (List<String>) requestMap.get("ntNumbers");

            // 使用 Lambda 表达式查询请假记录
            List<EmployeeLeave> leaveList = employeeLeaveService.list(new LambdaQueryWrapper<EmployeeLeave>()
                    .in(EmployeeLeave::getNtNumber, ntNumbers));

            // 创建一个格式化对象
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            // 创建一个新的列表来存储格式化后的结果
            List<Map<String, Object>> formattedLeaveList = new ArrayList<>();
            for (EmployeeLeave leave : leaveList) {
                Map<String, Object> formattedLeave = new HashMap<>();

                // 将原始字段复制到新的 Map 中
                formattedLeave.put("id", leave.getId());
                formattedLeave.put("name", leave.getName());
                formattedLeave.put("employeeId", leave.getEmployeeId());
                formattedLeave.put("leaveType", leave.getLeaveType());
                formattedLeave.put("startDate", dateFormat.format(leave.getStartDate()));
                formattedLeave.put("endDate", dateFormat.format(leave.getEndDate()));
                formattedLeave.put("leaveDays", leave.getLeaveDays());
                formattedLeave.put("department", leave.getDepartment());
                formattedLeave.put("ntNumber", leave.getNtNumber());
                formattedLeave.put("jobNumber", leave.getJobNumber());
                formattedLeave.put("remarks", leave.getRemarks());
                formattedLeave.put("isApproved", leave.getIsApproved());
                formattedLeave.put("comments", leave.getComments());
                // 添加到列表中
                formattedLeaveList.add(formattedLeave);
            }
            System.out.println("Formatted Leave List: " + formattedLeaveList);

            return AjaxResult.success("查询成功", formattedLeaveList);
        } catch (Exception e) {
            return AjaxResult.error("请求数据格式错误", null);
        }
    }


    @GetMapping("/getAllLeaveReport")
    public AjaxResult getAllLeaveReport() {
        // 获取所有请假记录
        List<EmployeeLeave> leaveList = employeeLeaveService.list();

        // 创建一个格式化对象
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        // 创建一个新的列表来存储格式化后的结果
        List<Map<String, Object>> formattedLeaveList = new ArrayList<>();
        for (EmployeeLeave leave : leaveList) {
            Map<String, Object> formattedLeave = new HashMap<>();

            // 将原始字段复制到新的Map中
            formattedLeave.put("id", leave.getId());
            formattedLeave.put("name", leave.getName());
            formattedLeave.put("employeeId", leave.getEmployeeId());
            formattedLeave.put("leaveType", leave.getLeaveType());
            formattedLeave.put("startDate", dateFormat.format(leave.getStartDate()));
            formattedLeave.put("endDate", dateFormat.format(leave.getEndDate()));
            formattedLeave.put("leaveDays", leave.getLeaveDays());
            formattedLeave.put("department", leave.getDepartment());
            formattedLeave.put("ntNumber", leave.getNtNumber());
            formattedLeave.put("jobNumber", leave.getJobNumber());
            formattedLeave.put("remarks", leave.getRemarks());
            formattedLeave.put("isApproved", leave.getIsApproved());
            formattedLeave.put("comments", leave.getComments());
            // 添加到新列表中
            formattedLeaveList.add(formattedLeave);
        }
        return AjaxResult.success("查询成功", formattedLeaveList);
    }


    //添加请假的情况
    @PostMapping("/addLeave")
    public AjaxResult addEmployeeLeave(@RequestBody EmployeeLeave employeeLeave) {
        return employeeLeaveService.addEmployeeLeave(employeeLeave);
    }

    //统计请假天数（带节假日）
    @GetMapping("/countLeaveDaysHaveHoliday")
    public AjaxResult countLeaveDaysHaveHoliday(@RequestParam int id) {
        if (employeeLeaveService.countLeaveDaysHaveHoliday(id) == null) {
            return AjaxResult.error("该用户不存在或没有请假记录");
        }
        return AjaxResult.success("请假天数：（包含节假日）", employeeLeaveService.countLeaveDaysHaveHoliday(id));
    }

    // 根据姓名统计请假的天数（排除节假日）
    @GetMapping("/countDays")
    public AjaxResult countLeaveDays(@RequestParam String ntNumber) {
        if (StringUtil.isEmpty(ntNumber)) {
            return AjaxResult.error("ntNumber为空");
        }
        return employeeLeaveService.countLeaveDays(ntNumber);
    }

    //统计某员工所有的请假天数
    @GetMapping("/countTotalLeaveDays")
    public AjaxResult countTotal(@RequestParam String ntNumber) {
        return AjaxResult.success(employeeLeaveService.countTotalDays(ntNumber));
    }

    //查询某员工已经通过审核的请假
    @GetMapping("/getEmpLeaved")
    public AjaxResult getEmpLeaved(@RequestParam String ntNumber) {
        LambdaQueryWrapper<EmployeeLeave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EmployeeLeave::getNtNumber, ntNumber);
        queryWrapper.eq(EmployeeLeave::getIsApproved, 1);
        if (employeeLeaveService.list(queryWrapper) != null) {
            return AjaxResult.success("查询成功", employeeLeaveService.list(queryWrapper));
        }
        return AjaxResult.success("未查到请假记录");
    }


    //查询某员工没有通过审核的请假
    @GetMapping("/getEmpLeaving")
    public AjaxResult getEmpLeaving(@RequestParam String ntNumber) {
        LambdaQueryWrapper<EmployeeLeave> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(EmployeeLeave::getNtNumber, ntNumber);
        queryWrapper.eq(EmployeeLeave::getIsApproved, 0);
        if (employeeLeaveService.list(queryWrapper) != null) {
            return AjaxResult.success("查询成功", employeeLeaveService.list(queryWrapper));
        }
       return AjaxResult.success("未查到请假记录");
    }

    //查询某员工的所有请假记录
    @GetMapping("/getAllLeaveReportByNtnumber")
    public AjaxResult getAllLeaveReportByNtnumber(@RequestParam String ntNumber) {
        Employee currentUser = UserInfo.getCurrentUser();

        if (employeeLeaveService.getAllLeaveByNtNumber(ntNumber) != null) {
            return AjaxResult.success("该用户的所有请假记录", employeeLeaveService.getAllLeaveByNtNumber(ntNumber));
        }
        return AjaxResult.error("该用户不存在或没有请假记录");
    }

    //根据传入的起始时间来查询该员工在此起始时间的所有请假记录
    @GetMapping("/getLeaveByTime")
    public AjaxResult getLeaveByTime(@RequestParam String name, String ntNumber, String startDate, String endDate) {
        return AjaxResult.success("查询成功", employeeLeaveService.getLeaveRecordsByNtNumberAndDateRange(name, ntNumber, startDate, endDate));
    }


    //根据用户的请假表的Id号来删除所有请假记录
    @GetMapping("/deleteLeaveById")
    public AjaxResult deleteEmployeeLeave(@RequestParam int id) {
//  根据用户id号删除请假记录
        if (employeeLeaveService.deleteLeaveByEmpId(id)) {
            return AjaxResult.success("删除记录成功", employeeLeaveService.deleteLeaveByEmpId(id));
        }
        return AjaxResult.error("删除记录失败");
    }


    //根据ntNumber来统计用户在传入时间段填写日报的日期集合
    @GetMapping("/getWorkDays")
    public AjaxResult getWorkDays(@RequestParam String startDate, String endDate, String ntNumber) {
        return AjaxResult.success("需要填写的日报列表", employeeLeaveService.getRequiredReportDays(startDate, endDate, ntNumber));
    }


    //    根据ntNumber修改请假记录
    @PostMapping("/updateLeaveByNtNumber")
    public AjaxResult updateLeaveByNtNumber(@RequestBody String startDate, String endDate, int id) {
        return AjaxResult.success(employeeLeaveService.updateByNtNumber(startDate, endDate, id));
    }


}
