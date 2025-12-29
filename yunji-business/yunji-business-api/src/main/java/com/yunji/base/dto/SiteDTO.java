package com.yunji.base.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.base.domain.SiteScaleDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.user.dto
 * @FileName SiteDTO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-05-31 16:19:18
 * @Description 网点请求参数
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-05-31 16:19:18		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
public class SiteDTO implements Serializable {
    private static final long serialVersionUID = 1823257416847158533L;

    private final Map<String, Object> map = new ConcurrentHashMap<>();

    @ApiModelProperty("网点ID")
    private Long id;

    @ApiModelProperty(value = "网点类型", required = true)
    private Integer siteType;

    @ApiModelProperty(value = "网点名称", required = true)
    private String siteName;

    @ApiModelProperty(value = "网点联系人", required = true)
    private String siteContacts;

    @ApiModelProperty(value = "网点联系人手机号", required = true)
    private String siteTel;

    @ApiModelProperty("省份名称")
    private String provinceName;

    @ApiModelProperty("省份代码")
    private String provinceCode;

    @ApiModelProperty("城市名称")
    private String cityName;

    @ApiModelProperty("城市代码")
    private String cityCode;

    @ApiModelProperty("区县名称")
    private String countyName;

    @ApiModelProperty("区县代码")
    private String countyCode;

    @ApiModelProperty("网点地址")
    private String region;

    @ApiModelProperty("网点详细地址")
    private String address;

    @ApiModelProperty("代理商ID")
    private Long agentId;

    private String agentName;

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty("自定义价格, 默认为0")
    private Integer customPrice;

    @ApiModelProperty(value = "提点设置 0-不分成 1-按交易金额 2-按交易笔数 3 按年限(合同日期不能为空)  默认为:0 ")
    private Integer scaleType;

    @ApiModelProperty("网点分成合同开始日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date siteScaleDates;

    @ApiModelProperty("网点分成合同结束日期")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date siteScaleDatee;

    @ApiModelProperty("网点分润列表")
    private List<SiteScaleDO> siteScaleList;

    @ApiModelProperty("网点合作方式 0-合作代理 1-自营代理")
    private Integer cooperateWay;

    @ApiModelProperty(value = "分成比例/每笔金额, 默认:0")
    private BigDecimal scale;

    private Long auditId;

    public void set(String k, Object v) {
        if (k == null || v == null) {
            return;
        }
        map.putIfAbsent(k, v);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String k) {
        if (!map.containsKey(k)) {
            return null;
        }
        return (T) map.get(k);
    }

}