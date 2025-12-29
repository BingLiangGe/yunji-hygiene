package com.yunji.common.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Package com.yunji.user.domain
 * FileName:	Staff.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-07 01:38:09
 * Description:
 * 员工信息
 * Modification History:
 * Author					Date					Version         Description
 * -------------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-04-07 01:38:09     1.0             1.0 Version
 */
@TableName("staff")
@Data
public class StaffDO extends BaseDelFlagDO implements Serializable {
    private static final long serialVersionUID = 4191905282575719292L;

    @Excel(name = "主键ID")
    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("belongId")
    private Long belongId;

    @Excel(name = "员工编号", width = 15)
    @ApiModelProperty("员工编号")
    private String staffId;

    @Excel(name = "员工昵称/真实姓名", width = 15)
    @ApiModelProperty("员工昵称/真实姓名")
    private String staffName;

    @Excel(name = "员工密码", width = 15)
    @ApiModelProperty("员工密码")
    private String staffPwd;

    @Excel(name = "员工性别(0:男 1:女)", width = 15)
    @ApiModelProperty("员工性别(0:男 1:女)")
    private Integer sex;

    @Excel(name = "年龄", width = 15)
    @ApiModelProperty("年龄")
    private Integer age;

    @Excel(name = "密码盐", width = 15)
    @ApiModelProperty("密码盐")
    private String salt;

    @Excel(name = "员工电话", width = 15)
    @ApiModelProperty("员工电话")
    private String staffTel;

    @ApiModelProperty("管理区域")
    private String manageRegion;

    @Excel(name = "员工状态:1删除(禁用,离职);0显示(启用,在职)", width = 15)
    @ApiModelProperty("员工状态:1删除(禁用,离职);0显示(启用,在职)")
    private Integer status;

    @Excel(name = "测试状态 0-未开启 1-开启")
    @ApiModelProperty("测试状态 0-未开启 1-开启")
    private Integer testStatus;

    @Excel(name = "分成类型(0:不分成;1:按交易金额;2:按交易笔数;3 按比例)", width = 15)
    @ApiModelProperty("分成类型(0:不分成;1:按交易金额;2:按交易笔数; 3 按比例)")
    private Integer scaleType;

    @Excel(name = "分成比例/每笔金额", width = 15)
    @ApiModelProperty("分成比例/每笔金额")
    private BigDecimal scaleRatio;

    @Excel(name = "代理商ID", width = 15)
    @ApiModelProperty("代理商ID")
    private Long agentId;

    @Excel(name = "代理商名称", width = 15)
    @ApiModelProperty("代理商名称")
    private String agentName;

    @Excel(name = "网点用户ID", width = 15)
    @ApiModelProperty("网点用户ID")
    private Long managerId;

    @Excel(name = "网点用户名称", width = 15)
    @ApiModelProperty("网点用户名称")
    private String managerName;

    @Excel(name = "累计收益", width = 15)
    @ApiModelProperty("累计收益")
    private BigDecimal earnAmount;

    @Excel(name = "提现金额", width = 15)
    @ApiModelProperty("提现金额")
    private BigDecimal cashAmount;

    @Excel(name = "账户余额", width = 15)
    @ApiModelProperty("账户余额")
    private BigDecimal remainAmount;

    @Excel(name = "冻结金额", width = 15)
    @ApiModelProperty("冻结金额")
    private BigDecimal frozenAmount;

    @Excel(name = "退款金额", width = 15)
    @ApiModelProperty("退款金额")
    private BigDecimal refundAmount;

    @Excel(name = "补货次数", width = 15)
    @ApiModelProperty("补货次数")
    private Integer fillCargoCount;

    @Excel(name = "员工端openid", width = 15)
    @ApiModelProperty("员工端openid")
    private String openid;

    @Excel(name = "确定员工唯一标识", width = 15)
    @ApiModelProperty("确定员工唯一标识")
    private String unionid;

    // token 映射唯一ID
    @TableField(exist = false)
    private String token;

    @TableField(exist = false)
    private Long siteId;
    @TableField(exist = false)
    private String siteName;

    public String getSiteName() {
        return this.getManagerName();
    }

    public Long getSiteId() {
        return this.getManagerId();
    }

    public Integer getScaleType() {
        return this.scaleRatio != null && this.scaleRatio.compareTo(BigDecimal.ZERO) > 0 ? 3 : 0;
    }
}
