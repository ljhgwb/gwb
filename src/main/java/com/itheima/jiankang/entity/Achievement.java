package com.itheima.jiankang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 成就徽章实体
 */
@Data
@TableName("achievement")
public class Achievement {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID */
    private Long userId;

    /** 成就类型 */
    private String achievementType;

    /** 解锁时间 */
    private LocalDateTime unlockedAt;
}
