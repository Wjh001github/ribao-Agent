//package com.bisp.asiainfo.service.impl;
//
//import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
//import com.bisp.asiainfo.dao.WorkDao;
//import com.bisp.asiainfo.entity.WorkOrder;
//import com.bisp.asiainfo.service.WorkService;
//import com.bisp.base.core.domain.AjaxResult;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//
//@Service
//public class WorkServiceImpl extends ServiceImpl<WorkDao, WorkOrder> implements WorkService {
//    @Autowired
//    private WorkDao workDao;
//    @Override
//    public AjaxResult createTable(WorkOrder work) {
//        return workDao.createTable(work);
//    }
//
//    @Override
//    public AjaxResult DispatchWorkOrder(WorkOrder workOrder) {
//        workOrder.setWoState(2);
//        workOrder.setWoEng(workOrder.getWoUser());
//        String engName = workOrder.getWoEng();
//        Long ouid = workOrder.getOuid();
//        return workDao.dispatchWorkOrder(engName, ouid);
//    }
//
////    @Override
////    public AjaxResult SuspendWorkOrder(WorkOrder workOrder) {
////        return workDao.suspendWorkOrder(workOrder);
////    }
//
//    @Override
//    public AjaxResult EndWorkOrder(Long id) {
//        return workDao.endWorkOrder(id);
//    }
//
//
//}
