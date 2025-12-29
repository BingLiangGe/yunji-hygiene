package com.yunji.common.exception;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务异常
 *
 * @author yunji
 */
@EqualsAndHashCode(callSuper = true)
@Data
public final class ServiceException extends RuntimeException {

    private static final long serialVersionUID = 8186340498580439590L;

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误提示
     */
    private String message;

    /**
     * 错误明细，内部调试错误
     */
    private String detailMessage;

    /**
     * 空构造方法，避免反序列化问题
     */
    public ServiceException() {
    }

    public ServiceException(String message) {
        super(message);
        this.message = message;
    }

    public ServiceException(Integer code, String message) {
        super(message);
        this.message = message;
        this.code = code;
    }

    public ServiceException(String message, String detailMessage) {
        super(message);
        this.message = message;
        this.detailMessage = detailMessage;
    }

    public ServiceException(Integer code, String message, String detailMessage) {
        super(message);
        this.code = code;
        this.message = message;
        this.detailMessage = detailMessage;
    }

    public static void throwException(boolean error, String message) {
        if (error)
            throw new ServiceException(500, message);
    }

    public static void throwException(boolean error, Integer code, String message) {
        if (error)
            throw new ServiceException(code, message);
    }

    public static void throwException(boolean error, Integer code, String message, String detailMessage) {
        if (error)
            throw new ServiceException(code, message, detailMessage);
    }
}