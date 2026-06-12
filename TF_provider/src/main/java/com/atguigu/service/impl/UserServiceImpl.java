package com.atguigu.service.impl;

import com.atguigu.mapper.UserMapper;
import com.atguigu.pojo.User;
import com.atguigu.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("userService")
public class UserServiceImpl implements UserService{
    @Autowired
    UserMapper userMapper;

    @Override
    public User queryUserByName(String username) {
        return userMapper.queryUserByName(username);
    }

    @Override
    public User queryUserAndPwdByName(String name, String password){
        return userMapper.queryUserAndPwdByName(name, password);
    }

    @Override
    public void addUser(User user){
        userMapper.addUser(user);
    }

    @Override
    public void updateUserInfo(Integer userId, String username, String password, String phone, String address) {
        System.out.println("准备更新用户信息，ID: " + userId + ", 用户名: " + username + ", 手机: " + phone + ", 地址: " + address);

        // 创建一个新的User对象用于更新
        User userToUpdate = new User();
        userToUpdate.setId(userId);

        // 只设置非空值
        if (username != null && !username.trim().isEmpty()) {
            userToUpdate.setUsername(username.trim());
        }
        if (password != null && !password.trim().isEmpty()) {
            userToUpdate.setPassword(password.trim());
        }
        if (phone != null) { // phone可以为空字符串，因为数据库字段可能允许为null
            userToUpdate.setPhone(phone.trim().isEmpty() ? null : phone.trim());
        }
        if (address != null) { // address可以为空字符串，因为数据库字段可能允许为null
            userToUpdate.setAddress(address.trim().isEmpty() ? null : address.trim());
        }

        try {
            userMapper.updateUser(userToUpdate);
            System.out.println("用户信息更新成功，ID: " + userId);
        } catch (Exception e) {
            System.out.println("更新用户信息失败，ID: " + userId + ", 用户对象: " + userToUpdate + e);
            throw e; // 重新抛出异常
        }
    }
}
