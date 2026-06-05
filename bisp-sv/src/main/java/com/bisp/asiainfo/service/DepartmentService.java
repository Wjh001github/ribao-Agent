package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.PostSchemeWordContent;

import java.util.List;

public interface DepartmentService {
    int countEmployeesByDept(String deptName);
    //    列举部门下的岗位详情(岗位名称、岗位编号、岗位工作内容)
    List<PostSchemeWordContent> countEmployeesByDeptAndPostWithPage(String deptName, int page, int pageSize);

    int countEmployeesByDeptAndPostTotal(String deptName);

    DepartmentPosition getOne(QueryWrapper<DepartmentPosition> queryWrapper);
}
