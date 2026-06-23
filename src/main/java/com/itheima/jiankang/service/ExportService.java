package com.itheima.jiankang.service;

/**
 * 数据导出服务
 */
public interface ExportService {

    /** 导出用户打卡数据为CSV（UTF-8 BOM） */
    byte[] exportCheckins(Long userId);

    /** 导出用户体重记录为CSV（UTF-8 BOM） */
    byte[] exportWeightRecords(Long userId);
}
