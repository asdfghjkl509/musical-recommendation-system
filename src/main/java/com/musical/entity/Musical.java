package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("音乐剧")
public class Musical {
    @TableId("音乐剧_id")
    private Integer musicalId;

    @TableField("音乐剧")
    private String 音乐剧;

    @TableField("简介")
    private String 简介;

    @TableField("类型")
    private String 类型;

}
