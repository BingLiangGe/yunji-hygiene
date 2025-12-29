package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 10:49
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@TableName("tl_scan_order")
@Data
public class ScanOrderDO extends BaseDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String scanCode;
    private String imei;
    private Long containerId;
    private Long orderId;
    private Integer onlineStatus;

    public ScanOrderDO() {
    }

    public ScanOrderDO(String scanCode, Long orderId, Long containerId, String imei) {
        this.containerId = containerId;
        this.orderId = orderId;
        this.scanCode = scanCode;
        this.imei = imei;
    }
}
