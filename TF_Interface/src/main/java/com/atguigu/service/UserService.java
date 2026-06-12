package com.atguigu.service;

import com.atguigu.pojo.User;

public interface UserService {
    User queryUserByName(String name);
    User queryUserAndPwdByName(String name, String password);
    void addUser(User user);
    void updateUserInfo(Integer userId, String username, String password, String phone, String address);

}
