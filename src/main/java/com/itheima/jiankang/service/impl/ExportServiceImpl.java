package com.itheima.jiankang.service.impl;

import com.itheima.jiankang.entity.DailyCheckin;
import com.itheima.jiankang.entity.WeightRecord;
import com.itheima.jiankang.service.DailyCheckinService;
import com.itheima.jiankang.service.ExportService;
import com.itheima.jiankang.service.WeightRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 数据导出服务 —— CSV格式（UTF-8 BOM）
 */
@Service
@RequiredArgsConstructor
public class ExportServiceImpl implements ExportService {

    private final DailyCheckinService dailyCheckinService;
    private final WeightRecordService weightRecordService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public byte[] exportCheckins(Long userId) {
        List<DailyCheckin> records = dailyCheckinService.getHistory(userId, null, null);

        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM
        sb.append('\uFEFF');
        // CSV 表头
        sb.append("日期,心情,运动类型,运动时长(分钟),饮水量(ml),步数,体重(kg)\n");

        for (DailyCheckin r : records) {
            sb.append(r.getCheckinDate() != null ? r.getCheckinDate().format(DATE_FMT) : "").append(",");
            sb.append(r.getMood() != null ? r.getMood() : "").append(",");
            sb.append(r.getExerciseType() != null ? r.getExerciseType() : "").append(",");
            sb.append(r.getExerciseDuration() != null ? r.getExerciseDuration() : 0).append(",");
            sb.append(r.getWater() != null ? r.getWater() : 0).append(",");
            sb.append(r.getSteps() != null ? r.getSteps() : 0).append(",");
            sb.append(r.getWeight() != null ? r.getWeight() : "").append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public byte[] exportWeightRecords(Long userId) {
        List<WeightRecord> records = weightRecordService.getRecords(userId);

        StringBuilder sb = new StringBuilder();
        // UTF-8 BOM
        sb.append('\uFEFF');
        // CSV 表头
        sb.append("日期,体重(kg),BMI,备注\n");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (WeightRecord r : records) {
            sb.append(r.getRecordDate() != null ? r.getRecordDate().format(DATE_FMT) : "").append(",");
            sb.append(r.getWeight() != null ? r.getWeight() : "").append(",");
            sb.append(r.getBmi() != null ? r.getBmi() : "").append(",");
            sb.append(r.getNote() != null ? r.getNote() : "").append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
