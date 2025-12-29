package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 10:50
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@TableName("tl_scan_product")
@Data
public class ScanProductDO extends BaseDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String scanCode;
    private String imei;
    private Long containerId;
    private Long productId;
    private Integer num;

    public ScanProductDO() {
    }

    public ScanProductDO(String scanCode, Long productId, Integer num, String imei, Long containerId) {
        this.productId = productId;
        this.scanCode = scanCode;
        this.num = num;
        this.imei = imei;
        this.containerId = containerId;
    }
}
