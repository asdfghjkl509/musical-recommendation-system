package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.FeaturedMusical;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FeaturedMusicalMapper extends BaseMapper<FeaturedMusical> {
    // BaseMapper provides all CRUD operations.
    // Musical join data is populated in FeaturedMusicalService.
}
