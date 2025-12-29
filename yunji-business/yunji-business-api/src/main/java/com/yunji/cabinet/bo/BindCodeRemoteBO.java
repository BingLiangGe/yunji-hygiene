package com.yunji.cabinet.bo;

import lombok.Data;

@Data
public class BindCodeRemoteBO {

    private String qrCode;

    private String imei;

    public BindCodeRemoteBO(String imei, String qrCode) {
        this.imei = imei;
        this.qrCode = qrCode;
    }
}
