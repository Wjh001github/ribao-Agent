package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.DepartmentPosition;
import com.bisp.asiainfo.entity.PostSchemeWordContent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DepartmentPositionDao extends BaseMapper<DepartmentPosition> {


    @Select("SELECT id, dept \n" +
            "FROM department_position_info;")
    List<DepartmentPosition> getAll();
    /**
     * 查询除了区域外的所有部门
     * @return
     */
    @Select("SELECT DISTINCT dept FROM department_position_info WHERE id != 1")
    List<DepartmentPosition> getAllPostPlan();

    /**
     * 查询指定 nt 对应的部门名
     */
    @Select("select dpi.* from department_position_info dpi ,employee_info ei where ei.nt_number = #{ntNumber} and ei.post_id  = dpi.id")
    DepartmentPosition getDeptName(String ntNumber);

//    通过部门统计部门的岗位数量，比如项目二部有6个岗位
    @Select("SELECT COUNT(*) FROM department_position_info WHERE post = #{deptName}")
    int countPositionsByDept(@Param("deptName") String deptName);

//    列举部门下的岗位详情(岗位名称、岗位编号、岗位工作内容)
    @Select("SELECT\n" +
            "    wc.id,\n" +
            "    wc.post,\n" +
            "    wc.scheme,\n" +
            "    wc.dept,\n" +
            "    IFNULL(wc.work_content, '无') AS work_content\n" +
            "FROM (\n" +
            "         SELECT\n" +
            "             pi.id,\n" +
            "             pi.post,\n" +
            "             pi.scheme,\n" +
            "             pi.dept,\n" +
            "             GROUP_CONCAT(plp.classify SEPARATOR ', ') AS work_content\n" +
            "         FROM (\n" +
            "                  SELECT DISTINCT post, scheme, id, dept\n" +
            "                  FROM department_position_info\n" +
            "                  WHERE post = #{deptName}\n" +
            "              ) pi\n" +
            "                  LEFT JOIN position_level_plan plp ON pi.id = plp.post_id\n" +
            "         GROUP BY pi.id,pi.post, pi.scheme, pi.dept\n" +
            "     ) wc\n" +
            "ORDER BY wc.post LIMIT #{offset}, #{limit};")
    List<PostSchemeWordContent> countPositionsByPostAndDeptWithPage(@Param("deptName") String deptName, @Param("offset") int offset, @Param("limit") int limit);


    @Select("SELECT\n" +
            "    wc.id,\n" +
            "    wc.post,\n" +
            "    wc.scheme,\n" +
            "    wc.dept,\n" +
            "    IFNULL(wc.work_content, '无') AS work_content\n" +
            "FROM (\n" +
            "         SELECT\n" +
            "             pi.id,\n" +
            "             pi.post,\n" +
            "             pi.scheme,\n" +
            "             pi.dept,\n" +
            "             GROUP_CONCAT(plp.classify SEPARATOR ', ') AS work_content\n" +
            "         FROM (\n" +
            "                  SELECT DISTINCT post, scheme, id, dept\n" +
            "                  FROM department_position_info\n" +
            "              ) pi\n" +
            "                  LEFT JOIN position_level_plan plp ON pi.id = plp.post_id\n" +
            "         GROUP BY pi.id,pi.post, pi.scheme, pi.dept\n" +
            "     ) wc\n" +
            "ORDER BY wc.post;")
    List<PostSchemeWordContent> countPositions();


    @Select("SELECT COUNT(*) FROM (\n" +
            "         SELECT\n" +
            "             pi.post,\n" +
            "             pi.scheme,\n" +
            "             GROUP_CONCAT(plp.classify SEPARATOR ', ') AS work_content\n" +
            "         FROM (\n" +
            "                  SELECT DISTINCT post, scheme, id\n" +
            "                  FROM department_position_info\n" +
            "                  WHERE post = #{deptName}\n" +
            "              ) pi\n" +
            "                  LEFT JOIN position_level_plan plp ON pi.id = plp.post_id\n" +
            "         GROUP BY pi.post, pi.scheme\n" +
            "     ) wc")
    int countPositionsByPostAndDeptTotal(@Param("deptName") String deptName);

    @Select("SELECT COUNT(*) FROM (\n" +
            "         SELECT\n" +
            "             pi.post,\n" +
            "             pi.scheme,\n" +
            "             GROUP_CONCAT(plp.classify SEPARATOR ', ') AS work_content\n" +
            "         FROM (\n" +
            "                  SELECT DISTINCT post, scheme, id\n" +
            "                  FROM department_position_info\n" +
            "              ) pi\n" +
            "                  LEFT JOIN position_level_plan plp ON pi.id = plp.post_id\n" +
            "         GROUP BY pi.post, pi.scheme\n" +
            "     ) wc")
    int countPositionsTotal();
}
