package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("置顶强推")
public class FeaturedMusical {
    @TableId("强推_id")
    private Integer featuredId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    @TableField("优先级")
    private Integer 优先级;

    @TableField("推荐原因")
    private String 推荐原因;

    @TableField("强推类型")
    private String 强推类型;

    @TableField("是否置顶")
    private Integer 是否置顶;

    @TableField("目标性别")
    private String 目标性别;

    @TableField("目标年龄段")
    private String 目标年龄段;

    @TableField("状态")
    private String 状态;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("创建时间")
    private LocalDateTime 创建时间;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("更新时间")
    private LocalDateTime 更新时间;

    // join fields
    @TableField(exist = false)
    private String 音乐剧;

    @TableField(exist = false)
    private String 类型;

    @TableField(exist = false)
    private String 简介;
}
