package com.bisp.asiainfo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bisp.asiainfo.entity.Notification;
import com.bisp.asiainfo.entity.NotificationComment;
import com.bisp.base.core.domain.AjaxResult;

import java.util.List;


public interface NotificationService extends IService<Notification> {

    int addNotification(Notification notification);

    List<Notification> getAllNotifications();

    List<Notification> getAllNotificationsForUser(Long userId);

    void markAsRead(Long notificationId, Long userId);

    void markAsReadBatch(java.util.List<Long> notificationIds, Long userId);

    int countUnreadForUser(Long userId);


    AjaxResult updateNotification(Notification newnotification);

    AjaxResult addComment(NotificationComment comment);


    AjaxResult getCommentsByNotificationId(int notificationId);

    AjaxResult deleteComment(Long id);
}
