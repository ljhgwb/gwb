package com.itheima.jiankang.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DailyReportVO {

    private String date;
    private String weekday;
    private boolean checked;
    private int exercise;
    private int water;
    private int steps;
    private String mood;
    private BigDecimal sleepHours;
    private String sleepQuality;
}