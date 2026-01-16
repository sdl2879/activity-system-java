package com.campus.activity.common;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.format.DateTimeParseException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DateTimeParseException.class)
    @ResponseBody
    public Result<Void> handleDateTimeParseException(DateTimeParseException e) {
        return Result.error("日期格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
    }

    @ExceptionHandler(InvalidFormatException.class)
    @ResponseBody
    public Result<Void> handleInvalidFormatException(InvalidFormatException e) {
        if (e.getTargetType() != null && e.getTargetType().getName().equals("java.time.LocalDateTime")) {
            return Result.error("日期格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
        }
        return Result.error("数据格式错误");
    }

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public Result<Void> handleException(Exception e) {
        e.printStackTrace();
        return Result.error("服务器内部错误");
    }
}
