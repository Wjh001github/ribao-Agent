package com.bisp.cmcc.dao.master;


import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface RouteDao {

    @Select("select * from gen_route")
    List<JSONObject> selectList();

    @Select("select * from gen_route where name = #{name}")
    JSONObject findRouteInfoForCurrent(@Param("name") String name);
}
