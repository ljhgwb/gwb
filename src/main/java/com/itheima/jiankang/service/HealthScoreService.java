package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.HealthScoreVO;

/**
 * 健康评分服务
 */
public interface HealthScoreService {

    /** 计算用户健康评分（6维度，0-100） */
    HealthScoreVO calculate(Long userId);
}
