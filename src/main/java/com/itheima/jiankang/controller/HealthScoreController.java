package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.HealthScoreVO;
import com.itheima.jiankang.service.AchievementService;
import com.itheima.jiankang.service.HealthScoreService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 健康评分控制器
 */
@RestController
@RequestMapping("/api/score")
@RequiredArgsConstructor
public class HealthScoreController {

    private final HealthScoreService healthScoreService;
    private final AchievementService achievementService;

    /** 获取健康评分 */
    @GetMapping
    public Result<HealthScoreVO> getScore(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        HealthScoreVO score = healthScoreService.calculate(userId);

        // 检查评分相关成就
        achievementService.checkAfterScore(userId, score.getTotalScore().intValue());

        return Result.success(score);
    }
}
