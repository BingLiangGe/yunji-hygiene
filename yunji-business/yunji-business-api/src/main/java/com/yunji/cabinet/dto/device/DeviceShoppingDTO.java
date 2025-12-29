package com.yunji.cabinet.dto.device;

import lombok.Data;

@Data
public class DeviceShoppingDTO {
    private Integer ordinal;
    private Integer nums;

    public DeviceShoppingDTO() {
    }

    public DeviceShoppingDTO(Integer ordinal, Integer nums) {
        this.nums = nums;
        this.ordinal = ordinal;
    }
}
