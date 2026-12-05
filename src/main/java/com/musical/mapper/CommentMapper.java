package com.musical.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.musical.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, u.用户名 FROM 评论 c " +
            "JOIN 用户 u ON c.用户_id = u.用户_id " +
            "WHERE c.音乐剧_id = #{musicalId} ORDER BY c.创建时间 DESC")
    List<Comment> findCommentsWithUserByMusicalId(Integer musicalId);

    @Select("SELECT c.*, m.音乐剧 FROM 评论 c " +
            "JOIN 音乐剧 m ON c.音乐剧_id = m.音乐剧_id " +
            "WHERE c.用户_id = #{userId} ORDER BY c.创建时间 DESC")
    List<Comment> findUserCommentsWithMusical(Integer userId);

    /** Recent comments with user and musical info */
    @Select("SELECT c.*, u.用户名, m.音乐剧 FROM 评论 c " +
            "JOIN 用户 u ON c.用户_id = u.用户_id " +
            "JOIN 音乐剧 m ON c.音乐剧_id = m.音乐剧_id " +
            "ORDER BY c.创建时间 DESC LIMIT #{limit}")
    List<Comment> findRecentComments(int limit);
}
