package com.personalhelper.common;

/**
 * 统一响应结果封装
 * <p>
 * Controller 层统一使用此类包装返回数据，
 * 避免直接暴露内部对象，便于前端统一处理。
 * </p>
 *
 * @param <T> 响应数据的类型
 */
public class Result<T> {

    private int code;
    private String message;
    private T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /** 成功响应 */
    public static <T> Result<T> ok(T data) {
        return new Result<>(200, "success", data);
    }

    /** 成功响应（无数据） */
    public static <T> Result<T> ok() {
        return new Result<>(200, "success", null);
    }

    /** 失败响应 */
    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    // ------- Getters -------
    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}
