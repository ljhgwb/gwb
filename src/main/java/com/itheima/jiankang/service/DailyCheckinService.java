package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.CheckinRequest;
import com.itheima.jiankang.entity.DailyCheckin;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日打卡服务
 */
public interface DailyCheckinService {

    /** 打卡 */
    DailyCheckin checkin(Long userId, CheckinRequest request);

    /** 获取今日打卡 */
    DailyCheckin getTodayCheckin(Long userId);

    /** 获取指定日期打卡 */
    DailyCheckin getByDate(Long userId, LocalDate date);

    /** 获取打卡历史 */
    List<DailyCheckin> getHistory(Long userId, LocalDate startDate, LocalDate endDate);

    /** 获取连续打卡天数 */
    int getStreakDays(Long userId);

    /** 累计运动时长（分钟） */
    int getTotalExerciseMinutes(Long userId);

    /** 获取指定日期范围内的打卡记录 */
    List<DailyCheckin> getByDateRange(Long userId, LocalDate start, LocalDate end);
}
