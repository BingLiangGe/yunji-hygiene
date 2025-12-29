package com.yunji.base.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Date;

;


/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.user.dto
 * @FileName SiteDTO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-08 16:19:18
 * @Description 代理商请求参数
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-08 16:19:18		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AgentDTO extends BaseDTO {
    private static final long serialVersionUID = 2988918527725704008L;

    @ApiModelProperty("主键ID")
    @Excel(name = "主键ID", width = 15)
    private Long id;

    @ApiModelProperty("代理商ID")
    private Long agentId;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("代理商名称")
    @Excel(name = "代理商名称", width = 15)
    private String agentName;

    @ApiModelProperty("代理商手机号")
    @Excel(name = "代理商手机号", width = 15)
    private String agentTel;

    @ApiModelProperty("代理商ID")
    private Long belongId;

    @ApiModelProperty("密码")
    private String password;

    @ApiModelProperty("省份名称")
    @Excel(name = "省份名称", width = 15)
    private String provinceName;

    @ApiModelProperty("省份代码")
    private String provinceCode;

    @ApiModelProperty("城市名称")
    @Excel(name = "城市名称", width = 15)
    private String cityName;

    @ApiModelProperty("城市代码")
    private String cityCode;

    @ApiModelProperty("区县名称")
    @Excel(name = "区县名称", width = 15)
    private String countyName;

    @ApiModelProperty("区县代码")
    @Excel(name = "区县代码", width = 15)
    private String countyCode;

    @ApiModelProperty("地址")
    @Excel(name = "地址", width = 15)
    private String region;

    @ApiModelProperty("详细地址")
    @Excel(name = "详细地址", width = 15)
    private String address;

    @ApiModelProperty("货柜上限")
    @Excel(name = "货柜上限", width = 15)
    private Integer containerLimit;

    @ApiModelProperty("合作方式 0-代理合作 1-自营")
    @Excel(name = "合作方式 0-代理合作 1-自营", width = 15)
    private Integer cooperateWay;

    @ApiModelProperty("平台分成比例(%)")
    private BigDecimal platformScale;

    @ApiModelProperty("代理商分成比例(%)")
    private BigDecimal agentScale;

    @ApiModelProperty("合作方式 0-代理合作 1-自营")
    @Excel(name = "合作方式 0-代理合作 1-自营", width = 15)
    private Integer agentMode;

    @ApiModelProperty("代理商分成比例(%)")
    private BigDecimal scaleRatio;

    @ApiModelProperty("平台分成比例(%)")
    private BigDecimal deductRatio;

    @ApiModelProperty("累计收益")
    @Excel(name = "累计收益", width = 15)
    private BigDecimal earnAmount;

    @ApiModelProperty("提现金额")
    @Excel(name = "提现金额", width = 15)
    private BigDecimal cashAmount;

    @ApiModelProperty("账户余额")
    @Excel(name = "账户余额", width = 15)
    private BigDecimal remainAmount;

    @ApiModelProperty("冻结金额")
    @Excel(name = "冻结金额", width = 15)
    private BigDecimal frozenAmount;

    @ApiModelProperty("创建时间")
    @Excel(name = "创建时间", width = 15, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @Override
    public String toString() {
        return "AgentDTO{" + "id=" + id
                + ", agentId=" + agentId
                + ", agentName='" + agentName + '\''
                + ", agentTel='" + agentTel + '\''
                + ", belongId=" + belongId
                + ", password='" + password + '\''
                + ", provinceName='" + provinceName + '\''
                + ", provinceCode='" + provinceCode + '\''
                + ", cityName='" + cityName + '\''
                + ", cityCode='" + cityCode + '\''
                + ", countyName='" + countyName + '\''
                + ", countyCode='" + countyCode + '\''
                + ", region='" + region + '\''
                + ", address='" + address + '\''
                + ", containerLimit=" + containerLimit
                + ", cooperateWay=" + cooperateWay
                + ", platformScale=" + platformScale
                + ", agentScale=" + agentScale
                + ", agentMode=" + agentMode
                + ", scaleRatio=" + scaleRatio
                + ", deductRatio=" + deductRatio
                + ", earnAmount=" + earnAmount
                + ", cashAmount=" + cashAmount
                + ", remainAmount=" + remainAmount
                + ", frozenAmount=" + frozenAmount
                + ", createTime=" + createTime;
    }
}
