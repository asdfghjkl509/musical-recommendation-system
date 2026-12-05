package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Musical;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MusicalMapper extends BaseMapper<Musical> {

    @Select("SELECT m.音乐剧_id AS musicalId, m.音乐剧 AS 音乐剧, " +
            "m.简介 AS 简介, m.类型 AS 类型, " +
            "AVG(c.剧目评分) AS avg_score " +
            "FROM 音乐剧 m JOIN 收藏 c ON m.音乐剧_id = c.音乐剧_id " +
            "WHERE m.类型 = #{type} AND c.剧目评分 IS NOT NULL " +
            "AND m.音乐剧_id NOT IN (SELECT 音乐剧_id FROM 收藏 WHERE 用户_id = #{userId}) " +
            "GROUP BY m.音乐剧_id, m.音乐剧, m.简介, m.类型 " +
            "HAVING avg_score >= 3.0 " +
            "ORDER BY avg_score DESC LIMIT #{limit}")
    List<Musical> recommendByType(String type, Integer userId, int limit);

    @Select("SELECT 类型 FROM 音乐剧 WHERE 音乐剧_id IN " +
            "(SELECT 音乐剧_id FROM 收藏 WHERE 用户_id = #{userId} AND 剧目评分 IS NOT NULL)")
    List<String> findRatedTypesByUser(Integer userId);

    @Select("SELECT m.音乐剧_id AS musicalId, m.音乐剧 AS 音乐剧, " +
            "m.简介 AS 简介, m.类型 AS 类型, " +
            "AVG(c.剧目评分) AS avg_score " +
            "FROM 音乐剧 m JOIN 收藏 c ON m.音乐剧_id = c.音乐剧_id " +
            "WHERE m.类型 LIKE CONCAT('%', #{type}, '%') AND c.剧目评分 IS NOT NULL " +
            "AND m.音乐剧_id NOT IN (SELECT 音乐剧_id FROM 收藏 WHERE 用户_id = #{userId}) " +
            "GROUP BY m.音乐剧_id, m.音乐剧, m.简介, m.类型 " +
            "HAVING avg_score >= 2.5 " +
            "ORDER BY avg_score DESC LIMIT #{limit}")
    List<Musical> recommendByTypeRelaxed(String type, Integer userId, int limit);

    @Select("SELECT DISTINCT 类型 FROM 音乐剧 WHERE 类型 IS NOT NULL AND 类型 != '' ORDER BY 类型")
    List<String> findAllTypes();
}
