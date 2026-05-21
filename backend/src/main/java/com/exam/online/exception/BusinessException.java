package com.exam.online.exception;

import lombok.Getter;

/**
 * 业务异常，携带 HTTP 状态码和用户友好的错误消息
 */
@Getter
public class BusinessException extends RuntimeException {

    /** HTTP 状态码 */
    private final int httpStatus;

    public BusinessException(int httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }
}
