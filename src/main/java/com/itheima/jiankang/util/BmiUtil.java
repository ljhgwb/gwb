package com.itheima.jiankang.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * BMI 计算工具类
 */
public class BmiUtil {

    /**
     * 计算 BMI
     * BMI = 体重(kg) / (身高(m) ^ 2)
     *
     * @param weightKg 体重(kg)
     * @param heightCm 身高(cm)
     * @return BMI 值，保留1位小数；身高无效返回 null
     */
    public static BigDecimal calculate(BigDecimal weightKg, BigDecimal heightCm) {
        if (weightKg == null || heightCm == null || heightCm.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal heightM = heightCm.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        return weightKg.divide(heightM.pow(2), 1, RoundingMode.HALF_UP);
    }

    /**
     * 获取 BMI 分类
     */
    public static String getCategory(BigDecimal bmi) {
        if (bmi == null) return "未知";
        double val = bmi.doubleValue();
        if (val < 18.5) return "偏瘦";
        if (val < 24.0) return "正常";
        if (val < 28.0) return "偏胖";
        return "肥胖";
    }
}
