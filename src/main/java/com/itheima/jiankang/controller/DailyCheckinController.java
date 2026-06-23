package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.CheckinRequest;
import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.service.AchievementService;
import com.itheima.jiankang.service.DailyCheckinService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 每日打卡控制器
 */
@RestController
@RequestMapping("/api/checkin")
@RequiredArgsConstructor
public class DailyCheckinController {

    private final DailyCheckinService dailyCheckinService;
    private final AchievementService achievementService;

    /** 打卡 */
    @PostMapping
    public Result<Map<String, Object>> checkin(@RequestBody CheckinRequest request, HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        DailyCheckin checkin = dailyCheckinService.checkin(userId, request);

        // 打卡后检查成就
        List<String> newAchievements = achievementService.checkAfterCheckin(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("checkin", checkin);
        result.put("newAchievements", newAchievements);
        result.put("streakDays", dailyCheckinService.getStreakDays(userId));
        return Result.success(result);
    }

    /** 获取今日打卡 */
    @GetMapping("/today")
    public Result<DailyCheckin> getToday(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(dailyCheckinService.getTodayCheckin(userId));
    }

    /** 获取打卡历史 */
    @GetMapping("/history")
    public Result<List<DailyCheckin>> getHistory(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        LocalDate start = startDate != null ? LocalDate.parse(startDate) : null;
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : null;
        return Result.success(dailyCheckinService.getHistory(userId, start, end));
    }

    /** 获取连续打卡天数 */
    @GetMapping("/streak")
    public Result<Integer> getStreak(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(dailyCheckinService.getStreakDays(userId));
    }

    /** 获取打卡统计数据 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        
        // 获取历史记录用于统计
        List<DailyCheckin> history = dailyCheckinService.getHistory(userId, null, null);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCheckins", history.size());
        stats.put("currentStreak", dailyCheckinService.getStreakDays(userId));
        
        // 计算累计步数、饮水量、运动时长
        int totalSteps = history.stream().mapToInt(c -> c.getSteps() != null ? c.getSteps() : 0).sum();
        int totalWater = history.stream().mapToInt(c -> c.getWater() != null ? c.getWater() : 0).sum();
        int totalExercise = history.stream().mapToInt(c -> c.getExerciseDuration() != null ? c.getExerciseDuration() : 0).sum();
        
        stats.put("totalSteps", totalSteps);
        stats.put("totalWater", totalWater);
        stats.put("totalExercise", totalExercise);
        
        return Result.success(stats);
    }
}
