package com.yunji.aggregate.model.vo.base;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.yunji.common.annotation.Excel;
import com.yunji.common.convert.DecimalLeftTwo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/12/14 13:41
 * @description : TODO
 **/
@Data
public class StaffStatisticsVO implements Serializable {
    private static final long serialVersionUID = 4191905282575719292L;
    @Excel(name = "主键ID")
    @ApiModelProperty("主键ID")
    private Long id;

    @Excel(name = "员工编号", width = 15)
    @ApiModelProperty("员工编号")
    private String staffId;

    @Excel(name = "员工昵称/真实姓名", width = 15)
    @ApiModelProperty("员工昵称/真实姓名")
    private String staffName;

    @Excel(name = "员工性别(0:男 1:女)", width = 15)
    @ApiModelProperty("员工性别(0:男 1:女)")
    private Integer sex;

    @Excel(name = "年龄", width = 15)
    @ApiModelProperty("年龄")
    private Integer age;

    @Excel(name = "员工电话", width = 15)
    @ApiModelProperty("员工电话")
    private String staffTel;

    @Excel(name = "员工状态:0删除(禁用,离职);1显示(启用,在职)", width = 15)
    @ApiModelProperty("员工状态:0删除(禁用,离职);1显示(启用,在职)")
    private Integer status;

    @Excel(name = "测试状态 0-未开启 1-开启")
    @ApiModelProperty("测试状态 0-未开启 1-开启")
    private Integer testStatus;

    @Excel(name = "分成类型(0:不分成;1:按交易金额;2:按交易笔数;)", width = 15)
    @ApiModelProperty("分成类型(0:不分成;1:按交易金额;2:按交易笔数;)")
    private Integer scaleRatio;

    @Excel(name = "分成比例/每笔金额", width = 15)
    @ApiModelProperty("分成比例/每笔金额")
    private BigDecimal scale;

    @ApiModelProperty("负责区域")
    private String manageRegion;

    @Excel(name = "代理商ID", width = 15)
    @ApiModelProperty("代理商ID")
    private Long agentId;

    @Excel(name = "代理商名称", width = 15)
    @ApiModelProperty("代理商名称")
    private String agentName;

    @Excel(name = "网点ID", width = 15)
    @ApiModelProperty("网点ID")
    private Long siteId;

    @Excel(name = "网点名称", width = 15)
    @ApiModelProperty("网点名称")
    private String siteName;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @Excel(name = "累计收益", width = 15)
    @ApiModelProperty("累计收益")
    private BigDecimal earnAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @Excel(name = "提现金额", width = 15)
    @ApiModelProperty("提现金额")
    private BigDecimal cashAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @Excel(name = "账户余额", width = 15)
    @ApiModelProperty("账户余额")
    private BigDecimal remainAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
    @Excel(name = "冻结金额", width = 15)
    @ApiModelProperty("冻结金额")
    private BigDecimal frozenAmount;

    @JsonSerialize(using = DecimalLeftTwo.class)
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

    @ApiModelProperty("合作方式 0-代理合作 1-自营")
    @Excel(name = "合作方式 0-代理合作 1-自营", width = 15)
    private Integer cooperateWay;

    @ApiModelProperty("点位数量")
    private Integer locationNums;

    @ApiModelProperty("创建时间")
    private String createTime;

    public BigDecimal getEarnAmount() {
        return this.earnAmount.subtract(this.refundAmount);
    }
}
