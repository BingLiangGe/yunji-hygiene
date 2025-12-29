package com.yunji.product.params;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @Package com.yunji.product.params
 * FileName:	ProductParam.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-07 01:38:09
 * Description:
 * 商品参数信息
 * Modification History:
 * Author					Date						Version			Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-07 01:38:09			1.0				1.0 Version
 */
public class ProductParam {
    /**
     * 商品名称
     */
    @Excel(name = "商品名称")
    @ApiModelProperty("商品名称")
    private String productName;

    /**
     * 平台货柜ID(对应机器的号码)
     */
    @Excel(name = "货柜二维码")
    @ApiModelProperty("货柜二维码")
    private String qrcode;

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getQrcode() {
        return qrcode;
    }

    public void setQrcode(String qrcode) {
        this.qrcode = qrcode;
    }
}
