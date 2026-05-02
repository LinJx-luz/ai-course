package com.aicourse.service.impl;

import com.aicourse.entity.User;
import com.aicourse.mapper.UserMapper;
import com.aicourse.service.UserService;
import com.aicourse.util.JwtUtil;
import com.aicourse.util.PasswordUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public User getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    @Override
    public boolean register(User user) {
        User existUser = getByUsername(user.getUsername());
        if (existUser != null) {
            return false;
        }
        user.setPassword(PasswordUtil.encode(user.getPassword()));
        user.setRole(0);
        user.setStatus(1);
        return save(user);
    }

    @Override
    public String login(String username, String password) {
        User user = getByUsername(username);
        if (user == null) {
            return null;
        }
        if (!PasswordUtil.matches(password, user.getPassword())) {
            return null;
        }
        if (user.getStatus() != 1) {
            return null;
        }
        return jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
    }
}
