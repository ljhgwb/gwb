package com.itheima.jiankang.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.common.Result;
import com.itheima.jiankang.entity.HealthTip;
import com.itheima.jiankang.mapper.HealthTipMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Random;

/**
 * 健康小贴士控制器
 */
@RestController
@RequestMapping("/api/health-tip")
@RequiredArgsConstructor
public class HealthTipController {

    private final HealthTipMapper healthTipMapper;
    private final Random random = new Random();

    /** 随机获取一条健康小贴士 */
    @GetMapping("/random")
    public Result<HealthTip> getRandomTip(@RequestParam(required = false) String category) {
        LambdaQueryWrapper<HealthTip> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(HealthTip::getCategory, category);
        }
        long count = healthTipMapper.selectCount(wrapper);
        if (count == 0) {
            return Result.success(null);
        }
        int offset = random.nextInt((int) count);
        wrapper.last("LIMIT 1 OFFSET " + offset);
        HealthTip tip = healthTipMapper.selectOne(wrapper);
        return Result.success(tip);
    }
}
