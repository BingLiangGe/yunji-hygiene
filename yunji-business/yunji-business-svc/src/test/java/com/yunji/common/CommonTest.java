package com.yunji.common;

import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.exception.device.DeviceException;
import org.junit.Test;

/**
 * @author : peter-zhu
 * @date : 2025/8/18 10:01
 * @description : TODO
 **/
public class CommonTest {


    @Test
    public void test() {
        String message;
        try {
            throw new DeviceException(DeviceErrorEnum.CHECKED_202512, "TTTT");
        } catch (Exception e) {
            if (e instanceof ServiceException || e instanceof DeviceException) {
                message = e.getMessage();
            } else {
                message = "系统异常,请联系管理员";
            }
        }
        System.out.println(message);
    }

}
