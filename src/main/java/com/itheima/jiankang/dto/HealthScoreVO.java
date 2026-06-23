package com.itheima.jiankang.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 健康评分视图对象
 */
@Data
@AllArgsConstructor
public class HealthScoreVO {

    /** 总分 (0-100) */
    private BigDecimal totalScore;

    /** 体重/BMI维度得分 */
    private BigDecimal weightScore;

    /** 步数维度得分 */
    private BigDecimal stepsScore;

    /** 饮水维度得分 */
    private BigDecimal waterScore;

    /** 运动维度得分 */
    private BigDecimal exerciseScore;

    /** 睡眠维度得分 */
    private BigDecimal sleepScore;

    /** 连续打卡维度得分 */
    private BigDecimal streakScore;
}
