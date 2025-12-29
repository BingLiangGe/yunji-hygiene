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
 * @Title: RepairTicketParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-28 10:55:42      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairTicketParam extends SqlConcatParam {

    @ApiModelProperty("页码")
    private Integer pageNum;

    @ApiModelProperty("数量")
    private Integer pageSize;

    @ApiModelProperty("单据ID")
    private Long repairId;

    @ApiModelProperty("单据Code")
    private String repairCode;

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

    @ApiModelProperty("审核状态 0-待审核 1-通过 2-驳回")
    private Integer auditStatus;

    @ApiModelProperty("处理类型 1-坏返 2-报废")
    private Integer handleType;

    @ApiModelProperty("坏返状态 0-草稿 1-已提交 2-待入库 3-已完成 4-已取消 5-作废")
    private Integer repairStatus;

    @ApiModelProperty("开始时间")
    private String startTime;

    @ApiModelProperty("结束时间")
    private String closeTime;

}