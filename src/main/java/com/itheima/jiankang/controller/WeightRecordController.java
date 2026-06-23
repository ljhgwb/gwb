package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.WeightRequest;
import com.itheima.jiankang.entity.WeightRecord;
import com.itheima.jiankang.service.WeightRecordService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 体重记录控制器
 */
@RestController
@RequestMapping("/api/weight")
@RequiredArgsConstructor
public class WeightRecordController {

    private final WeightRecordService weightRecordService;

    /** 添加体重记录 */
    @PostMapping
    public Result<WeightRecord> addRecord(@RequestBody WeightRequest request, HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(weightRecordService.addRecord(userId, request));
    }

    /** 获取体重记录列表 */
    @GetMapping
    public Result<List<WeightRecord>> getRecords(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(weightRecordService.getRecords(userId));
    }

    /** 获取最新体重 */
    @GetMapping("/latest")
    public Result<WeightRecord> getLatest(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(weightRecordService.getLatest(userId));
    }
}
