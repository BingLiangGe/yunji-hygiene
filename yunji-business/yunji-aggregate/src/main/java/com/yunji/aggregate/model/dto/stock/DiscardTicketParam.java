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
 * @Title: DiscardTicketParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-26 09:24:31      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscardTicketParam extends SqlConcatParam {

    @ApiModelProperty("页码")
    private Integer pageNum;

    @ApiModelProperty("数量")
    private Integer pageSize;

    @ApiModelProperty("通用编码")
    private String code;

    @ApiModelProperty("单据ID")
    private Long discardId;

    @ApiModelProperty("单据编码")
    private String discardCode;

    @ApiModelProperty("所属单位")
    private Long belongId;

    @ApiModelProperty("草稿所属ID")
    private Long draftBelongId;

    @ApiModelProperty("用户所属ID")
    private Long userBelongId;

    @ApiModelProperty("父级所属ID")
    private Long parentId;

    @ApiModelProperty("所属单位Ids")
    private List<Long> belongIds;

    @ApiModelProperty("出库单位")
    private Long outBelongId;

    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    @ApiModelProperty("报废状态")
    private Integer discardStatus;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String closeTime;

}