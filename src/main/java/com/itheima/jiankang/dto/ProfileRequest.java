package com.itheima.jiankang.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 个人资料编辑请求
 */
@Data
public class ProfileRequest {

    /** 昵称 */
    private String nickname;

    /** 身高(cm) */
    private BigDecimal height;

    /** 性别: 0=未设置, 1=男, 2=女 */
    private Integer gender;

    /** 生日 */
    private LocalDate birthday;
}
