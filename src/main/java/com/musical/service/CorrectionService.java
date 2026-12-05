package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.musical.entity.Correction;
import com.musical.mapper.CorrectionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CorrectionService {
    @Autowired
    private CorrectionMapper correctionMapper;

    public void submit(Correction c) {
        c.set状态("待审核");
        correctionMapper.insert(c);
    }

    public List<Correction> findPending() {
        return correctionMapper.findByStatus("待审核");
    }

    public List<Correction> findAllWithDetails() {
        return correctionMapper.findAllWithDetails();
    }

    public Correction getById(Integer id) {
        return correctionMapper.selectById(id);
    }

    public void update(Correction c) {
        correctionMapper.updateById(c);
    }

    public int countPending() {
        QueryWrapper<Correction> w = new QueryWrapper<>();
        w.eq("状态", "待审核");
        return correctionMapper.selectCount(w).intValue();
    }
}
