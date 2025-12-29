package com.yunji.cabinet.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BindCodeSelectQueryBO {
    private String qrCode;

    private String imei;
}
