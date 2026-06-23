package com.itheima.jiankang.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 健康周报视图对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyReportVO {

    /** 周起始日期 */
    private LocalDate weekStart;

    /** 周结束日期 */
    private LocalDate weekEnd;

    /** 本周打卡天数 */
    private int checkinDays;

    /** 平均步数 */
    private BigDecimal avgSteps;

    /** 平均饮水量 */
    private BigDecimal avgWater;

    /** 平均运动时长 */
    private BigDecimal avgExercise;

    /** 平均睡眠时长 */
    private BigDecimal avgSleep;

    /** 步数趋势 (日期->步数) */
    private Map<String, Integer> stepsTrend;

    /** 体重趋势 (日期->体重) */
    private Map<String, BigDecimal> weightTrend;

    /** 健康评分 */
    private HealthScoreVO healthScore;

    /** 本周成就 */
    private List<String> newAchievements;

    /** 健康建议 */
    private List<String> suggestions;

    /** 每日详细数据 */
    private List<DailyReportVO> dailyRecords;
}
