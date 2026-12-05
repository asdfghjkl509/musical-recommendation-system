package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    @Select("SELECT COUNT(*) FROM 通知 WHERE 用户_id = #{userId} AND 是否已读 = 0")
    int countUnread(Integer userId);

    @Update("UPDATE 通知 SET 是否已读 = 1 WHERE 通知id = #{id}")
    int markAsRead(Integer id);

    @Update("UPDATE 通知 SET 是否已读 = 1 WHERE 用户_id = #{userId}")
    int markAllAsRead(Integer userId);
}
