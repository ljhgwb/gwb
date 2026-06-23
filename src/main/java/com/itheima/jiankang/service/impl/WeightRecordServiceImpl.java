package com.itheima.jiankang.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.jiankang.dto.WeightRequest;
import com.itheima.jiankang.entity.User;
import com.itheima.jiankang.entity.WeightRecord;
import com.itheima.jiankang.mapper.UserMapper;
import com.itheima.jiankang.mapper.WeightRecordMapper;
import com.itheima.jiankang.service.WeightRecordService;
import com.itheima.jiankang.util.BmiUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 体重记录服务实现
 */
@Service
@RequiredArgsConstructor
public class WeightRecordServiceImpl implements WeightRecordService {

    private final WeightRecordMapper weightRecordMapper;
    private final UserMapper userMapper;

    @Override
    public WeightRecord addRecord(Long userId, WeightRequest request) {
        LocalDate date = request.getRecordDate() != null ? request.getRecordDate() : LocalDate.now();
        WeightRecord record = new WeightRecord();
        record.setUserId(userId);
        record.setRecordDate(date);
        record.setWeight(request.getWeight());
        record.setNote(request.getNote());

        // 自动计算 BMI
        User user = userMapper.selectById(userId);
        if (user != null) {
            record.setBmi(BmiUtil.calculate(request.getWeight(), user.getHeight()));
        }

        weightRecordMapper.insert(record);
        return record;
    }

    @Override
    public List<WeightRecord> getRecords(Long userId) {
        LambdaQueryWrapper<WeightRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeightRecord::getUserId, userId)
               .orderByDesc(WeightRecord::getRecordDate);
        return weightRecordMapper.selectList(wrapper);
    }

    @Override
    public WeightRecord getLatest(Long userId) {
        LambdaQueryWrapper<WeightRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WeightRecord::getUserId, userId)
               .orderByDesc(WeightRecord::getRecordDate)
               .last("LIMIT 1");
        return weightRecordMapper.selectOne(wrapper);
    }
}
