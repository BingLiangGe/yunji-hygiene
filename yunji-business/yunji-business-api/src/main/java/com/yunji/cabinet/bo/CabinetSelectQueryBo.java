package com.yunji.cabinet.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CabinetSelectQueryBo {

    private Long containerId;
    private String chipSn;
    private String qrcode;
    private String chipImei;

}
