package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.config.AssistantAuth;
import com.bisp.asiainfo.dao.EmployeeDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.service.BusinessTripService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/assistant/businessTrip")
public class AssistantBusinessTripController {

    @Autowired
    private BusinessTripService businessTripService;
    @Autowired
    private EmployeeDao employeeDao;

    @Value("${ribao.assistant.api-key:ribao-assistant-local-key}")
    private String assistantApiKey;

    @PostMapping("/preview")
    public AjaxResult preview(@RequestBody HashMap<String, Object> input) {
        return businessTripService.preview(input);
    }

    @PostMapping("/execute")
    public AjaxResult execute(@RequestBody HashMap<String, Object> input,
                              @RequestHeader(value = "X-Session-Id", required = false) String sessionId) {
        return businessTripService.execute(input, sessionId);
    }

    @PostMapping("/executeByAssistant")
    public AjaxResult executeByAssistant(
            @RequestHeader(value = "X-Ribao-Assistant-Key", required = false) String key,
            @RequestBody HashMap<String, Object> input) {
        if (!AssistantAuth.isValidKey(assistantApiKey, key)) {
            return AjaxResult.error("助手密钥无效", null);
        }
        String nt = resolvePlanNt(input);
        if (nt.isEmpty()) {
            return AjaxResult.error("plan.ntNumber 不能为空", null);
        }
        List<Employee> emps = employeeDao.selectByNt(nt);
        if (emps == null || emps.isEmpty()) {
            return AjaxResult.error("用户不存在: " + nt, null);
        }
        input.put("confirmed", true);
        String sessionId = input.get("sessionId") != null ? input.get("sessionId").toString() : null;
        try {
            UserInfo.setCurrentUser(emps.get(0));
            return businessTripService.execute(input, sessionId);
        } finally {
            UserInfo.clearCurrentUser();
        }
    }

    @GetMapping("/instance/{id}")
    public AjaxResult getInstance(@PathVariable Long id) {
        return businessTripService.getInstance(id);
    }

    @SuppressWarnings("unchecked")
    private static String resolvePlanNt(Map<String, Object> input) {
        Object plan = input.get("plan");
        if (plan instanceof Map) {
            Object nt = ((Map<String, Object>) plan).get("ntNumber");
            if (nt != null && !nt.toString().trim().isEmpty()) {
                return nt.toString().trim();
            }
        }
        Object nt = input.get("ntNumber");
        return nt != null ? nt.toString().trim() : "";
    }
}
