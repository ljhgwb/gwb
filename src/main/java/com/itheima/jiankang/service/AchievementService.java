package com.itheima.jiankang.service;

import com.itheima.jiankang.entity.Achievement;

import java.util.List;

/**
 * 成就服务
 */
public interface AchievementService {

    /** 获取用户所有已解锁成就 */
    List<Achievement> getUserAchievements(Long userId);

    /** 检查并解锁成就 */
    List<String> checkAndUnlock(Long userId);

    /** 根据打卡数据检查并解锁（打卡后调用） */
    List<String> checkAfterCheckin(Long userId);

    /** 根据健康评分检查并解锁 */
    List<String> checkAfterScore(Long userId, int score);
}
