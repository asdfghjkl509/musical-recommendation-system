package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Correction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CorrectionMapper extends BaseMapper<Correction> {

    @Select("SELECT c.修改_id AS correctionId, c.用户_id, c.音乐剧_id, c.修改类型, " +
            "c.原始内容, c.修改后内容, c.状态, c.管理员备注, c.创建时间, " +
            "u.用户名, m.音乐剧 AS 音乐剧名 " +
            "FROM 修改建议 c " +
            "JOIN 用户 u ON c.用户_id = u.用户_id " +
            "JOIN 音乐剧 m ON c.音乐剧_id = m.音乐剧_id " +
            "WHERE c.状态 = #{status} ORDER BY c.创建时间 DESC")
    List<Correction> findByStatus(String status);

    @Select("SELECT c.修改_id AS correctionId, c.用户_id, c.音乐剧_id, c.修改类型, " +
            "c.原始内容, c.修改后内容, c.状态, c.管理员备注, c.创建时间, " +
            "u.用户名, m.音乐剧 AS 音乐剧名 " +
            "FROM 修改建议 c " +
            "JOIN 用户 u ON c.用户_id = u.用户_id " +
            "JOIN 音乐剧 m ON c.音乐剧_id = m.音乐剧_id " +
            "ORDER BY c.创建时间 DESC")
    List<Correction> findAllWithDetails();
}
