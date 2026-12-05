package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.musical.entity.FeaturedMusical;
import com.musical.entity.Musical;
import com.musical.mapper.FeaturedMusicalMapper;
import com.musical.mapper.MusicalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeaturedMusicalService {

    @Autowired
    private FeaturedMusicalMapper featuredMapper;
    @Autowired
    private MusicalMapper musicalMapper;

    public List<FeaturedMusical> listActive() {
        QueryWrapper<FeaturedMusical> w = new QueryWrapper<>();
        w.eq("状态", "active").orderByDesc("优先级").orderByDesc("创建时间");
        List<FeaturedMusical> list = featuredMapper.selectList(w);
        populateMusicalInfo(list);
        return list;
    }

    public List<FeaturedMusical> listAll() {
        QueryWrapper<FeaturedMusical> w = new QueryWrapper<>();
        w.orderByDesc("优先级").orderByDesc("创建时间");
        List<FeaturedMusical> list = featuredMapper.selectList(w);
        populateMusicalInfo(list);
        return list;
    }

    /** Populate join fields (音乐剧, 类型, 简介) from 音乐剧 table */
    private void populateMusicalInfo(List<FeaturedMusical> list) {
        for (FeaturedMusical fm : list) {
            if (fm.getMusicalId() != null) {
                Musical m = musicalMapper.selectById(fm.getMusicalId());
                if (m != null) {
                    fm.set音乐剧(m.get音乐剧());
                    fm.set类型(m.get类型());
                    fm.set简介(m.get简介());
                }
            }
        }
    }

    public FeaturedMusical getById(Integer id) {
        return featuredMapper.selectById(id);
    }

    public boolean save(FeaturedMusical fm) {
        if (fm.getFeaturedId() == null) {
            fm.set创建时间(LocalDateTime.now());
            fm.set状态("active");
            return featuredMapper.insert(fm) > 0;
        } else {
            fm.set更新时间(LocalDateTime.now());
            return featuredMapper.updateById(fm) > 0;
        }
    }

    public boolean delete(Integer id) {
        return featuredMapper.deleteById(id) > 0;
    }

    public boolean toggleStatus(Integer id) {
        FeaturedMusical fm = featuredMapper.selectById(id);
        if (fm == null) return false;
        fm.set状态("active".equals(fm.get状态()) ? "inactive" : "active");
        fm.set更新时间(LocalDateTime.now());
        return featuredMapper.updateById(fm) > 0;
    }

    public boolean isFeatured(Integer musicalId) {
        QueryWrapper<FeaturedMusical> w = new QueryWrapper<>();
        w.eq("音乐剧_id", musicalId).eq("状态", "active");
        return featuredMapper.selectCount(w) > 0;
    }
}
