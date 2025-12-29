package com.yunji.hygiene.entity.dto;

import com.google.common.collect.Lists;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/1/24 15:24
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class WipeDeviceInfoDTO extends DeviceInfoDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer inLimitStatus; //  是否完全进仓
    private Integer unexpectedOpen; //  异常打开
    private Integer outLimitStatus; //  是否完全出仓
    private Integer distance;  // 距离
    private Integer tissueStatus; // 是否有货


    private Long productId;
    private Integer productQuantity;
    private String sku;
    private String productName;
    private Integer deviceQuantity; //实际设备检测数量

    @Override
    public List<DeviceDetailInfoDTO> getInfoList() {
        return Lists.newArrayList(new DeviceDetailInfoDTO(1, getDistance(), 1, getProductQuantity(), getTissueStatus(), getDeviceQuantity(), getProductId()));
    }
}
