package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.RoutineRequest;
import com.itheima.jiankang.entity.RoutineRecord;
import com.itheima.jiankang.service.RoutineRecordService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 作息饮食记录控制器
 */
@RestController
@RequestMapping("/api/routine")
@RequiredArgsConstructor
public class RoutineRecordController {

    private final RoutineRecordService routineRecordService;

    /** 添加记录 */
    @PostMapping
    public Result<RoutineRecord> addRecord(@RequestBody RoutineRequest request, HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(routineRecordService.addRecord(userId, request));
    }

    /** 获取记录列表 */
    @GetMapping
    public Result<List<RoutineRecord>> getRecords(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(routineRecordService.getRecords(userId));
    }

    /** 删除记录 */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id, HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        routineRecordService.deleteRecord(userId, id);
        return Result.success("删除成功", null);
    }
}
