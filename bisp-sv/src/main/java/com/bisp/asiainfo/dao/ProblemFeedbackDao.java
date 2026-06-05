package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.ProblemFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ProblemFeedbackDao extends BaseMapper<ProblemFeedback> {

    @Select("SELECT pf.* FROM problem_feedback pf " +
            "WHERE pf.employee_id IN (" +
            "  SELECT e.id FROM employee_info e WHERE e.reviewer_id = #{leaderId} AND e.status = 1" +
            ") ORDER BY pf.created_at DESC")
    List<ProblemFeedback> listByDirectLeader(Long leaderId);
}
