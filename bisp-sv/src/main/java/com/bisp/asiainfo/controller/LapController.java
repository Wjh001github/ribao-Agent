package com.bisp.asiainfo.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.LapInfo;
import com.bisp.asiainfo.service.EmployeeService;
import com.bisp.asiainfo.service.LapService;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

//报销单
@RestController
@RequestMapping("/Lap")
public class LapController {


    @Autowired private LapService lapService;
    @Autowired private EmployeeService employeeService;

    //查询传入ntnumber的报销单
    @GetMapping("/getntNumber")
    public AjaxResult getntNumber(@RequestParam("ntNumber") String ntNumber){
        AjaxResult ajaxResult = employeeService.getpostByNt(ntNumber);

        String department = (String) ajaxResult.get("department");
        List<LapInfo> lapInfos = lapService.getByntNumber(ntNumber);
        return AjaxResult.success(lapInfos);
    }

    @RequestMapping("/getAll")
    public AjaxResult getAll() {
        List<LapInfo> lapInfos = lapService.getAll();
        return AjaxResult.success(lapInfos);
    }



    @RequestMapping("/add")
    public AjaxResult add(@RequestBody LapInfo lap){
        lap.setStartTime(new Date());
//        Long reviewerId = lap.getReviewerId();
//        String reviewerName = employeeService.getReviewerName(reviewerId);
//        lap.setReviewerName(reviewerName);
////        Long postId = lap.getPostId();
//        AjaxResult ajaxResult = employeeService.getpostByNt(lap.getNtNumber());
//        String department = (String) ajaxResult.get("department");
//        lap.setDeptName(department);

        return AjaxResult.success(lapService.add(lap));
    }


    @PostMapping("/delete/{lapId}")
    public AjaxResult delete(@PathVariable int lapId){
        return AjaxResult.success(lapService.delete(lapId));
    }

    @RequestMapping("/update")
    public AjaxResult update(@RequestBody LapInfo lap){

        return AjaxResult.success(lapService.update(lap));
    }

    @RequestMapping("/get")
    public AjaxResult get(String ntNumber){
        return AjaxResult.success(lapService.get(ntNumber));
    }



    @RequestMapping("/getReviewerNameAndDeptName")
    public AjaxResult getAllWithReviewerName() {
        List<LapInfo> lapInfos = lapService.getAllWithReviewerName();
        return AjaxResult.success(lapInfos);
    }


}
