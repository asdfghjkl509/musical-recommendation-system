package com.musical.service;

import com.musical.entity.Theater;
import com.musical.mapper.TheaterMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TheaterService {
    @Autowired
    private TheaterMapper theaterMapper;

    public List<Theater> listAll() {
        return theaterMapper.selectList(null);
    }

    public Theater getById(Integer id) {
        return theaterMapper.selectById(id);
    }

    public Theater findOrCreate(String theatreName, String city) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Theater> w =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        w.eq("剧场", theatreName).eq("城市", city);
        Theater existing = theaterMapper.selectOne(w);
        if (existing != null) return existing;

        Theater t = new Theater();
        t.set剧场(theatreName);
        t.set城市(city);
        theaterMapper.insert(t);
        return t;
    }
}
