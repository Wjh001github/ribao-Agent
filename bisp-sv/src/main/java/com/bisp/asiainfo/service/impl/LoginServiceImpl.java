package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bisp.asiainfo.dao.DepartmentPositionDao;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.Role;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.service.LoginService;
import com.bisp.asiainfo.service.PositionPlansService;
import com.bisp.asiainfo.service.RoleService;
import com.bisp.asiainfo.util.PasswordUtils;
import com.bisp.asiainfo.util.TokenUtils;
import com.bisp.base.core.domain.AjaxResult;
import com.bisp.base.utils.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
public class LoginServiceImpl implements LoginService {

	private static final Logger logger = LoggerFactory.getLogger(LoginServiceImpl.class);

	@Autowired
	EmployeeService employeeService;
	@Autowired
	DepartmentPositionDao departmentPositionDao;
	@Autowired
	PositionPlansService positionPlansService;
	@Autowired
	EmployeeDao employeeDao;
	@Autowired
	private RoleService roleService;

	@Override
	public AjaxResult login(String ntNumber, String pwd) {
		String password = PasswordUtils.md5Encrypt(pwd);
		if (StringUtil.isEmpty(ntNumber) && StringUtil.isEmpty(password)) {
			return AjaxResult.error("用户名和密码不能为空",null);
		}
		List<Employee> employees = employeeDao.selectList(
				new QueryWrapper<Employee>().eq("nt_number", ntNumber).eq("status",1));
		if (employees == null || employees.size() == 0){
			return AjaxResult.error("账号不存在",null);
		}
		Employee employee = employeeService.getEmployeeByNtAndPws(ntNumber, password);
		if (employee != null){
			String jobMD5 = PasswordUtils.md5Encrypt(employee.getJobNumber());
			if (jobMD5.equals(employee.getPwd())){
				return AjaxResult.success("初次登录", ntNumber);
			}else {
//			if (employee.getJobNumber().equals(employee.getPwd())){
//				return AjaxResult.success("初次登录", ntNumber);
//			}else {
				HashMap<String,Object> returnMap = new HashMap<>();
				// 获取 token
				returnMap.put("token", TokenUtils.generateToken(ntNumber));
				// 返回一级下属标识
				List<Employee> lowers = employeeDao.selectList(new QueryWrapper<Employee>().eq("reviewer_id", employee.getId()));
				returnMap.put("hasunderling", lowers.size() > 0 ? 1 : 0);
				List<Role> roleList = roleService.getRoleByNtNumber(ntNumber);
				Boolean hasUnderLower = false;
				boolean sysAdmin = false;
                for (Role role : roleList){
					String roleName = role.getName();
                    if (roleName.equals("部门经理") || roleName.equals("区域经理")){
                        hasUnderLower = true;
					}
					if ("系统管理员".equals(roleName) || "区域经理".equals(roleName)) {
						sysAdmin = true;
					}
				}
                if (hasUnderLower){
                    returnMap.put("hasUnderLower", 1);
                }else {
                    returnMap.put("hasUnderLower", 0);
                }
				ArrayList<String> routeRoles = new ArrayList<>();
				if (sysAdmin) {
					routeRoles.add("admin");
				}
				routeRoles.add("common");
				returnMap.put("routeRoles", routeRoles);
				DepartmentPosition position = departmentPositionDao.selectOne(new QueryWrapper<DepartmentPosition>().eq("id", employee.getPostId()));
				// department_position_info：post=部门名，dept=岗位名（历史字段命名）
				returnMap.put("dept", position != null ? position.getPost() : "");
				returnMap.put("position", position != null ? position.getDept() : "");
				// 返回名称
				returnMap.put("name", employee.getName());
				return AjaxResult.success("登录成功",returnMap);
			}
		}else {
			return AjaxResult.error("密码错误",null);
		}
	}

//	public static String fuzzifyName(String name) {
//		if (name.length() <= 2) {
//			return "*" + name.substring(1);
//		} else {
//			StringBuilder sb = new StringBuilder();
//			sb.append(name.charAt(0));
//			for (int i = 1; i < name.length() - 1; i++) {
//				sb.append("*");
//			}
//			sb.append(name.charAt(name.length() - 1));
//			return sb.toString();
//		}
//	}

	@Override
	public AjaxResult updatePassword(String ntNumber, String pwd) {
		Employee employee = employeeService.getEmployeeByNt(ntNumber);
		if (employee != null){
			employee.setPwd(pwd);
			Boolean aBoolean = employeeService.updateEmployee(employee);
			if (aBoolean) {
				return AjaxResult.success("修改成功",null);
			}else {
				return AjaxResult.error("修改失败",null);
			}
		}else {
			return AjaxResult.error("查询用户失败",null);
		}
	}

	public AjaxResult updatePassword(String ntNumber,String oldPassword, String newPassword) {
		if (StringUtil.isEmpty(ntNumber) && StringUtil.isEmpty(oldPassword) && StringUtil.isEmpty(newPassword)) {
			return AjaxResult.error("用户名和密码不能为空",null);
		}
		if (newPassword.length() < 6){
			return AjaxResult.error("新密码必须大于六位",null);
		}
		List<Employee> employees = employeeDao.selectList(new QueryWrapper<Employee>().eq("nt_number", ntNumber));
		if (employees == null || employees.size() == 0){
			return AjaxResult.error("账号不存在",null);
		}
		String oldPasswordMD5 = PasswordUtils.md5Encrypt(oldPassword);
		String newPasswordMD5 = PasswordUtils.md5Encrypt(newPassword);
		Employee employee = employeeService.getEmployeeByNtAndPws(ntNumber, oldPasswordMD5);
		if (oldPasswordMD5.equals(newPasswordMD5)){
			return AjaxResult.error("新密码不能与旧密码相同",null);
		}
		if (employee != null){
			if (PasswordUtils.md5Encrypt(employee.getJobNumber()).equals(newPasswordMD5)){
				return AjaxResult.error("新密码不能与初始密码相同",null);
			}
			employee.setPwd(newPasswordMD5);
			Boolean aBoolean = employeeService.updateEmployee(employee);
			if (aBoolean) {
				return AjaxResult.success("修改成功",null);
			}else {
				return AjaxResult.error("修改失败",null);
			}
		}else {
			return AjaxResult.error("密码错误",null);
		}
	}
}
