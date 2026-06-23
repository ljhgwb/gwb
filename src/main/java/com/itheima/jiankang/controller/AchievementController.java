package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.entity.Achievement;
import com.itheima.jiankang.service.AchievementService;
import com.itheima.jiankang.service.impl.AchievementServiceImpl;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 成就控制器
 */
@RestController
@RequestMapping("/api/achievement")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    /** 获取用户成就列表（含全部12种状态） */
    @GetMapping
    public Result<List<Map<String, Object>>> getAchievements(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        List<Achievement> unlocked = achievementService.getUserAchievements(userId);
        Set<String> unlockedTypes = new HashSet<>();
        for (Achievement a : unlocked) {
            unlockedTypes.add(a.getAchievementType());
        }

        // 构建完整成就列表（12种）
        List<Map<String, Object>> result = new ArrayList<>();
        String[] allTypes = {
            "FIRST_CHECKIN", "STREAK_7", "STREAK_30", "STREAK_100",
            "WEIGHT_GOAL", "STEPS_MASTER", "WATER_MASTER", "EXERCISE_MASTER",
            "SLEEP_MASTER", "PERFECT_DAY", "SCORE_90", "MEMBER_30"
        };
        String[] allIcons = {
            "🎯", "🔥", "🔥🔥", "👑",
            "⚖️", "👟", "💧", "💪",
            "😴", "⭐", "🏆", "📅"
        };

        for (int i = 0; i < allTypes.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", allTypes[i]);
            item.put("name", AchievementServiceImpl.getAchievementName(allTypes[i]));
            item.put("icon", allIcons[i]);
            item.put("unlocked", unlockedTypes.contains(allTypes[i]));
            result.add(item);
        }

        return Result.success(result);
    }
}
