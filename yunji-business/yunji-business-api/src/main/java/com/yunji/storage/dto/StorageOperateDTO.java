package com.yunji.storage.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.dto
 * @Title: StorageOperateDTO
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-22 15:13:51      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class StorageOperateDTO {

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("出入库类型")
    private Integer storageType;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("业务单号")
    private String businessCode;

    @ApiModelProperty("商品信息")
    private List<StockDTO> list;

}