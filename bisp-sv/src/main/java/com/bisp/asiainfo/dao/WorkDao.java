//package com.bisp.asiainfo.dao;
//
//import com.baomidou.mybatisplus.core.mapper.BaseMapper;
//import com.bisp.asiainfo.entity.WorkOrder;
//import com.bisp.base.core.domain.AjaxResult;
//import org.apache.ibatis.annotations.Insert;
//import org.apache.ibatis.annotations.Param;
//import org.apache.ibatis.annotations.Select;
//import org.apache.ibatis.annotations.Update;
//
//public interface WorkDao extends BaseMapper<WorkOrder> {
//    @Insert("INSERT INTO work_table(ouid, wo_code, wo_desc, wo_eng, wo_state, wo_createtime, wo_endtime, wo_user, created_at, updated_at) VALUES(#{ouid}, #{woCode}, #{woDesc}, #{woEng}, #{woState}, #{woCreatetime}, #{woEndtime}, #{woUser}, #{createdAt}, #{updatedAt})")
//    AjaxResult createTable(WorkOrder work);
//
//    @Update("UPDATE work_table SET wo_state = '2', wo_eng = #{engName}, wo_endtime = NOW() " +
//            "WHERE ouid = #{ouid}")
//    AjaxResult dispatchWorkOrder(String engName,Long ouid);
//
////    @Update("UPDATE work_table SET status = 'SUSPENDED', suspend_time = NOW() WHERE order_no = #{orderNo}")
////    AjaxResult suspendWorkOrder(WorkOrder workOrder);
//
//    @Update("update work_table set wo_code = 6,wo_endtime=NOW() where ouid = ouid")
//    AjaxResult endWorkOrder(@Param("id") Long oudId);
//
//
//}
