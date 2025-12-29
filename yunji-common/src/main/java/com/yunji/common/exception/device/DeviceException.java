package com.yunji.common.exception.device;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import java.text.MessageFormat;

/**
 * @author : peter-zhu
 * @date : 2025/1/11 15:49
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class DeviceException extends RuntimeException {
    private static final long serialVersionUID = 8186340498580439590L;

//    public DeviceException(DeviceErrorEnum errorEnum, Object... values) {
//        this.code = errorEnum.getCode();
//        if (values != null && values.length > 0)
//            this.message = MessageFormat.format(errorEnum.getMessage(), values);
//        else
//            this.message = errorEnum.getMessage();
//        log.error(this.message);
//    }

    public DeviceException(DeviceErrorEnum errorEnum, Object... values) {
        this(
                errorEnum.getCode(),
                (values != null && values.length > 0)
                        ? MessageFormat.format(errorEnum.getMessage(), values)
                        : errorEnum.getMessage()
        );
    }

    public DeviceException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    private Integer code;

    private String message;
}
