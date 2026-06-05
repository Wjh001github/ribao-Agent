package com.bisp.asiainfo.dao;

import com.ai.ipu.server.db.dao.impl.BaseDAO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.EmployeeLeave;
import com.bisp.asiainfo.entity.LapInfo;
import com.bisp.asiainfo.service.LapService;
import com.bisp.base.core.domain.AjaxResult;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LapDao extends BaseMapper<LapInfo> {


    @Insert("insert into lap_info(" +
            "name,nt_number,lap_state,action,reimbursement_content,duration," +
            "start_time,end_time,reviewer_id,post_id) " +
            "values(#{name},#{ntNumber},#{lapState}," +
            "#{action},#{reimbursementContent},#{duration},#{startTime},#{endTime}" +
            ",#{reviewerId},#{postId})")
    boolean add(LapInfo lap);




    @Delete("delete from lap_info where lap_id=#{lapId}")
    Boolean delete(int lapId);


    @Select("select * from lap_info")
    List<LapInfo> getAll();

    @Select("select * from lap_info where nt_number = #{ntNumber}")
    List<LapInfo> getByntNumber(String ntNumber);
}
