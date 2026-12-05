package com.musical.service;

import com.musical.entity.Comment;
import com.musical.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {
    @Autowired
    private CommentMapper commentMapper;

    public List<Comment> getCommentsByMusicalId(Integer musicalId) {
        return commentMapper.findCommentsWithUserByMusicalId(musicalId);
    }

    public List<Comment> getUserComments(Integer userId) {
        return commentMapper.findUserCommentsWithMusical(userId);
    }

    public boolean addComment(Comment comment) {
        return commentMapper.insert(comment) > 0;
    }

    public boolean deleteComment(Integer commentId, Integer userId) {
        Comment c = commentMapper.selectById(commentId);
        if (c == null || !c.getUserId().equals(userId)) return false;
        return commentMapper.deleteById(commentId) > 0;
    }

    /** Admin: delete any comment */
    public boolean adminDeleteComment(Integer commentId) {
        return commentMapper.deleteById(commentId) > 0;
    }
}
