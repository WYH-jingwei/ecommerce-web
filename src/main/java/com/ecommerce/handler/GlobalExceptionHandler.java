package com.ecommerce.handler;

import com.ecommerce.dto.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;

/**
 * 全局异常处理器
 * 统一捕获异常，返回 Result 格式，避免前端收到 500 页面
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 数据库异常 */
    @ExceptionHandler(SQLException.class)
    public Result handleSQLException(SQLException e) {
        log.error("数据库查询异常", e);
        return Result.fail("数据库查询异常，请稍后重试");
    }

    /** 空指针 */
    @ExceptionHandler(NullPointerException.class)
    public Result handleNullPointerException(NullPointerException e) {
        log.error("空指针异常", e);
        return Result.fail("服务器内部错误(NPE)");
    }

    /** 参数校验异常 */
    @ExceptionHandler(IllegalArgumentException.class)
    public Result handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("参数异常: {}", e.getMessage());
        return Result.fail("请求参数有误: " + e.getMessage());
    }

    /** 兜底：其他未捕获异常 */
    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("未捕获异常", e);
        return Result.fail("服务器内部错误: " + e.getMessage());
    }
}
