package com.atguigu.controller;

import com.atguigu.pojo.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/pages")
public class PagesController {

    @GetMapping("/{functionId}")
    public String loadPage(@PathVariable String functionId, HttpSession session) {
        // 获取当前用户信息
        User user = (User) session.getAttribute("user");

        // 检查用户是否登录
        if (user == null) {
            // 用户未登录，重定向到登录页面
            return "redirect:/login";
        }

        // 定义需要管理员权限的页面
        String[] adminOnlyPages = {"greenHouse", "aiChat"};

        // 检查是否为需要管理员权限的页面
        boolean requiresAdmin = false;
        for (String page : adminOnlyPages) {
            if (functionId.equals(page)) {
                requiresAdmin = true;
                break;
            }
        }

        // 如果需要管理员权限但用户不是管理员，返回错误页面
        if (requiresAdmin && !user.getRole().equals("admin")) {
            // 可以返回一个权限不足的页面
            return "pages/noRoot";
        }

        // 根据functionId映射到实际的页面
        String pagePath = getPagePath(functionId);
        if (pagePath != null) {
            return pagePath;
        } else {
            // 如果页面不存在，返回错误页面
            return "pages/noRoot";
        }
    }

    // 根据功能ID获取页面路径
    private String getPagePath(String functionId) {
        return switch (functionId) {
            case "screen" -> "pages/screen";
            case "greenHouse" -> "pages/greenHouse";
            case "environment" -> "pages/environment";
            case "aiChat" -> "pages/aiChat";
            case "userInfo" -> "pages/userInfo";
            case "alert" -> "pages/alert";
            default -> null;
        };
    }

    @GetMapping("/screen")
    public String screen() {return "pages/screen";}

    @GetMapping("/greenHouse")
    public String greenHouse() {
        return "pages/greenHouse";
    }

    @GetMapping("/environment")
    public String c() {
        return "pages/environment";
    }

    @GetMapping("/d")
    public String d() {
        return "pages/aiChat";
    }

    @GetMapping("/userInfo")
    public String userInfo() {return "pages/userInfo";}

    @GetMapping("/alert")
    public String warm() {return "pages/alert";}
}
