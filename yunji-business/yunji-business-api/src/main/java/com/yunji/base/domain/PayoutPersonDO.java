package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.domain
 * @Title: PayoutPerson
 * @Description: 转账人员信息
 * History:
 * Date						Version			Author			Summary
 * ========================================================================
 * 2024-04-28 10:21:33		V1.0			HuaAo		新建类
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_payout_person")
public class PayoutPersonDO extends BaseDelFlagDO implements Serializable {
    private static final long serialVersionUID = -705441688746973588L;

    @Excel(name = "人员ID")
    @ApiModelProperty(value = "人员ID")
    @TableId(type = IdType.AUTO)
    private Long personId;

    @ApiModelProperty(value = "所属ID")
    private Long belongId;

    @Excel(name = "转账账户")
    @ApiModelProperty(value = "转账账户", required = true)
    private String account;

    @Excel(name = "真实姓名")
    @ApiModelProperty(value = "真实姓名", required = true)
    private String realName;

    @Excel(name = "转账方式(1:微信支付;2:阿里支付;)")
    @ApiModelProperty(value = "转账方式(1:微信支付;2:阿里支付;)", required = true)
    private Integer payMode;

    @Excel(name = "用户ID")
    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @Excel(name = "用户名称")
    @ApiModelProperty(value = "用户名称")
    private String userName;

    @Excel(name = "用户类型(00:管理员;01:测试;02:平台;11:代理商;12:员工;21客户)")
    @ApiModelProperty(value = "用户类型(00:管理员;01:测试;02:平台;11:代理商;12:员工;21客户)")
    private String userType;

    @Excel(name = "微信openId")
    @ApiModelProperty(value = "微信openId")
    private String openId;
}