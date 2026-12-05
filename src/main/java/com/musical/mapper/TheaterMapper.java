package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Theater;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TheaterMapper extends BaseMapper<Theater> {

    @Select("SELECT COUNT(DISTINCT 城市) FROM 剧院")
    int countDistinctCities();

    /** Fuzzy search theaters by name */
    @Select("SELECT * FROM 剧院 WHERE 剧场 LIKE CONCAT('%', #{name}, '%')")
    List<Theater> searchByName(@Param("name") String name);

    /** Find all theaters in a city */
    @Select("SELECT * FROM 剧院 WHERE 城市 = #{city}")
    List<Theater> findByCity(@Param("city") String city);
}
