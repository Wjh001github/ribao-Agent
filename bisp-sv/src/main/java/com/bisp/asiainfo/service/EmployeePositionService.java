package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.base.core.domain.AjaxResult;

import java.util.List;


public interface EmployeePositionService extends IService<EmployeePosition> {

    //    根据用户Id查询用户岗位
    EmployeePosition getEmployeePositionByUserId(Long Id);

    //    根据用户Id删除用户岗位
    Boolean deleteEmployee(Long userId);

    //根据用户id修改岗位  TODO 修改注释或者方法
    boolean updateEmployeePosition(EmployeePosition oldEmployeePosition);

//  根据ntNumber查询岗位
    String getPositionByPostId(Long postId);
    
//    通过传入的id查询岗位
    String getPostByPostId(Long postId);



}
