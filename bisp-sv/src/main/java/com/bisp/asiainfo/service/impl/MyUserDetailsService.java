package com.bisp.asiainfo.service.impl;

import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.Role;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.service.RoleService;
import com.bisp.asiainfo.util.UserInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private RoleService roleService;

    @Override
    public UserDetails loadUserByUsername(String ntNumber) throws UsernameNotFoundException {
//        Employee emp = employeeService.getEmployeeByNt(ntNumber);
//        if (emp == null) {
//            throw new UsernameNotFoundException("User not found");
//        }
        Employee emp = UserInfo.getCurrentUser();
        if (!Objects.equals(emp.getNtNumber(), ntNumber)){
            throw new UsernameNotFoundException("User not found");
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        // 添加用户角色
        List<Role> roleByNtNumber = roleService.getRoleByNtNumber(ntNumber);
        for (Role role : roleByNtNumber) {
            authorities.add(new SimpleGrantedAuthority(role.getDepartment()+role.getName()));
        }

        return new org.springframework.security.core.userdetails.User(emp.getNtNumber(), emp.getPwd(), authorities);
    }
}
