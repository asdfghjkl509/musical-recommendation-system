package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM 用户 WHERE 用户名 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR 邮箱 LIKE CONCAT('%', #{keyword}, '%') ORDER BY 用户_id DESC")
    List<User> searchByKeyword(String keyword);

    /** Count users by gender */
    @Select("SELECT 性别 AS name, COUNT(*) AS cnt FROM 用户 GROUP BY 性别")
    List<Map<String, Object>> countByGender();
}
