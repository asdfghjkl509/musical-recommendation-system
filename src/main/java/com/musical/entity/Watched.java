package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("已看")
public class Watched {
    @TableId("已看_id")
    private Integer watchedId;

    @TableField("用户_id")
    private Integer userId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    @TableField("是否已看")
    private Integer 是否已看;

    @TableField("感想")
    private String 感想;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("创建时间")
    private LocalDateTime 创建时间;

    // join fields
    @TableField(exist = false)
    private String 音乐剧;

    @TableField(exist = false)
    private String 类型;
}
