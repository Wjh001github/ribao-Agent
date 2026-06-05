package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.RoleDao;
import com.bisp.asiainfo.entity.Role;
import com.bisp.asiainfo.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleDao,Role> implements RoleService {
    @Autowired
    private RoleDao roleDao;
    @Override
    public List<Role> getRoleByNtNumber(String ntNumber) {
        return roleDao.getRoleByNtNumber(ntNumber);
    }
}
