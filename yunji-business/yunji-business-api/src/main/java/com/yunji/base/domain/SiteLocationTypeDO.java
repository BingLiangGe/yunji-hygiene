package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDelFlagDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@TableName("tm_site_location_type")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SiteLocationTypeDO extends BaseDelFlagDO {

    @TableId(type = IdType.AUTO)
    private Long locationTypeId;

    private String locationTypeName;

}
