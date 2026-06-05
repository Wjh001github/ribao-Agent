package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface RoleDao extends BaseMapper<Role> {
    @Select("SELECT r.*\n" +
            "FROM employee_info e\n" +
            "JOIN employee_role er ON e.id = er.employee_id\n" +
            "JOIN role r ON er.role_id = r.id\n" +
            "WHERE e.nt_number = #{ntNumber}")
    List<Role> getRoleByNtNumber(String ntNumber);
}
