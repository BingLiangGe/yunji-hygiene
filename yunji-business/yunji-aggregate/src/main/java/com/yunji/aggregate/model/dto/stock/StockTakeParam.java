package com.yunji.aggregate.model.dto.stock;

import com.yunji.common.base.SqlConcatParam;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: StockTakeParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-30 14:31:25      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockTakeParam extends SqlConcatParam {

    @ApiModelProperty("分页")
    private Integer pageNum;

    @ApiModelProperty("数量")
    private Integer pageSize;

    @ApiModelProperty("单据ID")
    private Long stocktakeId;

    @ApiModelProperty("单据编码")
    private String stocktakeCode;

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("草稿所属ID")
    private Long draftBelongId;

    @ApiModelProperty("父级所属ID")
    private Long parentId;

    @ApiModelProperty("所属单位Ids")
    private List<Long> belongIds;

    @ApiModelProperty("盘点标题")
    private String stocktakeTitle;

    @ApiModelProperty("盘点类型")
    private Integer stocktakeType;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("盘点状态")
    private Integer stocktakeStatus;

    @ApiModelProperty("提交开始时间")
    private String startTime;

    @ApiModelProperty("提交结束时间")
    private String closeTime;

}