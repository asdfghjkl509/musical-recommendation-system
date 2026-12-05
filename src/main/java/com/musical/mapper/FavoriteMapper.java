package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    @Select("SELECT f.收藏_id AS favoriteId, f.收藏时间 AS 收藏时间, f.剧目评分 AS 剧目评分, " +
            "f.用户_id AS userId, f.音乐剧_id AS musicalId, " +
            "m.音乐剧 AS 音乐剧, m.类型 AS 类型 " +
            "FROM 收藏 f JOIN 音乐剧 m ON f.音乐剧_id = m.音乐剧_id " +
            "WHERE f.用户_id = #{userId} ORDER BY f.收藏时间 DESC")
    List<Favorite> findUserFavoritesWithMusical(Integer userId);

    @Select("SELECT m.类型, AVG(c.剧目评分) AS avg_score " +
            "FROM 音乐剧 m JOIN 收藏 c ON m.音乐剧_id = c.音乐剧_id " +
            "WHERE c.用户_id = #{userId} AND c.剧目评分 IS NOT NULL " +
            "GROUP BY m.类型 ORDER BY avg_score DESC")
    List<Map<String, Object>> findUserRatingByType(Integer userId);

    @Select("SELECT m.音乐剧_id AS musicalId, m.音乐剧 AS 音乐剧, m.简介 AS 简介, " +
            "m.类型 AS 类型, COUNT(*) AS fav_count " +
            "FROM 音乐剧 m JOIN 收藏 c ON m.音乐剧_id = c.音乐剧_id " +
            "GROUP BY m.音乐剧_id, m.音乐剧, m.简介, m.类型 ORDER BY fav_count DESC LIMIT #{limit}")
    List<Favorite> findPopularMusicals(int limit);

    /** Average rating across all rated favorites */
    @Select("SELECT COALESCE(ROUND(AVG(剧目评分),1), 0) FROM 收藏 WHERE 剧目评分 IS NOT NULL")
    double avgRating();

    /** Top rated musicals (min 2 ratings) */
    @Select("SELECT m.音乐剧 AS name, m.音乐剧_id AS id, ROUND(AVG(c.剧目评分),1) AS score, COUNT(*) AS cnt " +
            "FROM 音乐剧 m JOIN 收藏 c ON m.音乐剧_id = c.音乐剧_id " +
            "WHERE c.剧目评分 IS NOT NULL " +
            "GROUP BY m.音乐剧_id, m.音乐剧 HAVING cnt >= 1 " +
            "ORDER BY score DESC, cnt DESC LIMIT #{limit}")
    List<Map<String, Object>> findTopRated(int limit);
}
