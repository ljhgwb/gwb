package com.itheima.jiankang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.AdminStatsVO;
import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.entity.User;
import com.itheima.jiankang.mapper.DailyCheckinMapper;
import com.itheima.jiankang.mapper.UserMapper;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理员后台控制器
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final DailyCheckinMapper dailyCheckinMapper;

    /** 检查是否是管理员 */
    private boolean isAdmin(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return false;
        User user = userMapper.selectById(userId);
        return user != null && "ADMIN".equals(user.getRole());
    }

    /** 获取用户总数（公开接口，所有登录用户可见） */
    @GetMapping("/total-users")
    public Result<Long> getTotalUsers() {
        long totalUsers = userMapper.selectCount(null);
        return Result.success(totalUsers);
    }

    /** 获取用户列表（分页） */
    @GetMapping("/users")
    public Result<Map<String, Object>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无管理员权限");

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> pageResult = userMapper.selectPage(new Page<>(page, size), wrapper);

        // 移除密码
        pageResult.getRecords().forEach(u -> u.setPassword(null));

        Map<String, Object> result = new HashMap<>();
        result.put("records", pageResult.getRecords());
        result.put("total", pageResult.getTotal());
        result.put("current", pageResult.getCurrent());
        result.put("pages", pageResult.getPages());
        return Result.success(result);
    }

    /** 全站统计 */
    @GetMapping("/stats")
    public Result<AdminStatsVO> getStats(HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无管理员权限");

        long totalUsers = userMapper.selectCount(null);

        LambdaQueryWrapper<DailyCheckin> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(DailyCheckin::getCheckinDate, LocalDate.now());
        long todayCheckins = dailyCheckinMapper.selectCount(todayWrapper);

        LocalDate weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        LambdaQueryWrapper<DailyCheckin> weekWrapper = new LambdaQueryWrapper<>();
        weekWrapper.ge(DailyCheckin::getCheckinDate, weekStart);
        List<DailyCheckin> weekCheckins = dailyCheckinMapper.selectList(weekWrapper);
        long weeklyActiveUsers = weekCheckins.stream()
                .map(DailyCheckin::getUserId)
                .distinct().count();

        // 最近7天打卡趋势
        Map<String, Long> checkinTrend = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LambdaQueryWrapper<DailyCheckin> dateWrapper = new LambdaQueryWrapper<>();
            dateWrapper.eq(DailyCheckin::getCheckinDate, date);
            checkinTrend.put(date.toString(), dailyCheckinMapper.selectCount(dateWrapper));
        }

        // 最近30天打卡趋势
        Map<String, Long> checkinTrend30 = new LinkedHashMap<>();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LambdaQueryWrapper<DailyCheckin> dateWrapper = new LambdaQueryWrapper<>();
            dateWrapper.eq(DailyCheckin::getCheckinDate, date);
            checkinTrend30.put(date.toString(), dailyCheckinMapper.selectCount(dateWrapper));
        }

        // 本周心情分布
        Map<String, Long> moodDistribution = weekCheckins.stream()
                .filter(c -> c.getMood() != null)
                .collect(Collectors.groupingBy(DailyCheckin::getMood, Collectors.counting()));

        // 全站最近30天打卡用于分布统计
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        LambdaQueryWrapper<DailyCheckin> monthWrapper = new LambdaQueryWrapper<>();
        monthWrapper.ge(DailyCheckin::getCheckinDate, thirtyDaysAgo);
        List<DailyCheckin> monthCheckins = dailyCheckinMapper.selectList(monthWrapper);

        // 步数分布
        Map<String, Long> stepsDistribution = new LinkedHashMap<>();
        stepsDistribution.put("<5000", 0L);
        stepsDistribution.put("5000-8000", 0L);
        stepsDistribution.put("8000-10000", 0L);
        stepsDistribution.put("10000+", 0L);
        for (DailyCheckin c : monthCheckins) {
            if (c.getSteps() == null) continue;
            int s = c.getSteps();
            if (s < 5000) stepsDistribution.merge("<5000", 1L, Long::sum);
            else if (s < 8000) stepsDistribution.merge("5000-8000", 1L, Long::sum);
            else if (s < 10000) stepsDistribution.merge("8000-10000", 1L, Long::sum);
            else stepsDistribution.merge("10000+", 1L, Long::sum);
        }

        // 饮水达标率（>=8杯）
        long waterTotal = monthCheckins.stream().filter(c -> c.getWater() != null).count();
        long waterQualified = monthCheckins.stream().filter(c -> c.getWater() != null && c.getWater() >= 8).count();
        BigDecimal waterComplianceRate = waterTotal > 0
                ? BigDecimal.valueOf(waterQualified * 100.0 / waterTotal).setScale(1, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 平均值
        BigDecimal avgSteps = monthCheckins.stream()
                .filter(c -> c.getSteps() != null)
                .map(c -> BigDecimal.valueOf(c.getSteps()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long stepsCount = monthCheckins.stream().filter(c -> c.getSteps() != null).count();
        avgSteps = stepsCount > 0
                ? avgSteps.divide(BigDecimal.valueOf(stepsCount), 0, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal avgWater = monthCheckins.stream()
                .filter(c -> c.getWater() != null)
                .map(c -> BigDecimal.valueOf(c.getWater()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long waterCount = monthCheckins.stream().filter(c -> c.getWater() != null).count();
        avgWater = waterCount > 0
                ? avgWater.divide(BigDecimal.valueOf(waterCount), 1, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal avgExercise = monthCheckins.stream()
                .filter(c -> c.getExerciseDuration() != null)
                .map(c -> BigDecimal.valueOf(c.getExerciseDuration()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long exCount = monthCheckins.stream().filter(c -> c.getExerciseDuration() != null).count();
        avgExercise = exCount > 0
                ? avgExercise.divide(BigDecimal.valueOf(exCount), 0, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 全站30天心情分布
        Map<String, Long> weeklyMoodDistribution = monthCheckins.stream()
                .filter(c -> c.getMood() != null)
                .collect(Collectors.groupingBy(DailyCheckin::getMood, Collectors.counting()));

        // 平均健康评分
        long totalCheckinsAll = monthCheckins.size();
        BigDecimal avgHealthScore = totalCheckinsAll > 0
                ? BigDecimal.valueOf(
                        monthCheckins.stream().mapToDouble(c -> {
                            double score = 0;
                            if (c.getSteps() != null) score += Math.min(25, c.getSteps() / 400.0);
                            if (c.getWater() != null) score += Math.min(25, c.getWater() / 0.32);
                            if (c.getExerciseDuration() != null) score += Math.min(25, c.getExerciseDuration() / 2.4);
                            if (c.getMood() != null && "happy".equals(c.getMood())) score += 15;
                            else if (c.getMood() != null && "normal".equals(c.getMood())) score += 10;
                            score += 10;
                            return score;
                        }).average().orElse(0)
                ).setScale(1, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        AdminStatsVO vo = new AdminStatsVO();
        vo.setTotalUsers(totalUsers);
        vo.setTodayCheckins(todayCheckins);
        vo.setWeeklyActiveUsers(weeklyActiveUsers);
        vo.setAvgHealthScore(avgHealthScore);
        vo.setCheckinTrend(checkinTrend);
        vo.setCheckinTrend30(checkinTrend30);
        vo.setMoodDistribution(moodDistribution);
        vo.setStepsDistribution(stepsDistribution);
        vo.setWaterComplianceRate(waterComplianceRate);
        vo.setAvgSteps(avgSteps);
        vo.setAvgWater(avgWater);
        vo.setAvgExercise(avgExercise);
        vo.setWeeklyMoodDistribution(weeklyMoodDistribution);
        return Result.success(vo);
    }

    /** 删除用户 */
    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return Result.forbidden("无管理员权限");
        userMapper.deleteById(id);
        return Result.success("删除成功", null);
    }
}
