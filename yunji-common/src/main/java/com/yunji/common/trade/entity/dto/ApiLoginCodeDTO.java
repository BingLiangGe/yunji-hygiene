package com.yunji.common.trade.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiLoginCodeDTO {

    private String uuid;
    private String qrcodeUrl;

}
