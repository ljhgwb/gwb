package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.GoalRequest;
import com.itheima.jiankang.entity.HealthGoal;
import com.itheima.jiankang.service.HealthGoalService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康目标控制器
 */
@RestController
@RequestMapping("/api/goal")
@RequiredArgsConstructor
public class HealthGoalController {

    private final HealthGoalService healthGoalService;

    /** 设置/更新目标 */
    @PostMapping
    public Result<Void> setGoal(@RequestBody GoalRequest request, HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        healthGoalService.setGoal(userId, request);
        return Result.success("目标设置成功", null);
    }

    /** 获取所有目标 */
    @GetMapping
    public Result<List<HealthGoal>> getGoals(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(healthGoalService.getGoals(userId));
    }
}
