package com.bisp.cmcc.dao.master;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

@Mapper
@Component
public interface TableDao {

    @Select("select * from gen_table where table_id = #{tableId}")
    JSONObject findTableById(@Param("tableId") long tableId);
}
