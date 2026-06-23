package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.WeightRequest;
import com.itheima.jiankang.entity.WeightRecord;

import java.util.List;

/**
 * 体重记录服务
 */
public interface WeightRecordService {

    /** 添加体重记录（自动计算BMI） */
    WeightRecord addRecord(Long userId, WeightRequest request);

    /** 获取体重记录列表 */
    List<WeightRecord> getRecords(Long userId);

    /** 获取最近一条体重记录 */
    WeightRecord getLatest(Long userId);
}
