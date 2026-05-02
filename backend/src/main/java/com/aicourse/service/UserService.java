package com.aicourse.service;

import com.aicourse.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    User getByUsername(String username);
    boolean register(User user);
    String login(String username, String password);
}
