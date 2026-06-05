package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.dao.DepartmentPositionDao;
import com.bisp.asiainfo.dao.EmployeePositionDao;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.service.EmployeePositionService;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/employeePosition")
public class EmployeePositionController {

    @Autowired
    private EmployeePositionService employeePositionService;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeePositionDao employeePositionDao;

    @Autowired
    private DepartmentPositionDao departmentPositionDao;
    //查询岗位部门id
    @GetMapping("getAll")
    public AjaxResult getAll() {
        return AjaxResult.success(departmentPositionDao.getAll());
    }
    //    通过传入的id查询岗位
    @GetMapping("/findPositionByUserId")
    public AjaxResult getEmployeePositionByUserId(@RequestParam Long id) {
        if (employeePositionService.getEmployeePositionByUserId(id) == null) {
            return AjaxResult.error("该员工不存在", null);
        }
        Long postId = employeePositionService.getEmployeePositionByUserId(id).getPostId();
        return AjaxResult.success(employeePositionService.getPostByPostId(postId));
    }

    // 根据员工姓名更改岗位
    @PostMapping("/updateByUserName")
    public AjaxResult updateEmployee(@RequestBody Employee employee) {
        String name = employee.getName();
        Long postId = employee.getPostId();
        Employee emp = employeeService.selectEmpByName(name);
        emp.setPostId(postId);
        if (employeeService.updateEmployee(emp)) {
            String PostName = employeePositionDao.getPostByPostId(postId);
            return AjaxResult.success("修改岗位成功！", PostName);
        }
        return AjaxResult.error("修改岗位失败！");
    }
}
