package com.itheima.jiankang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.dto.GoalRequest;
import com.itheima.jiankang.entity.HealthGoal;
import com.itheima.jiankang.exception.BusinessException;
import com.itheima.jiankang.mapper.HealthGoalMapper;
import com.itheima.jiankang.service.HealthGoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 健康目标服务实现
 */
@Service
@RequiredArgsConstructor
public class HealthGoalServiceImpl implements HealthGoalService {

    private static final List<String> VALID_TYPES = Arrays.asList(
            "weight", "steps", "water", "exercise", "sleep"
    );

    private final HealthGoalMapper healthGoalMapper;

    @Override
    public void setGoal(Long userId, GoalRequest request) {
        if (!VALID_TYPES.contains(request.getGoalType())) {
            throw new BusinessException(400, "无效的目标类型，支持: weight/steps/water/exercise/sleep");
        }

        // 查询是否已存在
        LambdaQueryWrapper<HealthGoal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthGoal::getUserId, userId)
               .eq(HealthGoal::getGoalType, request.getGoalType());
        HealthGoal existing = healthGoalMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setGoalValue(request.getGoalValue());
            healthGoalMapper.updateById(existing);
        } else {
            HealthGoal goal = new HealthGoal();
            goal.setUserId(userId);
            goal.setGoalType(request.getGoalType());
            goal.setGoalValue(request.getGoalValue());
            healthGoalMapper.insert(goal);
        }
    }

    @Override
    public List<HealthGoal> getGoals(Long userId) {
        LambdaQueryWrapper<HealthGoal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HealthGoal::getUserId, userId);
        return healthGoalMapper.selectList(wrapper);
    }
}
