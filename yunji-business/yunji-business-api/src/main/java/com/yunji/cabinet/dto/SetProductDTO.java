package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.dto
 * @Title: SetProductDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-07 10:32:15      V1.0        HuaAo       新建类
 */

@Data
public class SetProductDTO {

    @ApiModelProperty("货柜二维码")
    private String qrcode;

    @ApiModelProperty("商品ID")
    private Long productId;

    @ApiModelProperty("站点ID")
    private Long siteId;

    @ApiModelProperty("货柜Ids")
    private Long[] containerIds;

    @ApiModelProperty("模板ID")
    private Long templateId;

    @ApiModelProperty("货柜格子信息")
    private List<ContainerCellDTO> cells;

    @ApiModelProperty("是否清空 true 清空 false 不清空")
    private boolean empty;

}