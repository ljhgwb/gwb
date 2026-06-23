package com.itheima.jiankang.service.impl;

import com.itheima.jiankang.dto.DailyReportVO;
import com.itheima.jiankang.dto.HealthScoreVO;
import com.itheima.jiankang.dto.WeeklyReportVO;
import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.entity.RoutineRecord;
import com.itheima.jiankang.entity.WeightRecord;
import com.itheima.jiankang.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 健康周报服务
 */
@Service
@RequiredArgsConstructor
public class WeeklyReportServiceImpl implements WeeklyReportService {

    private final DailyCheckinService dailyCheckinService;
    private final WeightRecordService weightRecordService;
    private final RoutineRecordService routineRecordService;
    private final HealthScoreService healthScoreService;
    private final AchievementService achievementService;

    @Override
    public WeeklyReportVO generate(Long userId) {
        // 计算本周一 ~ 本周日
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        // 获取本周打卡记录
        List<DailyCheckin> weekCheckins = dailyCheckinService.getByDateRange(userId, weekStart, weekEnd);

        // 打卡天数
        int checkinDays = weekCheckins.size();

        // 平均步数
        BigDecimal avgSteps = weekCheckins.stream()
                .filter(c -> c.getSteps() != null && c.getSteps() > 0)
                .map(c -> BigDecimal.valueOf(c.getSteps()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long stepsCount = weekCheckins.stream().filter(c -> c.getSteps() != null && c.getSteps() > 0).count();
        avgSteps = stepsCount > 0
                ? avgSteps.divide(BigDecimal.valueOf(stepsCount), 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 平均饮水
        BigDecimal avgWater = weekCheckins.stream()
                .filter(c -> c.getWater() != null && c.getWater() > 0)
                .map(c -> BigDecimal.valueOf(c.getWater()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long waterCount = weekCheckins.stream().filter(c -> c.getWater() != null && c.getWater() > 0).count();
        avgWater = waterCount > 0
                ? avgWater.divide(BigDecimal.valueOf(waterCount), 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 平均运动时长
        BigDecimal avgExercise = weekCheckins.stream()
                .filter(c -> c.getExerciseDuration() != null && c.getExerciseDuration() > 0)
                .map(c -> BigDecimal.valueOf(c.getExerciseDuration()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long exerciseCount = weekCheckins.stream()
                .filter(c -> c.getExerciseDuration() != null && c.getExerciseDuration() > 0).count();
        avgExercise = exerciseCount > 0
                ? avgExercise.divide(BigDecimal.valueOf(exerciseCount), 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 平均睡眠
        List<RoutineRecord> allRoutines = routineRecordService.getRecords(userId);
        List<RoutineRecord> weekRoutines = (allRoutines != null ? allRoutines : Collections.<RoutineRecord>emptyList()).stream()
                .filter(r -> r.getRecordDate() != null
                        && !r.getRecordDate().isBefore(weekStart)
                        && !r.getRecordDate().isAfter(weekEnd))
                .collect(Collectors.toList());
        BigDecimal avgSleep = weekRoutines.stream()
                .filter(r -> r.getSleepDuration() != null)
                .map(RoutineRecord::getSleepDuration)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long sleepCount = weekRoutines.stream().filter(r -> r.getSleepDuration() != null).count();
        avgSleep = sleepCount > 0
                ? avgSleep.divide(BigDecimal.valueOf(sleepCount), 1, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 步数趋势 (日期->步数)
        Map<String, Integer> stepsTrend = new LinkedHashMap<>();
        for (LocalDate d = weekStart; !d.isAfter(weekEnd); d = d.plusDays(1)) {
            final LocalDate date = d;
            Integer steps = weekCheckins.stream()
                    .filter(c -> c.getCheckinDate().equals(date) && c.getSteps() != null)
                    .map(DailyCheckin::getSteps)
                    .findFirst().orElse(0);
            stepsTrend.put(d.toString(), steps);
        }

        // 体重趋势
        Map<String, BigDecimal> weightTrend = new LinkedHashMap<>();
        for (LocalDate d = weekStart; !d.isAfter(weekEnd); d = d.plusDays(1)) {
            final LocalDate date = d;
            BigDecimal weight = weekCheckins.stream()
                    .filter(c -> c.getCheckinDate().equals(date) && c.getWeight() != null)
                    .map(DailyCheckin::getWeight)
                    .findFirst().orElse(null);
            if (weight != null) {
                weightTrend.put(d.toString(), weight);
            }
        }

        // 健康评分
        HealthScoreVO healthScore = healthScoreService.calculate(userId);

        // 检查新成就
        List<String> newAchievements = achievementService.checkAndUnlock(userId);

        // 生成健康建议
        List<String> suggestions = generateSuggestions(healthScore, avgSteps, avgWater, avgExercise, avgSleep, checkinDays);

        // 构建每日详细数据
        String[] weekDayNames = {"一", "二", "三", "四", "五", "六", "日"};
        List<DailyReportVO> dailyRecords = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = weekStart.plusDays(i);
            final LocalDate date = d;
            DailyCheckin ci = weekCheckins.stream()
                    .filter(c -> c.getCheckinDate().equals(date))
                    .findFirst().orElse(null);
            RoutineRecord sd = weekRoutines.stream()
                    .filter(r -> r.getRecordDate() != null && r.getRecordDate().equals(date))
                    .findFirst().orElse(null);

            DailyReportVO dr = new DailyReportVO();
            dr.setDate(d.toString());
            dr.setWeekday(weekDayNames[i]);
            dr.setChecked(ci != null);
            dr.setExercise(ci != null && ci.getExerciseDuration() != null ? ci.getExerciseDuration() : 0);
            dr.setWater(ci != null && ci.getWater() != null ? ci.getWater() : 0);
            dr.setSteps(ci != null && ci.getSteps() != null ? ci.getSteps() : 0);
            dr.setMood(ci != null ? ci.getMood() : null);
            dr.setSleepHours(sd != null ? sd.getSleepDuration() : null);
            dr.setSleepQuality(sd != null ? calculateSleepQuality(sd.getSleepDuration()) : null);
            dailyRecords.add(dr);
        }

        return new WeeklyReportVO(
                weekStart, weekEnd, checkinDays,
                avgSteps, avgWater, avgExercise, avgSleep,
                stepsTrend, weightTrend,
                healthScore, newAchievements, suggestions,
                dailyRecords
        );
    }

    private List<String> generateSuggestions(HealthScoreVO score, BigDecimal avgSteps,
                                              BigDecimal avgWater, BigDecimal avgExercise,
                                              BigDecimal avgSleep, int checkinDays) {
        List<String> suggestions = new ArrayList<>();

        if (score.getWeightScore().compareTo(BigDecimal.valueOf(15)) < 0) {
            suggestions.add("建议关注体重管理，保持BMI在18.5-24之间。");
        }
        if (score.getStepsScore().compareTo(BigDecimal.valueOf(10)) < 0) {
            suggestions.add("每日步行量偏低，建议每天至少走8000步。");
        }
        if (score.getWaterScore().compareTo(BigDecimal.valueOf(10)) < 0) {
            suggestions.add("饮水量不足，建议每日饮水2000ml左右。");
        }
        if (score.getExerciseScore().compareTo(BigDecimal.valueOf(10)) < 0) {
            suggestions.add("运动量不足，建议每天至少运动30分钟。");
        }
        if (score.getSleepScore().compareTo(BigDecimal.valueOf(10)) < 0) {
            suggestions.add("睡眠质量需要改善，建议保持7-9小时睡眠。");
        }
        if (checkinDays < 5) {
            suggestions.add("本周打卡天数较少，坚持每天打卡记录有助于养成健康习惯。");
        }
        if (suggestions.isEmpty()) {
            suggestions.add("做得很好！继续保持当前的健康生活方式。");
        }
        return suggestions;
    }

    /**
     * 根据睡眠时长计算睡眠质量
     */
    private String calculateSleepQuality(BigDecimal sleepDuration) {
        if (sleepDuration == null) return null;
        double hours = sleepDuration.doubleValue();
        if (hours >= 9) return "excellent";
        if (hours >= 7) return "good";
        if (hours >= 6) return "normal";
        if (hours >= 4) return "poor";
        return "veryPoor";
    }
}
