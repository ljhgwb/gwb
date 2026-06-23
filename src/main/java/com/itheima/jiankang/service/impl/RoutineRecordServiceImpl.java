package com.itheima.jiankang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.dto.RoutineRequest;
import com.itheima.jiankang.entity.RoutineRecord;
import com.itheima.jiankang.mapper.RoutineRecordMapper;
import com.itheima.jiankang.service.RoutineRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 作息饮食记录服务实现
 */
@Service
@RequiredArgsConstructor
public class RoutineRecordServiceImpl implements RoutineRecordService {

    private final RoutineRecordMapper routineRecordMapper;

    @Override
    public RoutineRecord addRecord(Long userId, RoutineRequest request) {
        LocalDate date = request.getRecordDate() != null ? request.getRecordDate() : LocalDate.now();
        RoutineRecord record = new RoutineRecord();
        record.setUserId(userId);
        record.setRecordDate(date);
        record.setBreakfast(request.getBreakfast());
        record.setLunch(request.getLunch());
        record.setDinner(request.getDinner());
        record.setSnack(request.getSnack());
        record.setNotes(request.getNotes());

        // 处理睡眠时间（支持跨天）
        if (request.getSleepStart() != null && request.getSleepEnd() != null) {
            record.setSleepStart(request.getSleepStart());
            record.setSleepEnd(request.getSleepEnd());

            // 自动计算睡眠时长
            Duration duration = Duration.between(request.getSleepStart(), request.getSleepEnd());
            if (duration.isNegative()) {
                // 跨天情况，加24小时
                duration = duration.plusHours(24);
            }
            BigDecimal hours = BigDecimal.valueOf(duration.toMinutes())
                    .divide(BigDecimal.valueOf(60), 1, RoundingMode.HALF_UP);
            record.setSleepDuration(hours);
        }

        routineRecordMapper.insert(record);
        return record;
    }

    @Override
    public List<RoutineRecord> getRecords(Long userId) {
        LambdaQueryWrapper<RoutineRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoutineRecord::getUserId, userId)
               .orderByDesc(RoutineRecord::getRecordDate);
        return routineRecordMapper.selectList(wrapper);
    }

    @Override
    public void deleteRecord(Long userId, Long id) {
        LambdaQueryWrapper<RoutineRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoutineRecord::getUserId, userId)
               .eq(RoutineRecord::getId, id);
        routineRecordMapper.delete(wrapper);
    }
}
