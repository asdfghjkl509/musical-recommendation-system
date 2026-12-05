package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.musical.entity.*;
import com.musical.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotificationService {
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private MusicalMapper musicalMapper;
    @Autowired
    private TheaterMapper theaterMapper;

    public int getUnreadCount(Integer userId) {
        return notificationMapper.countUnread(userId);
    }

    public List<Notification> getUserNotifications(Integer userId) {
        QueryWrapper<Notification> wrapper = new QueryWrapper<>();
        wrapper.eq("用户_id", userId).orderByDesc("创建时间");
        return notificationMapper.selectList(wrapper);
    }

    public boolean markAsRead(Integer id) {
        return notificationMapper.markAsRead(id) > 0;
    }

    public boolean markAllAsRead(Integer userId) {
        return notificationMapper.markAllAsRead(userId) > 0;
    }

    @Transactional
    public void createPerformanceNotification(Performance performance) {
        Musical musical = musicalMapper.selectById(performance.getMusicalId());
        Theater theater = theaterMapper.selectById(performance.getTheaterId());
        if (musical == null || theater == null) return;

        String timeStr = performance.get时间().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String content = String.format("您收藏的《%s》将于 %s 在 %s(%s) 上演，卡司：%s",
                musical.get音乐剧(), timeStr,
                theater.get剧场(), theater.get城市(),
                performance.get卡司信息() != null ? performance.get卡司信息() : "待公布");

        // Find all users who favorited this musical
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("音乐剧_id", performance.getMusicalId());
        wrapper.select("DISTINCT 用户_id");
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);

        for (Favorite fav : favorites) {
            Notification notif = new Notification();
            notif.setUserId(fav.getUserId());
            notif.setMusicalId(performance.getMusicalId());
            notif.set内容(content);
            notif.set是否已读(0);
            notificationMapper.insert(notif);
        }
    }

    /** 发送单条通知 */
    public void send(Notification notif) {
        notif.set是否已读(0);
        notificationMapper.insert(notif);
    }
}
