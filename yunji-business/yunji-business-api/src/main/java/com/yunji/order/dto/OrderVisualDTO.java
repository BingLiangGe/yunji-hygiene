package com.yunji.order.dto;


import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class OrderVisualDTO implements Serializable {
    private static final long serialVersionUID = -9999;
    //@ApiModelProperty("订单Code")
    private String orderCode;  // 订单Code
    //@ApiModelProperty("省")
    private String provinceName; // 省
    //@ApiModelProperty("市")
    private String cityName;    // 市
    //@ApiModelProperty("区")
    private String countyName;  // 区
    //@ApiModelProperty("省代码")
    private String provinceCode; // 省代码
    //@ApiModelProperty("市代码")
    private String cityCode;    // 市代码
    //@ApiModelProperty("区代码")
    private String countyCode;  // 区代码
    //@ApiModelProperty("网点ID")
    private Long siteId;    // 网点ID
    //@ApiModelProperty("网点名称")
    private String siteName;    //网点名称
    //@ApiModelProperty("代理ID")
    private Long agentId;   // 代理ID
    //@ApiModelProperty("代理名称")
    private String agentName;   // 代理名称
    private Long locationId;   // 代理ID
    //@ApiModelProperty("代理名称")
    private String locationName;
    //@ApiModelProperty("项目类型")
    private String systemCode;     // 项目类型
    //@ApiModelProperty("顾客名称")
    private String memberName;      // 顾客名称
    //@ApiModelProperty("顾客手机号")
    private String memberPhone;    // 顾客手机号
    private Integer productNums;
    //@ApiModelProperty("购买商品详情")
    private List<OrderVisualDetailDTO> detailList; // 购买商品详情
    //@ApiModelProperty("实付金额")
    private BigDecimal actualAmount;
    private String containerName;
    private String containerType;
    private String containerTypeName;
    private String chipImei;
    private String address;

    //@ApiModelProperty("下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;   // 下单时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
