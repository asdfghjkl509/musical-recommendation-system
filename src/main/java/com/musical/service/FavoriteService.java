package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.musical.entity.Favorite;
import com.musical.mapper.FavoriteMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class FavoriteService {
    @Autowired
    private FavoriteMapper favoriteMapper;

    public List<Favorite> getUserFavorites(Integer userId) {
        return favoriteMapper.findUserFavoritesWithMusical(userId);
    }

    public Favorite getUserFavoriteForMusical(Integer userId, Integer musicalId) {
        QueryWrapper<Favorite> wrapper = new QueryWrapper<>();
        wrapper.eq("用户_id", userId).eq("音乐剧_id", musicalId);
        return favoriteMapper.selectOne(wrapper);
    }

    @Transactional
    public boolean toggleFavorite(Integer userId, Integer musicalId) {
        Favorite existing = getUserFavoriteForMusical(userId, musicalId);
        if (existing != null) {
            return favoriteMapper.deleteById(existing.getFavoriteId()) > 0;
        }
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setMusicalId(musicalId);
        fav.set收藏时间(LocalDateTime.now());
        return favoriteMapper.insert(fav) > 0;
    }

    @Transactional
    public boolean rateMusical(Integer userId, Integer musicalId, BigDecimal rating) {
        Favorite existing = getUserFavoriteForMusical(userId, musicalId);
        if (existing != null) {
            existing.set剧目评分(rating);
            return favoriteMapper.updateById(existing) > 0;
        }
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setMusicalId(musicalId);
        fav.set剧目评分(rating);
        fav.set收藏时间(LocalDateTime.now());
        return favoriteMapper.insert(fav) > 0;
    }

    @Transactional
    public boolean updateRating(Integer favoriteId, BigDecimal rating) {
        Favorite fav = favoriteMapper.selectById(favoriteId);
        if (fav == null) return false;
        fav.set剧目评分(rating);
        return favoriteMapper.updateById(fav) > 0;
    }

    public boolean removeFavorite(Integer favoriteId) {
        return favoriteMapper.deleteById(favoriteId) > 0;
    }

    public List<Map<String, Object>> getUserRatingByType(Integer userId) {
        return favoriteMapper.findUserRatingByType(userId);
    }

    public List<Favorite> findPopularMusicals(int limit) {
        return favoriteMapper.findPopularMusicals(limit);
    }

    public List<Favorite> listAll() {
        return favoriteMapper.selectList(null);
    }
}
