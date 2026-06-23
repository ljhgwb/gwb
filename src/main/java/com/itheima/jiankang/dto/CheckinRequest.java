package com.itheima.jiankang.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 每日打卡请求
 */
@Data
public class CheckinRequest {

    /** 打卡日期 */
    private LocalDate checkinDate;

    /** 心情 */
    private String mood;

    /** 运动类型 */
    private String exerciseType;

    /** 运动时长(分钟) */
    private Integer exerciseDuration;

    /** 饮水量(ml) */
    private Integer water;

    /** 步数 */
    private Integer steps;

    /** 体重(kg) */
    private BigDecimal weight;
}
