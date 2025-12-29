package com.yunji.storage.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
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
 * @Title: StorageTicket
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-16 14:23:42      V1.0        HuaAo       新建类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "v3_storage_ticket")
public class StorageTicketDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = 4131782711622720681L;

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("单据ID")
    private Long ticketId;

    @ApiModelProperty("单据编号")
    @Excel(name = "单据编号", width = 15)
    private String ticketCode;

    @ApiModelProperty("商品种类")
    @Excel(name = "商品种类", width = 15)
    private Integer productType;

    @ApiModelProperty("业务单ID")
    private Long businessId;

    @ApiModelProperty("业务类型 0-无 1-调拨单 2-坏返单 3-维修单 4-盘点单 5-生产单 6-采购单 7-退货单 8-废品单 9-其他 ")
    @Excel(name = "业务类型 0-无 1-调拨单 2-坏返单 3-维修单 4-盘点单 5-生产单 6-采购单 7-退货单 8-废品单 9-其他 ", width = 15)
    private Integer businessType;

    @ApiModelProperty("业务单号")
    @Excel(name = "业务单号", width = 15)
    private String businessCode;

    @ApiModelProperty("单据状态 1-待出入库 2-已出入库 3-部分出入库 4-已取消")
    @Excel(name = "单据状态 1-待出入库 2-已出入库 3-部分出入库 4-已取消", width = 15)
    private Integer storageStatus;

    @ApiModelProperty("单据类型 1-入库 2-出库")
    @Excel(name = "单据类型 1-入库 2-出库", width = 15)
    private Integer storageType;

    @ApiModelProperty("使用状态 0-启用 1-停用")
    @Excel(name = "使用状态 0-启用 1-停用")
    private Integer useStatus;

    @ApiModelProperty("物流ID")
    private Long expressId;

    @ApiModelProperty("操作人ID")
    private Long operateId;

    @ApiModelProperty("操作人姓名")
    @Excel(name = "操作人姓名", width = 15)
    private String operateName;

    @ApiModelProperty("出入库时间/操作时间")
    @Excel(name = "出入库时间/操作时间", width = 15)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    @ApiModelProperty("操作状态 0-未操作 1-已填写物流 2-已上传附件")
    @Excel(name = "操作状态 0-位操作 1-已填写物流 2-已上传附件")
    private Integer operateStatus;

    @ApiModelProperty("所属单位ID")
    private Long belongId;

    @ApiModelProperty("附件(照片)")
    @Excel(name = "附件(照片)", width = 15)
    private String albumPics;

    @ApiModelProperty("单据备注")
    @Excel(name = "单据备注", width = 15)
    private String remark;

    @ApiModelProperty("平台创建/是否可删除 0-否 1-是")
    private Integer deletable;

    @ApiModelProperty("备注信息")
    @Excel(name = "备注信息", width = 15)
    private String remarks;

}