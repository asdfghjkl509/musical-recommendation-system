package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.musical.entity.Watched;
import com.musical.mapper.WatchedMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WatchedService {
    @Autowired
    private WatchedMapper watchedMapper;

    public List<Watched> getUserWatched(Integer userId) {
        return watchedMapper.findWatchedByUser(userId);
    }

    public Watched getByUserAndMusical(Integer userId, Integer musicalId) {
        QueryWrapper<Watched> w = new QueryWrapper<>();
        w.eq("用户_id", userId).eq("音乐剧_id", musicalId);
        return watchedMapper.selectOne(w);
    }

    @Transactional
    public void toggleWatched(Integer userId, Integer musicalId) {
        Watched existing = getByUserAndMusical(userId, musicalId);
        if (existing != null) {
            existing.set是否已看(existing.get是否已看() == 1 ? 0 : 1);
            watchedMapper.updateById(existing);
        } else {
            Watched w = new Watched();
            w.setUserId(userId);
            w.setMusicalId(musicalId);
            w.set是否已看(1);
            w.set创建时间(LocalDateTime.now());
            watchedMapper.insert(w);
        }
    }

    @Transactional
    public void saveThought(Integer userId, Integer musicalId, String thought) {
        Watched existing = getByUserAndMusical(userId, musicalId);
        if (existing != null) {
            existing.set感想(thought);
            watchedMapper.updateById(existing);
        } else {
            Watched w = new Watched();
            w.setUserId(userId);
            w.setMusicalId(musicalId);
            w.set是否已看(1);
            w.set感想(thought);
            w.set创建时间(LocalDateTime.now());
            watchedMapper.insert(w);
        }
    }
}
