package com.musical.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.musical.entity.User;
import com.musical.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    public User login(String 用户名, String 密码) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("用户名", 用户名).eq("密码", 密码);
        return userMapper.selectOne(wrapper);
    }

    public User findByUsername(String 用户名) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("用户名", 用户名);
        return userMapper.selectOne(wrapper);
    }

    public User findByEmail(String 邮箱) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("邮箱", 邮箱);
        return userMapper.selectOne(wrapper);
    }

    public boolean register(User user) {
        if (findByUsername(user.get用户名()) != null) return false;
        if (findByEmail(user.get邮箱()) != null) return false;
        user.set角色("user");
        return userMapper.insert(user) > 0;
    }

    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null || !user.get密码().equals(oldPassword)) return false;
        user.set密码(newPassword);
        return userMapper.updateById(user) > 0;
    }

    public boolean updateProfile(User user) {
        return userMapper.updateById(user) > 0;
    }

    public User getById(Integer userId) {
        return userMapper.selectById(userId);
    }

    public List<User> listAll() {
        return userMapper.selectList(null);
    }

    public boolean lockUser(Integer userId, boolean locked) {
        User user = userMapper.selectById(userId);
        if (user == null) return false;
        user.set是否锁定(locked ? 1 : 0);
        return userMapper.updateById(user) > 0;
    }

    public List<User> searchUsers(String keyword) {
        return userMapper.searchByKeyword(keyword);
    }

    public long countUsers() {
        return userMapper.selectCount(null);
    }
}
