package com.bisp.asiainfo.controller;


import com.bisp.asiainfo.entity.Role;
import com.bisp.asiainfo.service.RoleService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "Role")
public class RoleController {
    @Autowired
    private RoleService roleService;

    //仅能查询在角色表中的用户角色信息
    @GetMapping("/getRoleByNtNumber")
    public AjaxResult getRoleByNtNumber(@RequestParam String ntNumber) {
        List<Role> roleByNtNumber = roleService.getRoleByNtNumber(ntNumber);
        if (roleByNtNumber.isEmpty()) {
            return AjaxResult.error(204,"NT账号不正确或不存在");
        }
        return AjaxResult.success("操作成功", roleByNtNumber);
    }
}
