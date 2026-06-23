package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.GoalRequest;
import com.itheima.jiankang.entity.HealthGoal;

import java.util.List;

/**
 * 健康目标服务
 */
public interface HealthGoalService {

    /** 设置/更新目标 */
    void setGoal(Long userId, GoalRequest request);

    /** 获取用户所有目标 */
    List<HealthGoal> getGoals(Long userId);
}
