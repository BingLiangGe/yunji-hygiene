package com.yunji.base.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.params
 * @Title: WalletParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-26 09:35:18      V1.0        HuaAo       新建类
 */
@Data
public class WalletParam extends PageDTO {

    @ApiModelProperty("角色类型")
    private String belongType;

    @ApiModelProperty("账户名称")
    private String belongName;

    @ApiModelProperty("手机号")
    private String phoneNumber;

    @ApiModelProperty("货柜数排序 0-正序 1-倒序")
    private Integer containerNumsOrder;

    @ApiModelProperty("分润比例排序 0-正序 1-倒序")
    private Integer scaleRatioOrder;

    @ApiModelProperty("钱包余额排序 0-正序 1-倒序")
    private Integer remainAmountOrder;

    @ApiModelProperty("冻结金额排序 0-正序 1-倒序")
    private Integer frozenAmountOrder;

    @ApiModelProperty("已提现金额排序 0-正序 1-倒序")
    private Integer cashAmountOrder;

    @ApiModelProperty("累计收益排序 0-正序 1-倒序")
    private Integer earnAmountOrder;

}