package com.itheima.jiankang.service.impl;

import com.itheima.jiankang.dto.HealthScoreVO;
import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.entity.RoutineRecord;
import com.itheima.jiankang.entity.User;
import com.itheima.jiankang.service.DailyCheckinService;
import com.itheima.jiankang.service.HealthScoreService;
import com.itheima.jiankang.service.RoutineRecordService;
import com.itheima.jiankang.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * 健康评分服务 —— 6维度评分算法 (0-100分)
 *
 * 维度权重分配:
 *   体重/BMI: 20分
 *   步数:     20分
 *   饮水:     15分
 *   运动:     20分
 *   睡眠:     15分
 *   连续打卡:  10分
 */
@Service
@RequiredArgsConstructor
public class HealthScoreServiceImpl implements HealthScoreService {

    private final DailyCheckinService dailyCheckinService;
    private final RoutineRecordService routineRecordService;
    private final UserService userService;

    @Override
    public HealthScoreVO calculate(Long userId) {
        User user = userService.getById(userId);
        DailyCheckin todayCheckin = dailyCheckinService.getTodayCheckin(userId);
        int streakDays = dailyCheckinService.getStreakDays(userId);

        // 1. 体重/BMI维度 (20分) - 基于今日打卡体重或最新体重记录
        BigDecimal weightScore = calcWeightScore(todayCheckin, user);

        // 2. 步数维度 (20分) - 基于今日步数
        BigDecimal stepsScore = calcStepsScore(todayCheckin);

        // 3. 饮水维度 (15分) - 基于今日饮水
        BigDecimal waterScore = calcWaterScore(todayCheckin);

        // 4. 运动维度 (20分) - 基于今日运动
        BigDecimal exerciseScore = calcExerciseScore(todayCheckin);

        // 5. 睡眠维度 (15分) - 基于最近作息记录
        BigDecimal sleepScore = calcSleepScore(userId);

        // 6. 连续打卡维度 (10分)
        BigDecimal streakScore = calcStreakScore(streakDays);

        // 总分
        BigDecimal totalScore = weightScore.add(stepsScore).add(waterScore)
                .add(exerciseScore).add(sleepScore).add(streakScore);

        return new HealthScoreVO(
                totalScore.setScale(1, RoundingMode.HALF_UP),
                weightScore, stepsScore, waterScore,
                exerciseScore, sleepScore, streakScore
        );
    }

    /** 体重/BMI评分 (满分20) - BMI在18.5-24之间满分，偏离越远分越低 */
    private BigDecimal calcWeightScore(DailyCheckin checkin, User user) {
        if (checkin == null || checkin.getWeight() == null || user == null || user.getHeight() == null) {
            return BigDecimal.ZERO;
        }
        // BMI = 体重 / (身高(m))^2
        BigDecimal heightM = user.getHeight().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal bmi = checkin.getWeight().divide(heightM.pow(2), 2, RoundingMode.HALF_UP);

        double bmiVal = bmi.doubleValue();
        if (bmiVal >= 18.5 && bmiVal <= 24.0) {
            return BigDecimal.valueOf(20);
        } else if (bmiVal > 24.0 && bmiVal <= 28.0) {
            return BigDecimal.valueOf(15);
        } else if (bmiVal > 28.0) {
            return BigDecimal.valueOf(8);
        } else if (bmiVal >= 17.0) {
            return BigDecimal.valueOf(12);
        } else {
            return BigDecimal.valueOf(5);
        }
    }

    /** 步数评分 (满分20) - 步数≥10000满分，线性递减 */
    private BigDecimal calcStepsScore(DailyCheckin checkin) {
        if (checkin == null || checkin.getSteps() == null || checkin.getSteps() == 0) {
            return BigDecimal.ZERO;
        }
        int steps = checkin.getSteps();
        double score = Math.min(20.0, steps / 500.0); // 10000步=20分
        return BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP);
    }

    /** 饮水评分 (满分15) - 饮水≥2000满分，线性递减 */
    private BigDecimal calcWaterScore(DailyCheckin checkin) {
        if (checkin == null || checkin.getWater() == null || checkin.getWater() == 0) {
            return BigDecimal.ZERO;
        }
        int water = checkin.getWater();
        double score = Math.min(15.0, water / 133.33); // 2000ml=15分
        return BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP);
    }

    /** 运动评分 (满分20) - 运动≥30分钟满分，线性递减 */
    private BigDecimal calcExerciseScore(DailyCheckin checkin) {
        if (checkin == null || checkin.getExerciseDuration() == null || checkin.getExerciseDuration() == 0) {
            return BigDecimal.ZERO;
        }
        int duration = checkin.getExerciseDuration();
        double score = Math.min(20.0, duration / 1.5); // 30分钟=20分
        return BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP);
    }

    /** 睡眠评分 (满分15) - 7-9小时满分，偏离减分 */
    private BigDecimal calcSleepScore(Long userId) {
        List<RoutineRecord> records = routineRecordService.getRecords(userId);
        if (records == null || records.isEmpty()) return BigDecimal.ZERO;

        // 取最近7天平均睡眠
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
        double avgSleep = records.stream()
                .filter(r -> r.getRecordDate() != null && !r.getRecordDate().isBefore(sevenDaysAgo))
                .filter(r -> r.getSleepDuration() != null)
                .mapToDouble(r -> r.getSleepDuration().doubleValue())
                .average()
                .orElse(0);

        if (avgSleep == 0) return BigDecimal.ZERO;
        if (avgSleep >= 7 && avgSleep <= 9) return BigDecimal.valueOf(15);
        if (avgSleep >= 6 && avgSleep < 7 || avgSleep > 9 && avgSleep <= 10) return BigDecimal.valueOf(11);
        if (avgSleep >= 5 && avgSleep < 6 || avgSleep > 10 && avgSleep <= 11) return BigDecimal.valueOf(7);
        return BigDecimal.valueOf(3);
    }

    /** 连续打卡评分 (满分10) - 连续≥7天满分 */
    private BigDecimal calcStreakScore(int streakDays) {
        if (streakDays <= 0) return BigDecimal.ZERO;
        double score = Math.min(10.0, streakDays * 1.43); // 7天=10分
        return BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP);
    }
}
