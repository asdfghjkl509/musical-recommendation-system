package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("评论")
public class Comment {
    @TableId("评论id")
    private Integer commentId;

    @TableField("用户_id")
    private Integer userId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    @TableField("内容")
    private String 内容;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("创建时间")
    private LocalDateTime 创建时间;

    // join fields
    @TableField(exist = false)
    private String 用户名;

    @TableField(exist = false)
    private String 音乐剧;
}
