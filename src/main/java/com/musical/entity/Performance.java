package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("演出")
public class Performance {
    @TableId("演出_id")
    private Integer performanceId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("时间")
    private LocalDateTime 时间;

    @TableField("卡司信息")
    private String 卡司信息;

    @TableField("剧院_id")
    private Integer theaterId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    // join fields
    @TableField(exist = false)
    private String 剧场;

    @TableField(exist = false)
    private String 城市;

    @TableField(exist = false)
    private String 音乐剧名;
}
