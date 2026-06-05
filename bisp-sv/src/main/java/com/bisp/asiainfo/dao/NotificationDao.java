package com.bisp.asiainfo.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bisp.asiainfo.entity.Notification;
import com.bisp.asiainfo.entity.NotificationComment;
import org.apache.ibatis.annotations.*;

import java.util.List;


@Mapper
public interface NotificationDao extends BaseMapper<Notification> {

    //添加通知
    @Insert("INSERT INTO notifications (title, content, publisher, publish_time,publishing_unit, status, external_link, category) VALUES (#{title}, #{content}, #{publisher}, #{publishingUnit}, #{publishTime}, #{readCount}, #{status}, #{externalLink}, #{category})")
    Notification addNotice(Notification notification);
    //查询通知
    @Select("select id, title, content, publisher, publishing_unit, publish_time, read_count, status, external_link, category from notifications")
    List<Notification> findAllNotice();

    /** 当前用户已标记为已读的通告 id */
    @Select("SELECT notification_id FROM notification_read_status WHERE user_id = #{userId} AND is_read = 1")
    List<Long> findReadNotificationIdsForUser(@Param("userId") Long userId);

    @Select("SELECT id FROM notification_read_status WHERE notification_id = #{notificationId} AND user_id = #{userId} LIMIT 1")
    Long findReadStatusId(@Param("notificationId") Long notificationId, @Param("userId") Long userId);

    @Insert("INSERT INTO notification_read_status (notification_id, user_id, read_time, is_read) " +
            "VALUES (#{notificationId}, #{userId}, NOW(), 1)")
    int insertReadStatus(@Param("notificationId") Long notificationId, @Param("userId") Long userId);

    @Update("UPDATE notification_read_status SET is_read = 1, read_time = NOW() WHERE id = #{id}")
    int markReadById(@Param("id") Long id);
    //修改通知
    // NotificationDao.java
    @Update("UPDATE notifications SET title = #{title}, content = #{content}, publisher = #{publisher}, publishing_unit = #{publishingUnit}, publish_time = #{publishTime}, status = #{status}, external_link = #{externalLink}, category = #{category} WHERE id = #{id}")
    boolean updateNotice(Notification notification);

    //根据id获取通知
    @Select("SELECT * FROM notifications WHERE id = #{id}")
    Notification getById(Long id);


    @Insert("INSERT INTO notification_comments (notification_id, user_id, comment, created_at,name) VALUES (#{notificationId}, #{userId}, #{comment}, #{createdAt},#{name})")
    void addComment(NotificationComment comment);

    //根据日期的倒序

    @Select("SELECT * FROM notification_comments WHERE notification_id = #{notificationId} ORDER BY created_at DESC")
    List<NotificationComment> getCommentsByNotificationId(int notificationId);


    @Delete("DELETE FROM notification_comments WHERE id = #{id}")
    void deleteComment(Long id);

}
