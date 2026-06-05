package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.entity.vo.EmployeeShowVo;
import com.bisp.base.core.domain.AjaxResult;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface EmployeeDao extends BaseMapper<Employee> {


	List<Employee> getEmpByDeptAndDate(String deptName, Date date);
	List<Employee> getEmpByDate(Date date);

	@Select("SELECT * FROM employee_info WHERE nt_number = #{ntNumber}")
	List<Employee> selectByNt(String ntNumber);

	@Select("SELECT *\n" +
			"FROM employee_info e\n" +
			"JOIN department_position_info dp ON e.post_id = dp.id\n" +
			"WHERE dp.post = #{deptName} and e.status = 1")
	List<Employee> getEmployeesByDeptName(String deptName);


	@Select("SELECT \n" +
			"    e.*,\n" +
			"    d.*,\n" +
			"    r.name AS reviewer_name,\n" +
			"    r.nt_number AS reviewer_nt_number,\n" +
			"    r.job_number AS reviewer_job_number\n" +
			"FROM \n" +
			"    employee_info e\n" +
			"INNER JOIN \n" +
			"    department_position_info d ON e.post_id = d.id\n" +
			"LEFT JOIN \n" +
			"    employee_info r ON e.reviewer_id = r.id\n" +
			"WHERE \n" +
			"    and e.status = 1")
	List<EmployeeShowVo> getAllEmployee();

	@Select("SELECT \n" +
			"    e.id, \n" +
			"    e.name, \n" +
			"    e.job_number, \n" +
			"    e.nt_number, \n" +
			"    e.post_id, \n" +
			"    e.status, \n" +
			"    d.post AS dept_name, \n" +
			"    d.dept AS post_name, \n" +
			"    d.scheme, \n" +
			"    l.efficiency_level, \n" +
			"    r.name AS reviewer_name,\n" +
			"    GROUP_CONCAT(DISTINCT p.classify) AS classifies\n" +
			"FROM \n" +
			"    employee_info e\n" +
			"JOIN \n" +
			"    department_position_info d ON e.post_id = d.id\n" +
			"JOIN \n" +
			"    employee_position_level_plan l ON l.user_id = e.id \n" +
			"JOIN \n" +
			"    position_level_plan p ON p.post_id = e.post_id \n" +
			"LEFT JOIN \n" +
			"    employee_info r ON e.reviewer_id = r.id\n" +
			"WHERE \n" +
			"    d.post = #{deptName} \n" +
			"    AND e.status != 0\n" +
			"GROUP BY \n" +
			"    e.id, d.id, l.id, r.id")
	List<EmployeeShowVo> getEmployeesByDept(String deptName);

	@Insert("UPDATE employee_position_level_plan SET efficiency_level = #{efficiencyLevel} WHERE id = #{id}")
	EmployeePosition setEfficiencyLevel(Double efficiencyLevel, Long id);

    @Select("select * from  employee_info where name = #{name}")
    Employee selectByName(String name);

	@Select("SELECT DISTINCT ei.*\n" +
			"FROM employee_info ei\n" +
			"         JOIN employee_role er ON ei.id = er.employee_id\n" +
			"         JOIN role r ON er.role_id = r.id\n" +
			"         LEFT JOIN department_position_info dp ON ei.post_id = dp.id\n" +
			"WHERE ei.status = 1\n" +
			"  AND r.name IN ('项目经理', '部门经理')\n" +
			"  AND (r.department = #{deptName} OR dp.post = #{deptName})")
	List<Employee> getManager(String deptName);

	@Select("SELECT\n" +
			"    d.dept AS department,\n" +
			"    d.post AS position\n" +
			"FROM\n" +
			"    employee_info e\n" +
			"        JOIN\n" +
			"    department_position_info d ON e.post_id = d.id\n" +
			"WHERE\n" +
			"        e.nt_number = #{ntNumber}")
	AjaxResult getpostByNt(String ntNumber);

	@Select("SELECT\n" +
			"    id AS reviewer_id,\n" +
			"    name AS reviewer_name,\n" +
			"    job_number,\n" +
			"    nt_number,\n" +
			"    phone,\n" +
			"    post_id,\n" +
			"    reviewer_id AS reviewer_of_reviewer_id,\n" +
			"    pwd,\n" +
			"    status\n" +
			"FROM\n" +
			"    employee_info\n" +
			"WHERE\n" +
			"        id = (SELECT reviewer_id FROM employee_info WHERE id = #{reviewerId});\n")
	String getReviewerName(Long reviewerId);

	@Select("SELECT\n" +
			"    (SELECT name FROM employee_info WHERE id = #{reviewerId} AND status = 1) AS reviewer_name,\n" +
			"    (SELECT dept FROM department_position_info WHERE id = #{postId}) AS department_name")
	Map<String, Object> getReviewerNameAndDeptName(String reviewerId, String postId);


}
