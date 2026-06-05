package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {
    List<Role> getRoleByNtNumber(String ntNumber);
}
