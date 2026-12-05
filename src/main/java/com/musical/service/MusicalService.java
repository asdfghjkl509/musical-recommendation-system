package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musical.entity.Musical;
import com.musical.mapper.MusicalMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MusicalService {
    @Autowired
    private MusicalMapper musicalMapper;

    public List<Musical> listAll() {
        return musicalMapper.selectList(null);
    }

    public Musical getById(Integer id) {
        return musicalMapper.selectById(id);
    }

    public boolean save(Musical musical) {
        if (musical.getMusicalId() == null) {
            return musicalMapper.insert(musical) > 0;
        }
        return musicalMapper.updateById(musical) > 0;
    }

    public boolean delete(Integer id) {
        return musicalMapper.deleteById(id) > 0;
    }

    public List<Musical> search(String keyword, String type) {
        QueryWrapper<Musical> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like("音乐剧", keyword.trim());
        }
        if (type != null && !type.trim().isEmpty()) {
            wrapper.like("类型", type.trim());
        }
        return musicalMapper.selectList(wrapper);
    }

    public List<String> getAllTypes() {
        QueryWrapper<Musical> wrapper = new QueryWrapper<>();
        wrapper.select("DISTINCT 类型").isNotNull("类型").ne("类型", "");
        return musicalMapper.selectList(wrapper).stream()
                .map(Musical::get类型)
                .filter(t -> t != null && !t.trim().isEmpty())
                .map(t -> t.replaceAll("^[,，]+|[,，]+$", "").trim())
                .filter(t -> !t.isEmpty())
                .distinct()
                .sorted()
                .toList();
    }
}
