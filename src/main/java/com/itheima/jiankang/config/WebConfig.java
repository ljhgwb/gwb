package com.itheima.jiankang.config;

import com.itheima.jiankang.interceptor.LoginInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置（注册拦截器）
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                // 需要登录的接口
                .addPathPatterns("/api/**")
                // 排除不需要登录的接口
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/user/register",
                        "/api/health-tip/**",
                        "/api/admin/**"  // 管理员接口通过 AOP 或内部检查角色
                )
                // 页面请求也排除
                .excludePathPatterns("/", "/login", "/register", "/css/**", "/js/**", "/images/**");
    }
}
