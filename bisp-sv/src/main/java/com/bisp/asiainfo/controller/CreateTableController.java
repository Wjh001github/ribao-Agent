//package com.bisp.asiainfo.controller;
//
//
//import com.bisp.asiainfo.entity.WorkOrder;
//import com.bisp.asiainfo.service.WorkService;
//import com.bisp.base.core.domain.AjaxResult;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.bind.annotation.*;
//
//import java.time.LocalDateTime;
//
//@RestController
//@RequestMapping("/worktable")
//public class CreateTableController {
//    @Autowired
//    private WorkService workService;
//   //创建工单功能
//    @Transactional
//    @GetMapping("/createTable")
//    public AjaxResult createTable(@RequestBody WorkOrder workOrder) {
//        WorkOrder work = new WorkOrder();
//        work.setWoCreatetime(workOrder.getWoCreatetime());
//       //设置创建时间为当前时间
//        work.setWoUser(workOrder.getWoUser());
//        work.setWoCreatetime(LocalDateTime.now());
//        String createName = workOrder.getWoUser();
//        work.setWoEng(createName);
//        work.setWoState(1);
//        work.setWoDesc(workOrder.getWoDesc());
//
//    	return workService.createTable(work);
//    }
//    //工单派工功能
//    @PostMapping("/Dispatch")
//    public AjaxResult assignWorkOrder(@RequestBody WorkOrder workOrder) {
//    	return workService.DispatchWorkOrder(workOrder);
//    }
//    //设置工单状态为挂起状态
//    @PostMapping("/Suspend")
//    public AjaxResult resumeWorkOrder(@RequestBody WorkOrder workOrder){
//        return workService.SuspendWorkOrder(workOrder);
//    }
//    //工单结束,设置工单结束时间为当前时间,并修改工单状态为结束状态
//    @PostMapping("/End")
//    public AjaxResult endWorkOrder(@RequestParam Long id){
//        return workService.EndWorkOrder(id);
//    }
//
//
//}
