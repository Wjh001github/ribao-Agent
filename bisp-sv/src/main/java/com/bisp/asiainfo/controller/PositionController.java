package com.bisp.asiainfo.controller;


import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.service.EmployeePositionService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("position")
public class PositionController {

    @Autowired
    private EmployeePositionService employeePositionService;
    @Autowired
    private EmployeeService employeeService;

    //    根据ntNumber查询部门
    @GetMapping("/getPositionByNtNumber")

    public AjaxResult getPositionByName(@RequestParam String ntNumber) {
        Employee employee = employeeService.getEmployeeByNt(ntNumber);
        EmployeePosition employeePosition = employeePositionService.getEmployeePositionByUserId(employee.getId());
        Long postId = employeePosition.getPostId();
        return AjaxResult.success("查询成功", employeePositionService.getPositionByPostId(postId));
    }

    //根据用户id修改岗位(传入用户的userid)
    //TODO修改菜单权限
    @PostMapping("/changePositionById")

    public AjaxResult updatePositionById(@RequestBody EmployeePosition employeePosition) {
        Employee employee = employeeService.getById(employeePosition.getUserId());
        employee.setPostId(employeePosition.getPostId());
        EmployeePosition oldEmployeePosition = employeePositionService.getEmployeePositionByUserId(employeePosition.getUserId());
        oldEmployeePosition.setPostId(employeePosition.getPostId());
        synchronized (this){

        }
        if (employeeService.updateEmployee(employee)){
            if (employeePositionService.updateEmployeePosition(oldEmployeePosition)) {
                return AjaxResult.success("修改成功", employeePosition);
            } else {
                return AjaxResult.error("修改失败", null);
            }
        }
        return AjaxResult.error("修改失败", null);
    }

}
