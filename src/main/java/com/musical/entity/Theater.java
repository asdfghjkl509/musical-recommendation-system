package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("剧院")
public class Theater {
    @TableId("剧院_id")
    private Integer theaterId;

    @TableField("剧场")
    private String 剧场;

    @TableField("城市")
    private String 城市;
}
