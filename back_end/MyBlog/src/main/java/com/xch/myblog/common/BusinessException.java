package com.xch.myblog.common;

/**
 * 业务异常：统一走 GlobalExceptionHandler。
 */
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}

