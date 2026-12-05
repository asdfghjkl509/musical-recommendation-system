package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("收藏")
public class Favorite {
    @TableId("收藏_id")
    private Integer favoriteId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("收藏时间")
    private LocalDateTime 收藏时间;

    @TableField("剧目评分")
    private BigDecimal 剧目评分;

    @TableField("用户_id")
    private Integer userId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    // join fields
    @TableField(exist = false)
    private String 音乐剧;

    @TableField(exist = false)
    private String 类型;

}
