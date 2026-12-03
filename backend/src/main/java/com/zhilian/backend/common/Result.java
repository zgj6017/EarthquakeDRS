package com.zhilian.backend.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
     * @Author: zgj
     * @Date: 2026/12/1 08:30
     * @Description: 统一响应结果封装类
     **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应码（200-成功，500-失败）
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String msg;

    /**
     * 响应数据
     */
    private T data;

    /**
     * @Author: zgj
     * @Date: 2026/12/1 08:40
     * @Param: 无
     * @Return: Result<T> - 成功响应
     * @Description: 返回成功响应（无数据）
     **/
    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/1 08:45
     * @Param: data - 响应数据
     * @Return: Result<T> - 成功响应
     * @Description: 返回成功响应（带数据）
     **/
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/1 08:50
     * @Param: msg - 响应消息, data - 响应数据
     * @Return: Result<T> - 成功响应
     * @Description: 返回成功响应（带消息和数据）
     **/
    public static <T> Result<T> success(String msg, T data) {
        return new Result<>(200, msg, data);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/1 08:55
     * @Param: msg - 错误消息
     * @Return: Result<T> - 失败响应
     * @Description: 返回失败响应（默认500码）
     **/
    public static <T> Result<T> error(String msg) {
        return new Result<>(500, msg, null);
    }

    /**
     * @Author: zgj
     * @Date: 2026/12/1 09:00
     * @Param: code - 错误码, msg - 错误消息
     * @Return: Result<T> - 失败响应
     * @Description: 返回失败响应（自定义错误码）
     **/
    public static <T> Result<T> error(Integer code, String msg) {
        return new Result<>(code, msg, null);
    }
}
