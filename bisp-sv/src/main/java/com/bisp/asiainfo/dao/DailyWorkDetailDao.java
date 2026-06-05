package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.DailyWorkDetail;
import com.bisp.asiainfo.entity.vo.DeptDailyReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DailyWorkDetailDao extends BaseMapper<DailyWorkDetail> {
    void batchInsert(List<DailyWorkDetail> dailyWorkDetails);

    List<DeptDailyReportVO> queryReport(@Param("jobDescribe") String jobDescribe,
                                        @Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate,
                                        @Param("ntNumbers") List<String> ntNumbers,
                                        @Param("pageSize") Integer pageSize,
                                        @Param("offset") Integer offset);


    Integer queryReportTotal(@Param("jobDescribe") String jobDescribe,
                             @Param("startDate") LocalDate startDate,
                             @Param("endDate") LocalDate endDate,
                             @Param("ntNumbers") List<String> ntNumbers);

    @Select("SELECT dwd.job_describe\n" +
            "FROM daily_work_detail dwd\n" +
            "         JOIN daily_work_report dwr ON dwd.job_id = dwr.id\n" +
            "WHERE dwr.nt_number = #{ntNumber}'\n" +
            "  AND dwr.job_date = '#{data};")
    String queryReport(String ntNumber, String date);
}
