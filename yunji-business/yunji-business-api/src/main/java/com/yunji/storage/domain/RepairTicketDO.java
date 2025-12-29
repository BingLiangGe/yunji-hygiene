package com.yunji.storage.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import com.yunji.common.base.IEventJbpm;
import com.yunji.storage.enums.RepairStatus;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.domain
 * @Title: RepairTicket
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-27 18:19:54      V1.0        HuaAo       新建类
 */
@TableName("v3_repair_ticket")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RepairTicketDO extends BaseDelFlagDO implements Serializable, IEventJbpm {

    private static final long serialVersionUID = -2069047547124891807L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("坏返单据ID")
    private Long repairId;

    @ApiModelProperty("坏返单据Code")
    @Excel(name = "坏返单据Code", width = 15)
    private String repairCode;

    @ApiModelProperty("报废单据ID")
    private Long discardId;

    @ApiModelProperty("报废单据Code")
    @Excel(name = "报废单据Code", width = 15)
    private String discardCode;

    @ApiModelProperty("发起单位")
    private Long belongId;

    @ApiModelProperty(value = "调出单位", required = true)
    private Long outBelongId;

    @ApiModelProperty("调入单位")
    private Long intoBelongId;

    @ApiModelProperty("坏返状态 0-草稿 1-已提交 2-待入库 3-已完成 4-已取消 5-作废")
    @Excel(name = "维修状态 0-草稿 1-已提交 2-待出库 3-待入库 4-已完成 5-已取消", width = 15)
    private Integer repairStatus;

    @ApiModelProperty(value = "附件（照片）", required = true)
    @Excel(name = "附件（照片）", width = 15)
    private String albumPics;

    @ApiModelProperty("申请人ID")
    private Long applyId;

    @ApiModelProperty("申请人所属ID")
    private Long applyBelongId;

    @ApiModelProperty("申请人姓名")
    @Excel(name = "申请人姓名", width = 15)
    private String applyName;

    @ApiModelProperty("申请人所属名称")
    @Excel(name = "申请人所属名称", width = 15)
    private String applyBelongName;

    @ApiModelProperty("申请时间")
    @Excel(name = "申请时间", width = 15)
    private Date applyTime;

    @ApiModelProperty("审核人ID")
    private Long auditId;

    @ApiModelProperty("审核人所属ID")
    private Long auditBelongId;

    @ApiModelProperty("审核人姓名")
    @Excel(name = "审核人姓名", width = 15)
    private String auditName;

    @ApiModelProperty("审核人所属名称")
    @Excel(name = "审核人所属名称", width = 15)
    private String auditBelongName;

    @ApiModelProperty("审核时间")
    @Excel(name = "审核时间", width = 15)
    private Date auditTime;

    @ApiModelProperty("审核状态 0-待审核 1-通过 2-驳回")
    @Excel(name = "审核状态 0-待审核 1-通过 2-驳回", width = 15)
    private Integer auditStatus;

    @ApiModelProperty("处理类型 1-返厂 2-报废")
    @Excel(name = "处理类型 1-返厂 2-报废", width = 15)
    private Integer handleType;

    @ApiModelProperty("坏返备注")
    @Excel(name = "坏返备注", width = 15)
    private String remark;

    @ApiModelProperty("驳回原因")
    @Excel(name = "驳回原因", width = 15)
    private String reason;

    @ApiModelProperty("备注信息")
    @Excel(name = "备注信息", width = 15)
    private String remarks;

    @Override
    public Long getId() {
        return this.repairId;
    }

    @Override
    public Integer getNewStatus() {
        return this.repairStatus;
    }

    @Override
    public String getNewStatusName() {
        return RepairStatus.get(this.repairStatus);
    }

    @Override
    public Integer getEventType() {
        return 0;
    }
}