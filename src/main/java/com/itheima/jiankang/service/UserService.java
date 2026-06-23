package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.LoginRequest;
import com.itheima.jiankang.dto.ProfileRequest;
import com.itheima.jiankang.dto.RegisterRequest;
import com.itheima.jiankang.entity.User;

/**
 * 用户服务
 */
public interface UserService {

    /** 注册 */
    User register(RegisterRequest request);

    /** 登录，返回用户信息 */
    User login(LoginRequest request);

    /** 根据ID获取用户 */
    User getById(Long id);

    /** 编辑个人资料 */
    void updateProfile(Long userId, ProfileRequest request);
}
