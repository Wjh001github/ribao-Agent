package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.BusinessTripDirective;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BusinessTripDirectiveDao extends BaseMapper<BusinessTripDirective> {

    @Select("SELECT * FROM business_trip_directive " +
            "WHERE status = 'ACTIVE' " +
            "AND (expire_at IS NULL OR expire_at > NOW()) " +
            "AND FIND_IN_SET(#{ntNumber}, target_nt_numbers) " +
            "ORDER BY created_at DESC")
    List<BusinessTripDirective> findActiveForNt(@Param("ntNumber") String ntNumber);
}
