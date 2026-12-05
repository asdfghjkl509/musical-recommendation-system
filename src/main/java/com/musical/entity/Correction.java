package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("修改建议")
public class Correction {
    @TableId("修改_id")
    private Integer correctionId;

    @TableField("用户_id")
    private Integer userId;

    @TableField("音乐剧_id")
    private Integer musicalId;

    @TableField("修改类型")
    private String 修改类型;   // 简介 / 类型 / 演出信息

    @TableField("原始内容")
    private String 原始内容;

    @TableField("修改后内容")
    private String 修改后内容;

    @TableField("状态")
    private String 状态;       // 待审核 / 已通过 / 已驳回

    @TableField("管理员备注")
    private String 管理员备注;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("创建时间")
    private LocalDateTime 创建时间;

    // join fields
    @TableField(exist = false)
    private String 用户名;

    @TableField(exist = false)
    private String 音乐剧名;
}
