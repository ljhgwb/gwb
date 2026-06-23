package com.itheima.jiankang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 每日打卡实体
 */
@Data
@TableName("daily_checkin")
public class DailyCheckin {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 打卡日期 */
    private LocalDate checkinDate;

    /** 心情: happy/normal/sad/angry */
    private String mood;

    /** 运动类型: running/walking/cycling/swimming/yoga/gym/other */
    private String exerciseType;

    /** 运动时长(分钟) */
    private Integer exerciseDuration;

    /** 饮水量(ml) */
    private Integer water;

    /** 步数 */
    private Integer steps;

    /** 体重(kg) */
    private BigDecimal weight;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
