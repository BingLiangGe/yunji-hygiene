package com.yunji.cabinet.vo;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;

/**
 * @Package com.yunji.web.cabinet
 * FileName:	GateWayChipTestController.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-03-30 09:31:06
 * Description:
 * 二维码地址
 * Modification History:
 * Author					Date						Version			Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-03-30 09:31:06			1.0				1.0 Version
 */
@ToString
@Data
public class CodeUrlVO {
    @ApiModelProperty("二维码地址")
    @Excel(name = "二维码地址", width = 45)
    private String codeUrl;

    public CodeUrlVO(String codeUrl) {
        this.codeUrl = codeUrl;
    }
}
