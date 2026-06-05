package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.config.AssistantAuth;
import com.bisp.asiainfo.entity.Notification;
import com.bisp.asiainfo.service.impl.NotificationServiceImpl;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
public class AssistantNoticeController {

    @Value("${ribao.assistant.api-key:ribao-assistant-local-key}")
    private String assistantApiKey;

    @Autowired
    private NotificationServiceImpl notificationService;

    @PostMapping("/publishByAssistant")
    public AjaxResult publishByAssistant(
            @RequestHeader(value = "X-Ribao-Assistant-Key", required = false) String key,
            @RequestBody HashMap<String, Object> input) {
        if (!AssistantAuth.isValidKey(assistantApiKey, key)) {
            return AjaxResult.error("助手密钥无效", null);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> draft = input.get("draft") instanceof Map
                ? (Map<String, Object>) input.get("draft")
                : input;
        String title = str(draft.get("title"));
        String content = str(draft.get("content"));
        if (title.isEmpty() || content.isEmpty()) {
            return AjaxResult.error("标题和内容不能为空", null);
        }
        Notification n = new Notification();
        n.setTitle(title);
        n.setContent(content);
        n.setCategory(strOr(draft.get("category"), "系统公告"));
        n.setStatus(strOr(draft.get("status"), "已发布"));
        n.setPublisher(str(draft.get("publisher")));
        n.setPublishingUnit(str(draft.get("publishingUnit")));
        n.setExternalLink(str(draft.get("externalLink")));
        n.setPublishTime(new Date());
        n.setReadCount(0);
        int id = notificationService.addNotification(n);
        HashMap<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("title", n.getTitle());
        return AjaxResult.success("通告已发布", result);
    }

    private static String str(Object o) {
        return o == null ? "" : o.toString().trim();
    }

    private static String strOr(Object o, String def) {
        String s = str(o);
        return s.isEmpty() ? def : s;
    }
}
