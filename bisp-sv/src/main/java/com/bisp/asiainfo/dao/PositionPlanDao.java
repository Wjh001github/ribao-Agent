package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.PositionPlan;
import com.bisp.asiainfo.entity.vo.PositionPlanVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.HashMap;
import java.util.List;

@Mapper
public interface PositionPlanDao extends BaseMapper<PositionPlan> {

    @Select("SELECT \n" +
            "    a.id,\n" +
            "    a.classify,\n" +
            "    b.sub_count,\n" +
            "    a.sort \n" +
            "FROM \n" +
            "    position_level_plan a\n" +
            "LEFT JOIN \n" +
            "    user_habit b ON a.classify = b.content AND b.user_id = #{userId}\n" +
            "WHERE \n" +
            "    a.post_id = #{positionId}\n" +
            "ORDER BY \n" +
            "    CASE \n" +
            "        WHEN b.sub_count IS NOT NULL THEN b.sub_count\n" +
            "        ELSE 0\n" +
            "    END DESC,\n" +
            "    a.sort ASC;")
    List<PositionPlanVO> getPostPlanAndHabitsByPostId(Long positionId,Long userId);
}
