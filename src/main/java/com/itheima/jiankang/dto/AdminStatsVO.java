package com.itheima.jiankang.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 管理员统计视图对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminStatsVO {

    /** 总用户数 */
    private long totalUsers;

    /** 今日打卡人数 */
    private long todayCheckins;

    /** 本周活跃用户数 */
    private long weeklyActiveUsers;

    /** 全站平均健康评分 */
    private BigDecimal avgHealthScore;

    /** 每日打卡人数趋势（近7天）(日期->人数) */
    private Map<String, Long> checkinTrend;

    /** 每日打卡人数趋势（近30天）(日期->人数) */
    private Map<String, Long> checkinTrend30;

    /** 心情分布 */
    private Map<String, Long> moodDistribution;

    /** 步数分布 */
    private Map<String, Long> stepsDistribution;

    /** 饮水达标率 */
    private BigDecimal waterComplianceRate;

    /** 全站平均步数 */
    private BigDecimal avgSteps;

    /** 全站平均饮水量 */
    private BigDecimal avgWater;

    /** 全站平均运动时长 */
    private BigDecimal avgExercise;

    /** 本周心情分布 */
    private Map<String, Long> weeklyMoodDistribution;
}
