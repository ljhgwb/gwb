package com.itheima.jiankang.interceptor;

import com.itheima.jiankang.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：检查 session 中是否有登录用户
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        // OPTIONS 预检请求放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("loginUser") == null) {
            // 判断是否是 AJAX 请求
            String accept = request.getHeader("Accept");
            String requestedWith = request.getHeader("X-Requested-With");

            if ("XMLHttpRequest".equals(requestedWith) ||
                    (accept != null && accept.contains("application/json"))) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
            } else {
                response.sendRedirect("/login");
            }
            return false;
        }
        return true;
    }
}
