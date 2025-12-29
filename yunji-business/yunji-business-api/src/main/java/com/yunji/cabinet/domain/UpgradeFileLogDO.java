package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.domain
 * @Title: CabinetVersionLog
 * @Description: TODO:
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-02 11:39:59      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_upgrade_log")
@NoArgsConstructor
@AllArgsConstructor
public class UpgradeFileLogDO extends BaseDelFlagDO {

    @ApiModelProperty("日志ID")
    @Excel(name = "日志ID")
    @TableId(type = IdType.AUTO)
    private Long logId;

    @ApiModelProperty("版本文件ID")
    @Excel(name = "版本文件ID")
    private Long fileId;

    @ApiModelProperty("版本文件名")
    @Excel(name = "版本文件名")
    private String fileName;

    @ApiModelProperty("版本")
    @Excel(name = "版本")
    private String version;

    @ApiModelProperty("货柜ID")
    @Excel(name = "货柜ID")
    private Long containerId;

    @ApiModelProperty("芯片IMEI")
    @Excel(name = "芯片IMEI")
    private String chipImei;

    @ApiModelProperty("二维码")
    @Excel(name = "二维码")
    private String qrcode;

    @ApiModelProperty("操作人ID")
    @Excel(name = "操作人ID")
    private Long operateId;

    @ApiModelProperty("操作人姓名")
    @Excel(name = "操作人姓名")
    private String operateName;

    @ApiModelProperty("操作时间")
    @Excel(name = "操作时间")
    private Date operateTime;

    @ApiModelProperty("状态")
    @Excel(name = "状态")
    private Integer status;


}