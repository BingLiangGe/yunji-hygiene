package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.domain
 * @FileName BindCodeLogs.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-03-30 16:03:37
 * @Description 二维码芯片绑定日志信息
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-03-30 16:03:37		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("tl_device_bind_record")
public class BindCodeLogsDO extends BaseDO {

    @ApiModelProperty("主键ID")
    @Excel(name = "主键ID")
    @TableId(type = IdType.AUTO)
    private Integer id;

    @ApiModelProperty("二维码")
    @Excel(name = "二维码")
    private String qrCode;

    @ApiModelProperty("imei")
    @Excel(name = "imei")
    private String imei;

    @ApiModelProperty("sn")
    @Excel(name = "sn")
    private String sn;

    @ApiModelProperty("操作类型 1-绑定 2-解绑 3-停用")
    @Excel(name = "操作类型 1-绑定 2-解绑 3-停用")
    private Integer operateType;

    @ApiModelProperty("备注")
    private String remark;

}
