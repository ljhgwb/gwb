package com.itheima.jiankang.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 作息饮食记录请求
 */
@Data
public class RoutineRequest {

    /** 记录日期 */
    private LocalDate recordDate;

    /** 睡眠开始时间 */
    private LocalDateTime sleepStart;

    /** 睡眠结束时间 */
    private LocalDateTime sleepEnd;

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
}
