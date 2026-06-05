package com.bisp.asiainfo.controller;


import com.bisp.asiainfo.entity.PostSchemeWordContent;
import com.bisp.asiainfo.entity.request.PageResult;
import com.bisp.asiainfo.service.DepartmentService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/department")
public class DepartmentController {
    @Autowired
    private DepartmentService departmentService;

    //    统计指定部门下的数量
    @PostMapping("/countEmployeesByDept")
    public AjaxResult countEmployeesByDept(@RequestBody String deptName) {
        return AjaxResult.success(departmentService.countEmployeesByDept(deptName));
    }


    //    列举部门下的岗位详情(岗位名称、岗位编号、岗位工作内容)
    @GetMapping("/countEmployeesByDeptAndPost")
    public AjaxResult countEmployeesByDeptAndPost(@RequestParam String deptName, int page, int pageSize) {
        if (deptName == null) {
            return AjaxResult.error("部门名称不能为空");
        }
        List<PostSchemeWordContent> postDetails = departmentService.countEmployeesByDeptAndPostWithPage(deptName, page, pageSize);
        int total = departmentService.countEmployeesByDeptAndPostTotal(deptName);
        return AjaxResult.success(new PageResult<>(postDetails, total));
    }



}
