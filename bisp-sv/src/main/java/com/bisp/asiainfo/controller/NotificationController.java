package com.bisp.asiainfo.controller;

import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.Notification;
import com.bisp.asiainfo.entity.NotificationComment;
import com.bisp.asiainfo.service.impl.NotificationServiceImpl;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationServiceImpl notificationService;

   //添加公告
    @PostMapping("/addNotice")
    public AjaxResult addNotice(@RequestBody Notification notification) {
        if (notification != null) {
            return AjaxResult.success("添加成功", notificationService.addNotification(notification));
        }
        return AjaxResult.error("添加失败", null);
    }

    //查看所有公告
    @GetMapping("/getAllNotifications")
    public AjaxResult getAllNotifications() {
        Employee user = UserInfo.getCurrentUser();
        if (user == null || user.getId() == null) {
            return AjaxResult.success("查询成功", notificationService.getAllNotifications());
        }
        List<Notification> list = notificationService.getAllNotificationsForUser(user.getId());
        int unread = notificationService.countUnreadForUser(user.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("unreadCount", unread);
        return AjaxResult.success("查询成功", data);
    }

    @PostMapping("/markAsRead")
    public AjaxResult markAsRead(@RequestBody HashMap<String, Object> body) {
        Employee user = UserInfo.getCurrentUser();
        if (user == null || user.getId() == null) {
            return AjaxResult.error("未登录", null);
        }
        Object idsObj = body.get("ids");
        if (idsObj instanceof List) {
            List<?> raw = (List<?>) idsObj;
            List<Long> ids = raw.stream()
                    .map(o -> Long.valueOf(o.toString()))
                    .collect(Collectors.toList());
            notificationService.markAsReadBatch(ids, user.getId());
        } else if (body.get("id") != null) {
            notificationService.markAsRead(Long.valueOf(body.get("id").toString()), user.getId());
        } else {
            return AjaxResult.error("缺少 id 或 ids", null);
        }
        int unread = notificationService.countUnreadForUser(user.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", unread);
        return AjaxResult.success("已标记已读", data);
    }

    //修改公告
// NotificationController.java
    @PostMapping("/updateNotice")
    public AjaxResult updateNotice(@RequestBody Notification newnotification) {
        if (newnotification != null) {
            return notificationService.updateNotification(newnotification);
        }
        return AjaxResult.error("修改失败", null);
    }


    //删除公告
    @PostMapping("/deleteNotice/{id}")
    public AjaxResult deleteNotice(@PathVariable Long id) {
        if (id != null) {
            return AjaxResult.success("删除成功", notificationService.removeById(id));
        }
        return AjaxResult.error("删除失败", null);
    }

    // 添加评论
    @PostMapping("/addComment")
    public AjaxResult addComment(@RequestBody NotificationComment comment) {
        if (comment != null) {
            return notificationService.addComment(comment);
        }
        return AjaxResult.error("添加评论失败", null);
    }

    // 获取公告的评论
    @PostMapping("/getCommentsByNotificationId/{id}")
    public AjaxResult getCommentsByNotificationId(@PathVariable int id) {

        return notificationService.getCommentsByNotificationId(id);
    }

    // 删除评论
    @PostMapping("/deleteComment/{id}")
    public AjaxResult deleteComment(@PathVariable Long id) {
        return notificationService.deleteComment(id);
    }
}

