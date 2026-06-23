package com.itheima.jiankang.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置
 */
@Configuration
@MapperScan("com.itheima.jiankang.mapper")
public class MyBatisPlusConfig {
}
