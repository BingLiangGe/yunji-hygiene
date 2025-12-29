package com.yunji.cabinet.bo;

import com.yunji.hygiene.entity.dto.DeviceInfoDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : peter-zhu
 * @date : 2025/2/8 13:50
 * @description : TODO
 **/
@AllArgsConstructor
@NoArgsConstructor
@Data
public class CommonDeviceInfoBO {
    private DeviceInfoDTO beforeDeviceInfo;
    private DeviceInfoDTO afterDeviceInfo;
}
