package com.exam.online.exception;

/**
 * 资源未找到异常（404）
 */
public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String message) {
        super(404, message);
    }
}
