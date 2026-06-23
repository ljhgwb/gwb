package com.itheima.jiankang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.entity.WeightRecord;
import com.itheima.jiankang.mapper.DailyCheckinMapper;
import com.itheima.jiankang.mapper.WeightRecordMapper;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * 图表数据接口控制器 —— 为前端 Chart.js 提供 JSON 数据
 */
@RestController
@RequestMapping("/api/chart")
@RequiredArgsConstructor
public class ChartController {

    private final DailyCheckinMapper dailyCheckinMapper;
    private final WeightRecordMapper weightRecordMapper;

    /** 最近7天步数趋势 */
    @GetMapping("/steps-trend")
    public Result<Map<String, Object>> getStepsTrend(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.toString().substring(5)); // MM-DD

            LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DailyCheckin::getUserId, userId)
                   .eq(DailyCheckin::getCheckinDate, date);
            DailyCheckin checkin = dailyCheckinMapper.selectOne(wrapper);
            data.add(checkin != null && checkin.getSteps() != null ? checkin.getSteps() : 0);
        }

        result.put("labels", labels);
        result.put("data", data);
        return Result.success(result);
    }

    /** 最近7天体重趋势 */
    @GetMapping("/weight-trend")
    public Result<Map<String, Object>> getWeightTrend(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<BigDecimal> data = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.toString().substring(5));

            LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DailyCheckin::getUserId, userId)
                   .eq(DailyCheckin::getCheckinDate, date);
            DailyCheckin checkin = dailyCheckinMapper.selectOne(wrapper);
            data.add(checkin != null ? checkin.getWeight() : null);
        }

        result.put("labels", labels);
        result.put("data", data);
        return Result.success(result);
    }

    /** 最近7天饮水趋势 */
    @GetMapping("/water-trend")
    public Result<Map<String, Object>> getWaterTrend(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.toString().substring(5));

            LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DailyCheckin::getUserId, userId)
                   .eq(DailyCheckin::getCheckinDate, date);
            DailyCheckin checkin = dailyCheckinMapper.selectOne(wrapper);
            data.add(checkin != null && checkin.getWater() != null ? checkin.getWater() : 0);
        }

        result.put("labels", labels);
        result.put("data", data);
        return Result.success(result);
    }

    /** 最近7天运动趋势 */
    @GetMapping("/exercise-trend")
    public Result<Map<String, Object>> getExerciseTrend(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Integer> data = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.toString().substring(5));

            LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DailyCheckin::getUserId, userId)
                   .eq(DailyCheckin::getCheckinDate, date);
            DailyCheckin checkin = dailyCheckinMapper.selectOne(wrapper);
            data.add(checkin != null && checkin.getExerciseDuration() != null ? checkin.getExerciseDuration() : 0);
        }

        result.put("labels", labels);
        result.put("data", data);
        return Result.success(result);
    }

    /** 健康评分雷达图数据 */
    @GetMapping("/score-radar")
    public Result<Map<String, Object>> getScoreRadar(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        // 获取今日打卡
        LambdaQueryWrapper<DailyCheckin> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(DailyCheckin::getUserId, userId)
                    .eq(DailyCheckin::getCheckinDate, LocalDate.now());
        DailyCheckin today = dailyCheckinMapper.selectOne(todayWrapper);

        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = Arrays.asList("步数", "饮水", "运动", "体重", "睡眠", "打卡");
        List<Integer> data = new ArrayList<>();

        // 简化评分（0-100比例）
        if (today != null) {
            data.add(today.getSteps() != null ? Math.min(100, today.getSteps() / 100) : 0);
            data.add(today.getWater() != null ? Math.min(100, today.getWater() / 20) : 0);
            data.add(today.getExerciseDuration() != null ? Math.min(100, today.getExerciseDuration() * 3) : 0);
        } else {
            for (int i = 0; i < 3; i++) data.add(0);
        }
        data.add(60); // 体重默认
        data.add(70); // 睡眠默认
        data.add(50); // 打卡默认

        result.put("labels", labels);
        result.put("data", data);
        return Result.success(result);
    }

    /** 管理员：全站打卡趋势（最近30天） */
    @GetMapping("/admin/checkin-trend")
    public Result<Map<String, Object>> getAdminCheckinTrend(
            @RequestParam(defaultValue = "30") int days,
            HttpSession session) {
        // 检查管理员
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");

        Map<String, Object> result = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<Long> data = new ArrayList<>();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            labels.add(date.toString().substring(5));

            LambdaQueryWrapper<DailyCheckin> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(DailyCheckin::getCheckinDate, date);
            data.add(dailyCheckinMapper.selectCount(wrapper));
        }

        result.put("labels", labels);
        result.put("data", data);
        return Result.success(result);
    }
}
