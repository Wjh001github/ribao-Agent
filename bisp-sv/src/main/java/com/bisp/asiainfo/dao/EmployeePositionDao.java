package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.EmployeePosition;
import com.bisp.base.core.domain.AjaxResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EmployeePositionDao extends BaseMapper<EmployeePosition> {

    @Select("SELECT dept FROM department_position_info WHERE id = #{postId}")
    String getPositionByPostId(Long postId);

    @Select("SELECT post from  department_position_info where id = #{postId}")
    String getPostByPostId(Long postId);


}
