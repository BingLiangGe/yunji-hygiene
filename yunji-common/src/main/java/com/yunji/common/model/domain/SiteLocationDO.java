package com.yunji.common.model.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDelFlagDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@TableName("tm_site_location")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SiteLocationDO extends BaseDelFlagDO {

    @TableId(type = IdType.AUTO)
    private Long locationId;

    private String locationName;
    private Long belongId;
    private Long locationTypeId;
    private Long siteId;
    private Long agentId;
    private String provinceName;
    private String cityName;
    private String countyName;
    private String provinceCode;
    private String cityCode;
    private String countyCode;
    private String region;
    private String address;
    private String remarks;
    private BigDecimal staffSumScale;

}
