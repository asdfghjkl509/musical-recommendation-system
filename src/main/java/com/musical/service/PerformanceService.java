package com.musical.service;

import com.musical.entity.Performance;
import com.musical.mapper.PerformanceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PerformanceService {
    @Autowired
    private PerformanceMapper performanceMapper;

    /** Get the latest performance date from DB, or null if empty */
    public LocalDateTime getLatestDate() {
        QueryWrapper<Performance> w = new QueryWrapper<>();
        w.orderByDesc("时间").last("LIMIT 1");
        Performance p = performanceMapper.selectOne(w);
        return p != null ? p.get时间() : null;
    }

    public List<Performance> getUpcomingByMusicalId(Integer musicalId) {
        return performanceMapper.findUpcomingByMusicalId(musicalId);
    }

    public boolean save(Performance performance) {
        if (performance.getPerformanceId() == null) {
            return performanceMapper.insert(performance) > 0;
        }
        return performanceMapper.updateById(performance) > 0;
    }

    public Performance getById(Integer id) {
        return performanceMapper.selectById(id);
    }

    public List<Performance> listAll() {
        return performanceMapper.selectList(null);
    }

    public boolean delete(Integer id) {
        return performanceMapper.deleteById(id) > 0;
    }
}
