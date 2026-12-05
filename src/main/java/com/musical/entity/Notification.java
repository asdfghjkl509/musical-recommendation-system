package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("通知")
public class Notification {
    @TableId("通知id")
    private Integer notificationId;

    @TableField("用户_id")
    private Integer userId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    @TableField("内容")
    private String 内容;

    @TableField("是否已读")
    private Integer 是否已读;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("创建时间")
    private LocalDateTime 创建时间;

    // join fields
    @TableField(exist = false)
    private String 音乐剧;
}
