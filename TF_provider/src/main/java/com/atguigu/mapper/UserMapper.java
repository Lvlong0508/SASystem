package com.atguigu.mapper;

import com.atguigu.pojo.User;

public interface UserMapper {
    User queryUserByName(String name);
    User queryUserAndPwdByName(String name, String password);
    void addUser(User user);
    void updateUser(User user);
}
