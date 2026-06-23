package com.itheima.jiankang.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.jiankang.entity.DailyCheckin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 每日打卡 Mapper
 */
@Mapper
public interface DailyCheckinMapper extends BaseMapper<DailyCheckin> {

    /**
     * 查询用户连续打卡天数（从今天往前数）
     */
    @Select("SELECT COUNT(*) FROM ("
            + "SELECT checkin_date, "
            + "DATE_SUB(checkin_date, INTERVAL ROW_NUMBER() OVER (ORDER BY checkin_date DESC) DAY) AS grp "
            + "FROM daily_checkin WHERE user_id = #{userId} "
            + "ORDER BY checkin_date DESC"
            + ") t WHERE grp = ("
            + "SELECT DATE_SUB(checkin_date, INTERVAL ROW_NUMBER() OVER (ORDER BY checkin_date DESC) DAY) "
            + "FROM daily_checkin WHERE user_id = #{userId} ORDER BY checkin_date DESC LIMIT 1"
            + ")")
    int countConsecutiveDays(@Param("userId") Long userId);
}
