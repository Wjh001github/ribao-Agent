package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.DepartmentPositionDao;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.PostSchemeWordContent;
import com.bisp.asiainfo.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentPositionServiceImpl extends ServiceImpl<DepartmentPositionDao, DepartmentPosition> implements DepartmentService {


    @Autowired
    private DepartmentPositionDao departmentPositionDao;
    @Override
    public int countEmployeesByDept(String deptName) {
        return departmentPositionDao.countPositionsByDept(deptName);
    }

    @Override
    public List<PostSchemeWordContent> countEmployeesByDeptAndPostWithPage(String deptName, int page, int pageSize) {
        if (deptName != null && deptName.equals("区域")){
            return departmentPositionDao.countPositions();
        }
        int offset = Math.max((page - 1) * pageSize, 0); // 确保偏移量为非负数
        return departmentPositionDao.countPositionsByPostAndDeptWithPage(deptName, offset, pageSize);
    }

    public int countEmployeesByDeptAndPostTotal(String deptName) {
        if (deptName != null && deptName.equals("区域")){
            return departmentPositionDao.countPositionsTotal();
        }
        return departmentPositionDao.countPositionsByPostAndDeptTotal(deptName);
    }

    @Override
    public DepartmentPosition getOne(QueryWrapper<DepartmentPosition> queryWrapper) {
        return baseMapper.selectOne(queryWrapper);
    }

}
