package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.entity.request.EmployeeRequestDto;
import com.bisp.asiainfo.entity.vo.EmployeeVO;
import com.bisp.asiainfo.service.EmployeePositionService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.util.PasswordUtils;
import com.bisp.base.core.domain.AjaxResult;
import com.bisp.base.core.redis.RedisCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.persistence.Cacheable;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping(value = "/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private RedisCache redisCache;

    //传入审核人id和postid查出对应的审核人姓名和自己所属的部门
    @GetMapping("/getReviewerNameAndDeptName")

    public AjaxResult getReviewerNameAndDeptName(@RequestParam("reviewerId") String reviewerId, @RequestParam("postId") String postId) {
        Map<String, Object> map = employeeService.getReviewerNameAndDeptName(reviewerId, postId);

        if (map != null && map.get("reviewer_name") != null && map.get("department_name") != null) {
            return AjaxResult.success(map);
        }
        return AjaxResult.error("未找到对应的审核人或部门信息，请检查报销单中的审核人配置", null);
    }

    //查询传入ntNumber的用户职位和部门
    @GetMapping("/findPostByNtNumber")
    public AjaxResult findPostByNtNumber(@RequestParam("ntNumber") String ntNumber) {

        AjaxResult employee = employeeService.getpostByNt(ntNumber);
        if (employee != null) {
            return AjaxResult.success(employee);
        }
        return AjaxResult.error("未找到该员工，请确认 NT 账号是否正确", null);
    }
    /**
     * 已测试
     * 根据id查询用户信息
     */
//    @Cacheable(value = "employee", key = "#id")
    @PostMapping("findUserById/{id}")
    public AjaxResult getEmployeeById(@PathVariable Long id) {
        //定义缓存key
        String cacheKey = "employee:id:" + id;
        Employee emp = redisCache.getCacheObject(cacheKey);
        if (emp != null) {
            return AjaxResult.success(emp);
        }
        emp = employeeService.getById(id);
        if (emp != null) {
            redisCache.setCacheObject(cacheKey, emp);
            redisCache.setCacheObject(cacheKey, emp,30, TimeUnit.MINUTES);
            return AjaxResult.success(emp);
        }
        return AjaxResult.error("该用户不存在", null);
    }

    @PostMapping("findUserDetails")
    public AjaxResult getEmployeeDetails(@RequestParam("ntNumber") String ntNumber) {
        Employee employee = employeeService.getEmployeeByNt(ntNumber);
        //获取当前登录的用户ntNumber
        return AjaxResult.success(employee);
    }

    /**
     * 已测试
     * 删除用户，即用户的status改为0即为离职
     */
    @RequestMapping("deleteById")
    public AjaxResult deleteEmployeeById(@RequestParam("id") String id) {
        //        TODO
//        判断是否用户权限来删除用户
        Employee employee = employeeService.getById(id);
        employee.setStatus(0);
        if (employeeService.updateById(employee)) {
            return AjaxResult.success("离职成功", null);
        }
        return AjaxResult.error("用户已离职", null);
    }

    /**
     * 查看指定部门的下属
     */
    @PostMapping("/getByDept")
    public AjaxResult getEmployeesByDeptName(@RequestBody EmployeeRequestDto employeeRequestDto) {
        // 默认页数1，条数10
        if (employeeRequestDto.getPage() == null) {
            employeeRequestDto.setPage(1);
        }
        if (employeeRequestDto.getPageSize() == null) {
            employeeRequestDto.setPageSize(10);
        }
        HashMap<String, Object> map = employeeService.getEmployeesByDeptName(employeeRequestDto);
        return AjaxResult.success(map);
    }

    /**
     * 已测试
     * 根据id修改用户
     */
    @Transactional
    @PostMapping("/updateUserById")
    public AjaxResult updateEmployeeById(@RequestBody EmployeeVO employeeVo) {

        if (employeeVo.getId() != null) {
            // ---------------------整体迁移到 service 方法里
            return employeeService.updateEmployee(employeeVo);
            // -------------------------------------------
        } else {
            // ----修改  除了空不就是不空
            // -----修改  这样写还是相当于把入参全部又返回了一遍，没有必要这样写
//            return AjaxResult.success("添加员工成功", employeeService.addEmployee(employeeVo));
            return employeeService.addEmployee(employeeVo);
        }
    }


    //查找在指定部门中角色是项目经理的人员
    @GetMapping("/getRoleIsProjectManager")
    public AjaxResult getManager(@RequestParam String deptName) {
        List<Employee> empList = employeeService.getManager(deptName);
        if (empList != null && empList.size() > 0) {
            return AjaxResult.success("查询成功", empList);
        }
        return AjaxResult.error("当前部门暂无可用审核人，请联系管理员配置部门经理", null);
    }


    //领导直接对员工密码进行重置，重置的密码为job_number
    //TODO权限鉴定
    @GetMapping("/resetPwdEmp")
    public AjaxResult resetPwdByLeader(@RequestParam String ntNumber) throws Exception {
        Employee emp = employeeService.getEmployeeByNt(ntNumber);
        if (emp != null) {
            String JobNumber = emp.getJobNumber();
            String newPassword = PasswordUtils.md5Encrypt(JobNumber);
            emp.setPwd(newPassword);
            return AjaxResult.success(employeeService.updateEmployee(emp));
        }
        return AjaxResult.error("该用户不存在", null);
    }

    /**
     * 查看下属
     */
    @PostMapping("/getLowers")
//    @PreAuthorize("hasRole('ADMIN')")
    public AjaxResult getLower(@RequestBody HashMap<String, Object> input) {
        String date = (String) input.get("date");
        Date parsedDate = null;
        if (date != null && !date.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            try {
                parsedDate = sdf.parse(date);
            } catch (Exception e) {
                return AjaxResult.error("日期格式错误", null);
            }
        }
        String ntNumber = (String) input.get("ntNumber");
        if (ntNumber != null && !ntNumber.isEmpty()) {
            List<HashMap<String, Object>> lowers = employeeService.getLowers(ntNumber, parsedDate);
            if (lowers != null && lowers.size() > 0) {
                return AjaxResult.success("查询成功", lowers);
            }
            return AjaxResult.success("暂无下属", null);
        } else {
            return AjaxResult.error("nt账号不能为空", null);
        }
    }

    /**
     * 查看所有下属
     */
    @PostMapping("/getAllLowers")
//    @PreAuthorize("hasRole('ROLE_USER')")
    public AjaxResult getAllLowers(@RequestBody HashMap<String, Object> input) {
        String date = (String) input.get("date");
        Date parsedDate = null;
        if (date != null && !date.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            try {
                parsedDate = sdf.parse(date);
            } catch (Exception e) {
                return AjaxResult.error("日期格式错误", null);
            }
        }
        String ntNumber = (String) input.get("ntNumber");
        if (ntNumber != null && !ntNumber.isEmpty()) {
            List<HashMap<String, Object>> lowers = employeeService.getAllLowers(ntNumber, parsedDate);
            if (lowers != null && lowers.size() > 0) {
                return AjaxResult.success("查询成功", lowers);
            }
            return AjaxResult.success("暂无下属", null);
        } else {
            return AjaxResult.error("nt账号不能为空", null);
        }
    }
}
