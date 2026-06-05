package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.ProblemFeedback;
import com.bisp.asiainfo.service.ProblemFeedbackService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/problemFeedback")
public class ProblemFeedbackController {

    @Autowired
    private ProblemFeedbackService problemFeedbackService;

    @GetMapping("/canAccess")
    public AjaxResult canAccess() {
        Employee current = UserInfo.getCurrentUser();
        boolean ok = problemFeedbackService.canAccessSupervisorView(current.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("canAccess", ok);
        data.put("isSupervisor", ok);
        return AjaxResult.success(data);
    }

    @GetMapping("/list")
    public AjaxResult list() {
        Employee current = UserInfo.getCurrentUser();
        if (!problemFeedbackService.canAccessSupervisorView(current.getId())) {
            return AjaxResult.error("仅上级可查看问题反馈，普通员工请联系直属领导", null);
        }
        return AjaxResult.success(problemFeedbackService.listVisible(current.getId()));
    }

    @PostMapping("/submit")
    public AjaxResult submit(@RequestBody ProblemFeedback feedback) {
        Employee current = UserInfo.getCurrentUser();
        return problemFeedbackService.submit(feedback, current.getId());
    }

    @PostMapping("/handle/{id}")
    public AjaxResult handle(@PathVariable Long id, @RequestParam(required = false) String comment) {
        Employee current = UserInfo.getCurrentUser();
        return problemFeedbackService.markHandled(id, current.getId(), comment);
    }
}
