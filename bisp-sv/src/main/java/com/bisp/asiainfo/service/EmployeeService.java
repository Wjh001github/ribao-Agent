package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.request.EmployeeRequestDto;
import com.bisp.asiainfo.entity.vo.EmployeeVO;
import com.bisp.base.core.domain.AjaxResult;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public interface EmployeeService extends IService<Employee> {

    //根据用户nt账号和密码查询用户
    Employee getEmployeeByNtAndPws(String ntNumber, String password);

    //   根据nt账号获取员工对象
    Employee getEmployeeByNt(String ntNumber);

    Employee getOne(QueryWrapper<Employee> queryWrapper);

    //更新员工信息
    Boolean updateEmployee(Employee employee);


    //更新员工信息
    AjaxResult updateEmployee(EmployeeVO employeeVO);

    //    添加员工  TODO 一般不以 Object 作为一个返回值，不规范
    AjaxResult addEmployee(EmployeeVO employeeVO);


    /**
     * 查看多级下属
     *
     * @param ntNumber
     * @param date
     * @return
     */
    List<HashMap<String, Object>> getAllLowers(String ntNumber, Date date);

    /**
     * 查看一级下属
     * @param ntNumber
     * @param date
     * @return
     */
    List<HashMap<String, Object>> getLowers(String ntNumber, Date date);

    /**
     * 查看某部门所有员工
     */
    HashMap<String,Object> getEmployeesByDeptName(EmployeeRequestDto employeeRequestDto);

    //    根据员工姓名更改岗
    Employee selectEmpByName(String name);

    //    查找在指定部门中角色是项目经理的人员
    List<Employee> getManager(String deptName);

    AjaxResult getpostByNt(String ntNumber);

    String getReviewerName(Long reviewerId);

    Map<String, Object> getReviewerNameAndDeptName(String reviewerId, String postId);


}
