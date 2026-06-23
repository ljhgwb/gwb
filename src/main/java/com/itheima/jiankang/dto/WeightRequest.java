package com.itheima.jiankang.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 体重记录请求
 */
@Data
public class WeightRequest {

    /** 记录日期 */
    private LocalDate recordDate;

    /** 体重(kg) */
    private BigDecimal weight;

    /** 备注 */
    private String note;
}
