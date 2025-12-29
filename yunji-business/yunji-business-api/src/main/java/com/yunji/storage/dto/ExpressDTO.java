package com.yunji.storage.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.dto
 * @Title: ExpressDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-19 16:08:04      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpressDTO {

    @ApiModelProperty("物流ID")
    private Long expressId;

    @ApiModelProperty(value = "单据ID", required = true)
    private Long ticketId;

    @ApiModelProperty(value = "所属ID", required = true)
    private Long belongId;

    @ApiModelProperty(value = "单据Code", required = true)
    private String ticketCode;

    @ApiModelProperty(value = "物流公司", required = true)
    private String expressCompany;

    @ApiModelProperty(value = "物流单号", required = true)
    private String expressCode;

    @ApiModelProperty(value = "运费", required = true)
    private BigDecimal expressAmount;

}