package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.WeeklyReportVO;

/**
 * 健康周报服务
 */
public interface WeeklyReportService {

    /** 生成用户健康周报 */
    WeeklyReportVO generate(Long userId);
}
