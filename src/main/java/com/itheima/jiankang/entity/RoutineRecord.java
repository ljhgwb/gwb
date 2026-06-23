package com.itheima.jiankang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作息饮食记录实体
 */
@Data
@TableName("routine_record")
public class RoutineRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 记录日期 */
    private LocalDate recordDate;

    /** 睡眠开始时间 */
    private LocalDateTime sleepStart;

    /** 睡眠结束时间 */
    private LocalDateTime sleepEnd;

    /** 睡眠时长(小时，自动计算) */
    private BigDecimal sleepDuration;

    /** 早餐 */
    private String breakfast;

    /** 午餐 */
    private String lunch;

    /** 晚餐 */
    private String dinner;

    /** 零食/加餐 */
    private String snack;

    /** 备注 */
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
