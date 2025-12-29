package com.yunji.cabinet.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.vo
 * @Title: SiteSaleProductVO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-04 14:38:24      V1.0        HuaAo       新建类
 */
@Data
public class SiteSaleProductVO {

    @ApiModelProperty("在售数量")
    private Integer nums;

    @ApiModelProperty("网点ID")
    private Long siteId;

}