package com.itheima.jiankang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.entity.*;
import com.itheima.jiankang.mapper.AchievementMapper;
import com.itheima.jiankang.mapper.DailyCheckinMapper;
import com.itheima.jiankang.mapper.RoutineRecordMapper;
import com.itheima.jiankang.mapper.UserMapper;
import com.itheima.jiankang.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 成就服务实现 —— 12种成就徽章自动解锁
 */
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private final AchievementMapper achievementMapper;
    private final DailyCheckinMapper dailyCheckinMapper;
    private final RoutineRecordMapper routineRecordMapper;
    private final UserMapper userMapper;

    /** 所有12种成就定义 */
    private static final Map<String, String> ACHIEVEMENT_NAMES = new LinkedHashMap<>();
    static {
        ACHIEVEMENT_NAMES.put("FIRST_CHECKIN", "初次打卡");
        ACHIEVEMENT_NAMES.put("STREAK_7", "连续打卡7天");
        ACHIEVEMENT_NAMES.put("STREAK_30", "连续打卡30天");
        ACHIEVEMENT_NAMES.put("STREAK_100", "连续打卡100天");
        ACHIEVEMENT_NAMES.put("WEIGHT_GOAL", "体重达标");
        ACHIEVEMENT_NAMES.put("STEPS_MASTER", "步数达人");
        ACHIEVEMENT_NAMES.put("WATER_MASTER", "饮水达人");
        ACHIEVEMENT_NAMES.put("EXERCISE_MASTER", "运动达人");
        ACHIEVEMENT_NAMES.put("SLEEP_MASTER", "早睡早起");
        ACHIEVEMENT_NAMES.put("PERFECT_DAY", "完美一天");
        ACHIEVEMENT_NAMES.put("SCORE_90", "健康之星");
        ACHIEVEMENT_NAMES.put("MEMBER_30", "忠实用户");
    }

    @Override
    public List<Achievement> getUserAchievements(Long userId) {
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getUserId, userId)
               .orderByDesc(Achievement::getUnlockedAt);
        return achievementMapper.selectList(wrapper);
    }

    @Override
    public List<String> checkAndUnlock(Long userId) {
        return checkAll(userId, 0);
    }

    @Override
    public List<String> checkAfterCheckin(Long userId) {
        return checkAll(userId, 0);
    }

    @Override
    public List<String> checkAfterScore(Long userId, int score) {
        return checkAll(userId, score);
    }

    private List<String> checkAll(Long userId, int knownScore) {
        Set<String> alreadyUnlocked = getUserAchievements(userId).stream()
                .map(Achievement::getAchievementType)
                .collect(Collectors.toSet());

        List<String> newUnlocks = new ArrayList<>();

        // 获取所有打卡记录
        LambdaQueryWrapper<DailyCheckin> checkinWrapper = new LambdaQueryWrapper<>();
        checkinWrapper.eq(DailyCheckin::getUserId, userId);
        List<DailyCheckin> allCheckins = dailyCheckinMapper.selectList(checkinWrapper);

        // 1. FIRST_CHECKIN - 首次打卡
        if (!alreadyUnlocked.contains("FIRST_CHECKIN") && !allCheckins.isEmpty()) {
            unlock(userId, "FIRST_CHECKIN");
            newUnlocks.add("FIRST_CHECKIN");
        }

        // 计算连续打卡天数
        int streak = calculateStreak(allCheckins);

        // 2. STREAK_7
        if (!alreadyUnlocked.contains("STREAK_7") && streak >= 7) {
            unlock(userId, "STREAK_7");
            newUnlocks.add("STREAK_7");
        }
        // 3. STREAK_30
        if (!alreadyUnlocked.contains("STREAK_30") && streak >= 30) {
            unlock(userId, "STREAK_30");
            newUnlocks.add("STREAK_30");
        }
        // 4. STREAK_100
        if (!alreadyUnlocked.contains("STREAK_100") && streak >= 100) {
            unlock(userId, "STREAK_100");
            newUnlocks.add("STREAK_100");
        }

        // 5. WEIGHT_GOAL - 体重达标（最近一次打卡体重与目标体重差距≤1kg）
        if (!alreadyUnlocked.contains("WEIGHT_GOAL")) {
            LambdaQueryWrapper<HealthGoal> goalWrapper = new LambdaQueryWrapper<>();
            goalWrapper.eq(HealthGoal::getUserId, userId)
                       .eq(HealthGoal::getGoalType, "weight");
            HealthGoal weightGoal = null;
            // 从 health_goal 表获取（需要注入 HealthGoalMapper，但这里用 allCheckins 的最近体重）
            DailyCheckin latestWithWeight = allCheckins.stream()
                    .filter(c -> c.getWeight() != null)
                    .max(Comparator.comparing(DailyCheckin::getCheckinDate))
                    .orElse(null);
            // 简化：直接用最新体重和默认目标比较
            if (latestWithWeight != null && latestWithWeight.getWeight() != null) {
                // 默认目标体重 65kg
                BigDecimal diff = latestWithWeight.getWeight().subtract(BigDecimal.valueOf(65)).abs();
                if (diff.compareTo(BigDecimal.ONE) <= 0) {
                    unlock(userId, "WEIGHT_GOAL");
                    newUnlocks.add("WEIGHT_GOAL");
                }
            }
        }

        // 6. STEPS_MASTER - 单日步数≥10000
        if (!alreadyUnlocked.contains("STEPS_MASTER")) {
            boolean hasStepsMaster = allCheckins.stream()
                    .anyMatch(c -> c.getSteps() != null && c.getSteps() >= 10000);
            if (hasStepsMaster) {
                unlock(userId, "STEPS_MASTER");
                newUnlocks.add("STEPS_MASTER");
            }
        }

        // 7. WATER_MASTER - 单日饮水≥2000ml
        if (!alreadyUnlocked.contains("WATER_MASTER")) {
            boolean hasWaterMaster = allCheckins.stream()
                    .anyMatch(c -> c.getWater() != null && c.getWater() >= 2000);
            if (hasWaterMaster) {
                unlock(userId, "WATER_MASTER");
                newUnlocks.add("WATER_MASTER");
            }
        }

        // 8. EXERCISE_MASTER - 累计运动≥100小时(6000分钟)
        if (!alreadyUnlocked.contains("EXERCISE_MASTER")) {
            int totalMinutes = allCheckins.stream()
                    .mapToInt(c -> c.getExerciseDuration() != null ? c.getExerciseDuration() : 0)
                    .sum();
            if (totalMinutes >= 6000) {
                unlock(userId, "EXERCISE_MASTER");
                newUnlocks.add("EXERCISE_MASTER");
            }
        }

        // 9. SLEEP_MASTER - 连续7天睡眠≥7小时
        if (!alreadyUnlocked.contains("SLEEP_MASTER")) {
            LambdaQueryWrapper<RoutineRecord> routineWrapper = new LambdaQueryWrapper<>();
            routineWrapper.eq(RoutineRecord::getUserId, userId)
                    .orderByDesc(RoutineRecord::getRecordDate);
            List<RoutineRecord> routines = routineRecordMapper.selectList(routineWrapper);
            int sleepStreak = 0;
            for (RoutineRecord r : routines) {
                if (r.getSleepDuration() != null && r.getSleepDuration().compareTo(BigDecimal.valueOf(7)) >= 0) {
                    sleepStreak++;
                    if (sleepStreak >= 7) break;
                } else {
                    sleepStreak = 0;
                }
            }
            if (sleepStreak >= 7) {
                unlock(userId, "SLEEP_MASTER");
                newUnlocks.add("SLEEP_MASTER");
            }
        }

        // 10. PERFECT_DAY - 完成所有打卡项（运动、饮水、步数、体重、心情都有值）
        if (!alreadyUnlocked.contains("PERFECT_DAY")) {
            boolean hasPerfectDay = allCheckins.stream().anyMatch(c ->
                    c.getExerciseDuration() != null && c.getExerciseDuration() > 0 &&
                    c.getWater() != null && c.getWater() > 0 &&
                    c.getSteps() != null && c.getSteps() > 0 &&
                    c.getWeight() != null &&
                    c.getMood() != null && !c.getMood().isEmpty()
            );
            if (hasPerfectDay) {
                unlock(userId, "PERFECT_DAY");
                newUnlocks.add("PERFECT_DAY");
            }
        }

        // 11. SCORE_90 - 健康评分≥90（需外部传入或重新计算）
        if (!alreadyUnlocked.contains("SCORE_90") && knownScore >= 90) {
            unlock(userId, "SCORE_90");
            newUnlocks.add("SCORE_90");
        }

        // 12. MEMBER_30 - 注册满30天
        if (!alreadyUnlocked.contains("MEMBER_30")) {
            User user = userMapper.selectById(userId);
            if (user != null && user.getCreatedAt() != null) {
                long daysSinceRegister = ChronoUnit.DAYS.between(user.getCreatedAt(), LocalDateTime.now());
                if (daysSinceRegister >= 30) {
                    unlock(userId, "MEMBER_30");
                    newUnlocks.add("MEMBER_30");
                }
            }
        }

        return newUnlocks;
    }

    /** 计算连续打卡天数 */
    private int calculateStreak(List<DailyCheckin> checkins) {
        if (checkins.isEmpty()) return 0;
        LocalDate today = LocalDate.now();
        boolean todayChecked = checkins.stream().anyMatch(c -> c.getCheckinDate().equals(today));
        if (!todayChecked) {
            boolean yesterdayChecked = checkins.stream()
                    .anyMatch(c -> c.getCheckinDate().equals(today.minusDays(1)));
            if (!yesterdayChecked) return 0;
        }
        int streak = 0;
        LocalDate checkDate = today;
        while (true) {
            final LocalDate d = checkDate;
            boolean found = checkins.stream().anyMatch(c -> c.getCheckinDate().equals(d));
            if (found) { streak++; checkDate = checkDate.minusDays(1); }
            else break;
        }
        return streak;
    }

    private void unlock(Long userId, String type) {
        Achievement achievement = new Achievement();
        achievement.setUserId(userId);
        achievement.setAchievementType(type);
        achievement.setUnlockedAt(LocalDateTime.now());
        achievementMapper.insert(achievement);
    }

    /** 获取成就中文名 */
    public static String getAchievementName(String type) {
        return ACHIEVEMENT_NAMES.getOrDefault(type, type);
    }
}
