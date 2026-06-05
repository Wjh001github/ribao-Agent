package com.bisp.asiainfo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bisp.asiainfo.dao.NotificationDao;
import com.bisp.asiainfo.entity.Employee;
import com.bisp.asiainfo.entity.Notification;
import com.bisp.asiainfo.entity.NotificationComment;
import com.bisp.asiainfo.service.NotificationService;
import com.bisp.asiainfo.util.UserInfo;
import com.bisp.base.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationDao, Notification> implements NotificationService {

    @Autowired
    private NotificationDao notificationDao;
    @Override
    public int addNotification(Notification notification) {
        return notificationDao.insert(notification);
    }

    @Override
    public List<Notification> getAllNotifications() {
        return notificationDao.findAllNotice();
    }

    @Override
    public List<Notification> getAllNotificationsForUser(Long userId) {
        List<Notification> list = notificationDao.findAllNotice();
        Set<Long> readIds = new HashSet<>(notificationDao.findReadNotificationIdsForUser(userId));
        for (Notification n : list) {
            n.setReadFlag(readIds.contains(n.getId()));
        }
        return list;
    }

    @Override
    public void markAsRead(Long notificationId, Long userId) {
        if (notificationId == null || userId == null) {
            return;
        }
        Long statusId = notificationDao.findReadStatusId(notificationId, userId);
        if (statusId == null) {
            notificationDao.insertReadStatus(notificationId, userId);
        } else {
            notificationDao.markReadById(statusId);
        }
    }

    @Override
    public void markAsReadBatch(List<Long> notificationIds, Long userId) {
        if (notificationIds == null || userId == null) {
            return;
        }
        for (Long nid : notificationIds) {
            markAsRead(nid, userId);
        }
    }

    @Override
    public int countUnreadForUser(Long userId) {
        int count = 0;
        for (Notification n : getAllNotificationsForUser(userId)) {
            if (!"已发布".equals(n.getStatus())) {
                continue;
            }
            if (Boolean.FALSE.equals(n.getReadFlag())) {
                count++;
            }
        }
        return count;
    }


    @Override
    public AjaxResult updateNotification(Notification newnotification) {
        Long id = newnotification.getId();
        if (newnotification != null) {
            newnotification.setId(id); // 设置通知ID
            if (notificationDao.updateNotice(newnotification)) {
                return AjaxResult.success("修改成功", newnotification);
            }
        }
        return AjaxResult.error("修改出错,请联系管理员");
    }

    @Override
    public AjaxResult addComment(NotificationComment comment) {
        //id为当前登录用户的id,从localStorage中获取
        Employee userInfo = UserInfo.getCurrentUser();
        comment.setUserId(userInfo.getId());
        String name = userInfo.getName();
        comment.setName(name);
        notificationDao.addComment(comment);

        return AjaxResult.success("评论添加成功", comment);
    }

    @Override
    public AjaxResult getCommentsByNotificationId(int notificationId) {
        List<NotificationComment> comments = notificationDao.getCommentsByNotificationId(notificationId);

        return AjaxResult.success("查询成功", comments);
    }

    @Override
    public AjaxResult deleteComment(Long id) {
        notificationDao.deleteComment(id);
        return AjaxResult.success("评论删除成功");
    }


}
