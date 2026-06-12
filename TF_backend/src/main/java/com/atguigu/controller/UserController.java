package com.atguigu.controller;

import com.atguigu.pojo.User;
import com.atguigu.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/user")
    public Map<String, Object> getUserInfo(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            result.put("success", false);
            result.put("error", "用户未登录");
            return result;
        }
        
        // 只返回需要的信息，不返回密码
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("role", user.getRole());
        userInfo.put("phone", user.getPhone());
        userInfo.put("address", user.getAddress());
        
        result.put("success", true);
        result.put("data", userInfo);
        
        return result;
    }

    @PostMapping("/user/update")
    public Map<String, Object> updateUserInfo(@RequestBody Map<String, Object> requestData, HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            result.put("success", false);
            result.put("error", "用户未登录");
            return result;
        }

        try {
            log.info("开始更新用户信息，用户ID: " + currentUser.getId());

            // 获取请求参数
            String newUsername = (String) requestData.get("username");
            String newPhone = (String) requestData.get("phone");
            String newAddress = (String) requestData.get("address");

            log.info("更新参数 - 用户名: " + newUsername + ", 手机: " + newPhone + ", 地址: " + newAddress);

            // 验证必要参数
            if (newUsername == null || newUsername.trim().isEmpty()) {
                result.put("success", false);
                result.put("error", "用户名不能为空");
                return result;
            }

            // 准备更新的密码 - 保持原有密码
            // String passwordToUse = currentUser.getPassword();

            // 处理手机号和地址，确保空字符串被转换为null或保留原始值
            String phoneToUse = null;
            if (newPhone != null) {
                if (!newPhone.trim().isEmpty()) {
                    phoneToUse = newPhone.trim();
                } else {
                    // 如果新值为空字符串，使用原值
                    phoneToUse = currentUser.getPhone();
                }
            } else {
                // 如果新值为null，使用原值
                phoneToUse = currentUser.getPhone();
            }

            String addressToUse = null;
            if (newAddress != null) {
                if (!newAddress.trim().isEmpty()) {
                    addressToUse = newAddress.trim();
                } else {
                    // 如果新值为空字符串，使用原值
                    addressToUse = currentUser.getAddress();
                }
            } else {
                // 如果新值为null，使用原值
                addressToUse = currentUser.getAddress();
            }

            log.info("准备更新 - 用户名: " + newUsername.trim() + ", 密码: ***" + ", 手机: " + phoneToUse + ", 地址: " + addressToUse);

            // 使用专门的方法更新用户信息，避免null值问题
            userService.updateUserInfo(currentUser.getId(), newUsername.trim(), currentUser.getPassword(), phoneToUse, addressToUse);

            System.out.println("数据库更新成功");

            // 创建更新后的用户对象用于session
            User updatedUser = new User();
            updatedUser.setId(currentUser.getId());
            updatedUser.setUsername(newUsername.trim());
            updatedUser.setRole(currentUser.getRole());
            updatedUser.setPhone(phoneToUse);
            updatedUser.setAddress(addressToUse);

            log.info("更新后的用户对象创建成功 - phone: " + updatedUser.getPhone() + ", address: " + updatedUser.getAddress());

            // 更新session中的用户信息
            session.setAttribute("user", updatedUser);

            result.put("success", true);
            result.put("message", "用户信息更新成功");
            return result;

        } catch (Exception e) {
            System.out.println("更新用户信息时发生错误" + e);
            result.put("success", false);
            String errorMessage = e.getMessage();
            if (errorMessage == null || errorMessage.trim().isEmpty()) {
                errorMessage = "未知错误: " + e.getClass().getSimpleName() + " - " + e.toString();
            }
            result.put("error", "更新用户信息时发生错误: " + errorMessage);
            return result;
        }
    }
}
