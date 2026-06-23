package com.itheima.jiankang.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * 健康小贴士实体
 */
@Data
@TableName("health_tip")
public class HealthTip {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 内容 */
    private String content;

    /** 分类: general/exercise/diet/sleep/mental */
    private String category;
}
