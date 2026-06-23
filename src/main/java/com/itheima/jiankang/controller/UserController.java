package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.LoginRequest;
import com.itheima.jiankang.dto.ProfileRequest;
import com.itheima.jiankang.dto.RegisterRequest;
import com.itheima.jiankang.entity.User;
import com.itheima.jiankang.service.UserService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 注册 */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        return Result.success("注册成功", user);
    }

    /** 登录 */
    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        User user = userService.login(request);
        // 存入 session
        SessionUtil.setLoginUser(session, user.getId());
        return Result.success("登录成功", user);
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        SessionUtil.removeLoginUser(session);
        return Result.success("已退出登录", null);
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public Result<User> getInfo(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        User user = userService.getById(userId);
        return Result.success(user);
    }

    /** 编辑个人资料 */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody ProfileRequest request, HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) {
            return Result.unauthorized("未登录");
        }
        userService.updateProfile(userId, request);
        return Result.success("更新成功", null);
    }
}
