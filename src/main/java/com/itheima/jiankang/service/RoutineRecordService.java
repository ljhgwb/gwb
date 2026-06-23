package com.itheima.jiankang.service;

import com.itheima.jiankang.dto.RoutineRequest;
import com.itheima.jiankang.entity.RoutineRecord;

import java.util.List;

/**
 * 作息饮食记录服务
 */
public interface RoutineRecordService {

    /** 添加记录（自动计算睡眠时长） */
    RoutineRecord addRecord(Long userId, RoutineRequest request);

    /** 获取记录列表 */
    List<RoutineRecord> getRecords(Long userId);

    /** 删除记录 */
    void deleteRecord(Long userId, Long id);
}
