package com.itheima.jiankang.controller;

import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.dto.WeeklyReportVO;
import com.itheima.jiankang.service.WeeklyReportService;
import com.itheima.jiankang.util.SessionUtil;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 健康周报控制器
 */
@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class WeeklyReportController {

    private final WeeklyReportService weeklyReportService;

    /** 生成周报 */
    @GetMapping("/weekly")
    public Result<WeeklyReportVO> getWeeklyReport(HttpSession session) {
        Long userId = SessionUtil.getCurrentUserId(session);
        if (userId == null) return Result.unauthorized("未登录");
        return Result.success(weeklyReportService.generate(userId));
    }
}
