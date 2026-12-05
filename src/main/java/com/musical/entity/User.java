package com.musical.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("用户")
public class User {
    @TableId("用户_id")
    private Integer userId;

    @TableField("用户名")
    private String 用户名;

    @TableField("密码")
    private String 密码;

    @TableField("邮箱")
    private String 邮箱;

    @TableField("性别")
    private String 性别;

    @TableField("年龄")
    private Integer 年龄;

    @TableField("偏好")
    private String 偏好;

    @TableField("角色")
    private String 角色;

    @TableField("是否锁定")
    private Integer 是否锁定;
}
