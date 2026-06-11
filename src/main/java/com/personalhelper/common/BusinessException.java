package com.personalhelper.common;

/**
 * 业务异常类 - 用于Service层抛出可被单元测试覆盖的校验异常
 * <p>
 * 自定义异常使得白盒测试可以精确断言异常消息和类型，
 * 而不是依赖通用 RuntimeException 的模糊匹配。
 * </p>
 */
public class BusinessException extends RuntimeException {

    private final String errorCode;

    /**
     * @param errorCode 错误码（便于前端/日志分类）
     * @param message   面向用户的错误信息
     */
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * @param message 错误信息（错误码默认为 "BUSINESS_ERROR"）
     */
    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
