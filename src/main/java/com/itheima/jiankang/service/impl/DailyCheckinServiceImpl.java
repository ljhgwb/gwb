package com.itheima.jiankang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.dto.CheckinRequest;
import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.exception.BusinessException;
import com.itheima.jiankang.mapper.DailyCheckinMapper;
import com.itheima.jiankang.service.DailyCheckinService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日打卡服务实现
 */
@Service
@RequiredArgsConstructor
public class DailyCheckinServiceImpl implements DailyCheckinService {

    private final DailyCheckinMapper dailyCheckinMapper;

    @Override
    public DailyCheckin checkin(Long userId, CheckinRequest request) {
        LocalDate date = request.getCheckinDate() != null ? request.getCheckinDate() : LocalDate.now();

        // 检查今天是否已打卡
        LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyCheckin::getUserId, userId)
               .eq(DailyCheckin::getCheckinDate, date);
        DailyCheckin existing = dailyCheckinMapper.selectOne(wrapper);

        DailyCheckin checkin;
        if (existing != null) {
            // 更新今日打卡
            checkin = existing;
        } else {
            checkin = new DailyCheckin();
            checkin.setUserId(userId);
            checkin.setCheckinDate(date);
        }

        if (request.getMood() != null) checkin.setMood(request.getMood());
        if (request.getExerciseType() != null) checkin.setExerciseType(request.getExerciseType());
        if (request.getExerciseDuration() != null) checkin.setExerciseDuration(request.getExerciseDuration());
        if (request.getWater() != null) checkin.setWater(request.getWater());
        if (request.getSteps() != null) checkin.setSteps(request.getSteps());
        if (request.getWeight() != null) checkin.setWeight(request.getWeight());

        if (existing != null) {
            dailyCheckinMapper.updateById(checkin);
        } else {
            dailyCheckinMapper.insert(checkin);
        }
        return checkin;
    }

    @Override
    public DailyCheckin getTodayCheckin(Long userId) {
        return getByDate(userId, LocalDate.now());
    }

    @Override
    public DailyCheckin getByDate(Long userId, LocalDate date) {
        LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyCheckin::getUserId, userId)
               .eq(DailyCheckin::getCheckinDate, date);
        return dailyCheckinMapper.selectOne(wrapper);
    }

    @Override
    public List<DailyCheckin> getHistory(Long userId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyCheckin::getUserId, userId);
        if (startDate != null) wrapper.ge(DailyCheckin::getCheckinDate, startDate);
        if (endDate != null) wrapper.le(DailyCheckin::getCheckinDate, endDate);
        wrapper.orderByDesc(DailyCheckin::getCheckinDate);
        return dailyCheckinMapper.selectList(wrapper);
    }

    @Override
    public int getStreakDays(Long userId) {
        List<DailyCheckin> checkins = getHistory(userId, null, null);
        if (checkins.isEmpty()) return 0;

        // 检查今天是否已打卡
        LocalDate today = LocalDate.now();
        boolean todayChecked = checkins.stream()
                .anyMatch(c -> c.getCheckinDate().equals(today));

        if (!todayChecked) {
            // 昨天没打卡的话，连续就断了
            boolean yesterdayChecked = checkins.stream()
                    .anyMatch(c -> c.getCheckinDate().equals(today.minusDays(1)));
            if (!yesterdayChecked) return 0;
        }

        int streak = 0;
        LocalDate checkDate = today;
        while (true) {
            final LocalDate d = checkDate;
            boolean found = checkins.stream().anyMatch(c -> c.getCheckinDate().equals(d));
            if (found) {
                streak++;
                checkDate = checkDate.minusDays(1);
            } else {
                break;
            }
        }
        return streak;
    }

    @Override
    public int getTotalExerciseMinutes(Long userId) {
        LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DailyCheckin::getUserId, userId);
        List<DailyCheckin> list = dailyCheckinMapper.selectList(wrapper);
        return list.stream()
                .mapToInt(c -> c.getExerciseDuration() != null ? c.getExerciseDuration() : 0)
                .sum();
    }

    @Override
    public List<DailyCheckin> getByDateRange(Long userId, LocalDate start, LocalDate end) {
        return getHistory(userId, start, end);
    }
}
