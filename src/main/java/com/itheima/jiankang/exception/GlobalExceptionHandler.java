package com.itheima.jiankang.exception;

import com.itheima.jiankang.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验异常
     */
    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getAllErrors().stream()
                .map(err -> err.getDefaultMessage())
                .findFirst()
                .orElse("参数校验失败");
        log.warn("参数校验异常: {}", message);
        return Result.error(400, message);
    }

    /**
     * 唯一约束冲突
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicateKeyException(DuplicateKeyException e) {
        log.warn("数据重复: {}", e.getMessage());
        // 提取字段名
        String msg = e.getMessage();
        if (msg != null && msg.contains("username")) {
            return Result.error(400, "用户名已存在");
        }
        return Result.error(400, "数据已存在，请勿重复操作");
    }

    /**
     * 静态资源未找到异常（如 favicon.ico）
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Result<Void> handleNoResourceFoundException(NoResourceFoundException e) {
        // 对于 favicon.ico 请求，仅记录 debug 级别日志，不视为系统异常
        if (e.getResourcePath() != null && e.getResourcePath().contains("favicon.ico")) {
            log.debug("静态资源未找到: {}", e.getResourcePath());
        } else {
            log.warn("静态资源未找到: {}", e.getResourcePath());
        }
        return Result.error(404, "资源未找到");
    }

    /**
     * 其他未捕获异常
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error("服务器内部错误，请稍后重试");
    }
}
