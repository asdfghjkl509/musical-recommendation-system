package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Performance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PerformanceMapper extends BaseMapper<Performance> {

    @Select("SELECT p.*, t.剧场, t.城市, m.音乐剧 AS 音乐剧名 " +
            "FROM 演出 p " +
            "JOIN 剧院 t ON p.剧院_id = t.剧院_id " +
            "JOIN 音乐剧 m ON p.音乐剧_id = m.音乐剧_id " +
            "WHERE p.音乐剧_id = #{musicalId} " +
            "ORDER BY p.时间 ASC")
    List<Performance> findUpcomingByMusicalId(Integer musicalId);

    /** Top N musicals by number of performances */
    @Select("SELECT m.音乐剧 AS name, p.音乐剧_id AS id, COUNT(*) AS cnt " +
            "FROM 演出 p JOIN 音乐剧 m ON p.音乐剧_id = m.音乐剧_id " +
            "GROUP BY p.音乐剧_id, m.音乐剧 " +
            "ORDER BY cnt DESC LIMIT #{limit}")
    List<Map<String, Object>> topMusicalsByPerformance(int limit);

    /** Top N cities by number of performances */
    @Select("SELECT t.城市 AS name, COUNT(*) AS cnt " +
            "FROM 演出 p JOIN 剧院 t ON p.剧院_id = t.剧院_id " +
            "GROUP BY t.城市 " +
            "ORDER BY cnt DESC LIMIT #{limit}")
    List<Map<String, Object>> topCitiesByPerformance(int limit);

    /** Performances in a specific city within a date range */
    @Select("SELECT p.演出_id, p.时间, p.卡司信息, p.剧院_id, p.音乐剧_id AS musicalId, " +
            "m.音乐剧 AS 音乐剧名, t.剧场, t.城市 " +
            "FROM 演出 p " +
            "JOIN 音乐剧 m ON p.音乐剧_id = m.音乐剧_id " +
            "JOIN 剧院 t ON p.剧院_id = t.剧院_id " +
            "WHERE t.城市 = #{city} " +
            "AND p.时间 >= #{startDate} AND p.时间 <= #{endDate} " +
            "ORDER BY p.时间 DESC")
    List<Performance> findPerformancesByCity(@Param("city") String city,
                                              @Param("startDate") String startDate,
                                              @Param("endDate") String endDate);

    /** Recent performances at a specific theater */
    @Select("SELECT p.演出_id, p.时间, p.卡司信息, p.剧院_id, p.音乐剧_id AS musicalId, " +
            "m.音乐剧 AS 音乐剧名, t.剧场, t.城市 " +
            "FROM 演出 p " +
            "JOIN 音乐剧 m ON p.音乐剧_id = m.音乐剧_id " +
            "JOIN 剧院 t ON p.剧院_id = t.剧院_id " +
            "WHERE p.剧院_id = #{theaterId} " +
            "ORDER BY p.时间 DESC")
    List<Performance> findRecentByTheater(@Param("theaterId") Integer theaterId);

    /** Distinct musicals performed in a city (recent first) */
    @Select("SELECT m.音乐剧_id AS musicalId, m.音乐剧 AS 音乐剧, m.简介, m.类型 " +
            "FROM 演出 p " +
            "JOIN 音乐剧 m ON p.音乐剧_id = m.音乐剧_id " +
            "JOIN 剧院 t ON p.剧院_id = t.剧院_id " +
            "WHERE t.城市 = #{city} " +
            "GROUP BY m.音乐剧_id, m.音乐剧, m.简介, m.类型 " +
            "ORDER BY MAX(p.时间) DESC")
    List<com.musical.entity.Musical> findDistinctMusicalsByCity(@Param("city") String city);

    /** Count performances this week */
    @Select("SELECT COUNT(*) FROM 演出 WHERE 时间 >= CURDATE() AND 时间 < DATE_ADD(CURDATE(), INTERVAL 7 DAY)")
    int countUpcomingWeek();

    /** Monthly performance count trend */
    @Select("SELECT DATE_FORMAT(时间, '%Y-%m') AS month, COUNT(*) AS cnt " +
            "FROM 演出 GROUP BY month ORDER BY month")
    List<Map<String, Object>> countByMonth();

    /** Type distribution of musicals (raw compound types) */
    @Select("SELECT 类型 AS type, COUNT(*) AS cnt FROM 音乐剧 " +
            "WHERE 类型 IS NOT NULL AND 类型 != '' GROUP BY 类型 ORDER BY cnt DESC")
    List<Map<String, Object>> countByType();
}
