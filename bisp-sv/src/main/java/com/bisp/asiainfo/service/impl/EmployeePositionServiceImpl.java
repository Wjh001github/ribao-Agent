package com.bisp.asiainfo.service.impl;

import afu.org.checkerframework.checker.units.qual.A;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.EmployeePositionDao;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.asiainfo.service.EmployeePositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeePositionServiceImpl extends ServiceImpl<EmployeePositionDao, EmployeePosition> implements EmployeePositionService {

    @Autowired
    private EmployeePositionDao employeePositionDao;



    @Override
    public EmployeePosition getEmployeePositionByUserId(Long id) {
        return employeePositionDao.selectOne(new QueryWrapper<EmployeePosition>().eq("user_id", id));
    }


    @Override
    public Boolean deleteEmployee(Long userId) {
        return employeePositionDao.delete(new QueryWrapper<EmployeePosition>().eq("user_id", userId)) > 0;
    }

    @Override
    public boolean updateEmployeePosition(EmployeePosition oldEmployeePosition) {
        //TODO 如果传入的是userId，应该根据userId修改，而不是根据id修改
        if (oldEmployeePosition.getId() == null){
            int update = employeePositionDao.update(oldEmployeePosition,
                    new LambdaQueryWrapper<EmployeePosition>().eq(EmployeePosition::getUserId, oldEmployeePosition.getUserId()));
            return update > 0;
        }else {
            // TODO 这个方法还是根据 id修改，
            return employeePositionDao.updateById(oldEmployeePosition) > 0;
        }
    }

    @Override
    public String getPositionByPostId(Long postId) {
        return employeePositionDao.getPositionByPostId(postId);
    }

    @Override
    public String getPostByPostId(Long postId) {
        return employeePositionDao.getPostByPostId(postId);
    }




}


