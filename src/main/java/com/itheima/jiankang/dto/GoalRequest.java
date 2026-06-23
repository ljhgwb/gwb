package com.itheima.jiankang.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 健康目标设置请求
 */
@Data
public class GoalRequest {

    /** 目标类型: weight/steps/water/exercise/sleep */
    private String goalType;

    /** 目标值 */
    private BigDecimal goalValue;
}
