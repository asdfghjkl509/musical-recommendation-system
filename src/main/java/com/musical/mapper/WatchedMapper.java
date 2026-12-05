package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Watched;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface WatchedMapper extends BaseMapper<Watched> {

    @Select("SELECT w.*, m.音乐剧 AS 音乐剧, m.类型 AS 类型 FROM 已看 w " +
            "JOIN 音乐剧 m ON w.音乐剧_id = m.音乐剧_id " +
            "WHERE w.用户_id = #{userId} AND w.是否已看 = 1 ORDER BY w.创建时间 DESC")
    List<Watched> findWatchedByUser(Integer userId);
}
