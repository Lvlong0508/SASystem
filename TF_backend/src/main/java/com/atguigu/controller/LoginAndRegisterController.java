package com.atguigu.controller;

import cn.hutool.crypto.SecureUtil;
import com.atguigu.pojo.User;
import com.atguigu.pojo.Utils;
import com.atguigu.service.UserService;
import com.atguigu.utils.ResponseMessage;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/")
public class LoginAndRegisterController {
    @Autowired
    UserService userService;
    
    @GetMapping("login")
    public String login(){
        return "LoginAndRegister/login";
    }

    @PostMapping("doLogin")
    @ResponseBody
    public ResponseMessage doLogin(@RequestParam("username") String username,
                                  @RequestParam("password") String password,
                                    HttpSession session) {
        try {
            User user = userService.queryUserByName(username);
            if (user != null) {
                String md5_pwd = SecureUtil.md5(password + user.getSalt());
                if (md5_pwd.equals(user.getPassword())) {
                    User postUser = new User();
                    postUser.setId(user.getId());
                    postUser.setUsername(username);
                    postUser.setRole(user.getRole());
                    postUser.setPhone(user.getPhone());
                    postUser.setAddress(user.getAddress());
                    
                    session.setAttribute("user", postUser);

                    return new ResponseMessage(true, "登录成功", "welcome.html");
                } else {
                    return new ResponseMessage(false, "用户名或密码错误", null);
                }
            } else {
                return new ResponseMessage(false, "用户名或密码错误", null);
            }
        } catch (Exception e) {
            return new ResponseMessage(false, "登录失败:" + e.getMessage(), null);
        }
    }
    

    @GetMapping("register")
    public String register(){
        return "LoginAndRegister/register";
    }

    @PostMapping("doRegister")
    @ResponseBody
    public ResponseMessage doRegister(@RequestParam("username") String username, 
                                   @RequestParam("password") String password) {
        try {
            if (userService.queryUserByName(username) != null) {
                return new ResponseMessage(false, "用户名已存在", null);
            } else {
                String salt = Utils.salt();
                User user = new User();
                user.setUsername(username);
                user.setPassword(SecureUtil.md5(password + salt));
                user.setSalt(salt);
                user.setRole("user");
                userService.addUser(user);
                return new ResponseMessage(true, "注册成功", null);
            }
        }catch (Exception e){
            return new ResponseMessage(false, "注册失败:" + e.getMessage(), null);
        }
    }

    @RequestMapping(value = "logout", method = {RequestMethod.POST})
    @ResponseBody
    public Map<String, Object> logout(HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        session.invalidate();

        result.put("success", true);
        result.put("message", "用户已退出登录");
        return result;
    }
}