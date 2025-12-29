package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.yunji.common.base.BaseDO;
import com.yunji.common.model.dto.ModelBaseDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/23 19:07
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@TableName(value = "tl_ct_container_scan", autoResultMap = true)
@Data
public class ContainerScanDO extends BaseDO {
    @TableId
    private String scanCode;
    private Long scanUserId;
    private String scanPhone;
    private String scanUserName;
    private Long containerId;
    private String imei;
    private Integer clickBuy;
    private Integer battleStatus;
    private Integer infraredStatus;
    private Integer runtimeStatus;
    private Integer remainQuantity;
    private Integer orderTimes;
    private Integer queryProductTimes;
    private Integer onlineStatus;
    private Integer newUser;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<ModelBaseDTO> products;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> orderIds;

    public ContainerScanDO() {
    }

    public ContainerScanDO(String scanCode, Long scanUserId, String scanPhone, String scanUserName,
                           Long containerId, String imei, Integer orderTimes, Integer queryProductTimes,
                           Integer battleStatus, Integer remainQuantity, Integer runtimeStatus, Integer infraredStatus, Integer newUser) {
        this.containerId = containerId;
        this.imei = imei;
        this.orderTimes = orderTimes;
        this.queryProductTimes = queryProductTimes;
        this.scanCode = scanCode;
        this.scanPhone = scanPhone;
        this.scanUserId = scanUserId;
        this.scanUserName = scanUserName;
        this.orderIds = new ArrayList<>();
        this.products = new ArrayList<>();
        this.battleStatus = battleStatus;
        this.runtimeStatus = runtimeStatus;
        this.remainQuantity = remainQuantity;
        this.infraredStatus = infraredStatus;
        this.newUser = newUser;
    }
}
