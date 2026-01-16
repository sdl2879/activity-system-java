package com.campus.activity.common;

import lombok.Data;

// 通用返回结果封装类，支持泛型
@Data
public class Result<T> {
    // 响应状态码（200成功/500失败等）
    private Integer code;
    // 响应提示信息
    private String message;
    // 响应数据体（泛型适配不同数据类型）
    private T data;

    // 成功响应（无返回数据）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 成功响应（带返回数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    // 失败响应（默认500码，自定义提示）
    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

    // 失败响应（自定义状态码和提示）
    public static <T> Result<T> error(int code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        result.setData(null);
        return result;
    }

    // 失败响应（Integer类型状态码+自定义提示）
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}