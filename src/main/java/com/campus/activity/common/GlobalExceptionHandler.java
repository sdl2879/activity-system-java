package com.campus.activity.common;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.format.DateTimeParseException;

// 全局异常处理器（统一处理Controller层抛出的异常）
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理日期格式解析异常
     */
    @ExceptionHandler(DateTimeParseException.class)
    @ResponseBody
    public Result<Void> handleDateTimeParseException(DateTimeParseException e) {
        return Result.error("日期格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
    }

    /**
     * 处理JSON数据格式转换异常（优先处理日期格式错误）
     */
    @ExceptionHandler(InvalidFormatException.class)
    @ResponseBody
    public Result<Void> handleInvalidFormatException(InvalidFormatException e) {
        // 判定是否为LocalDateTime类型格式错误
        if (e.getTargetType() != null && e.getTargetType().getName().equals("java.time.LocalDateTime")) {
            return Result.error("日期格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
        }
        return Result.error("数据格式错误");
    }

    /**
     * 处理所有未捕获的通用异常（兜底处理）
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Void> handleException(Exception e) {
        e.printStackTrace(); // 打印异常堆栈，便于排查问题
        return Result.error("服务器内部错误");
    }
}