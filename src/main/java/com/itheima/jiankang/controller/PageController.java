package com.itheima.jiankang.controller;

import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 页面路由控制器
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String index(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "profile";
    }

    @GetMapping("/checkin")
    public String checkin(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "checkin";
    }

    @GetMapping("/weight")
    public String weight(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "weight";
    }

    @GetMapping("/routine")
    public String routine(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "routine";
    }

    @GetMapping("/goals")
    public String goals(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "goals";
    }

    @GetMapping("/achievements")
    public String achievements(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "achievements";
    }

    @GetMapping("/report")
    public String report(HttpSession session) {
        if (SessionUtil.getCurrentUserId(session) == null) {
            return "redirect:/login";
        }
        return "report";
    }

    @GetMapping("/admin")
    public String adminIndex() {
        return "admin/index";
    }

    @GetMapping("/admin/users")
    public String adminUsers() {
        return "admin/users";
    }

    @GetMapping("/admin/stats")
    public String adminStats() {
        return "admin/stats";
    }
}
