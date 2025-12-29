package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.annotation.Excel;
import com.yunji.common.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.domain
 * @FileName CabinetSite.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-06-06 16:03:37
 * @Description 货柜网点信息
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-09 18:09:05		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_container_site")
@NoArgsConstructor
public class CabinetSiteDO extends BaseDO implements Serializable {
    private static final long serialVersionUID = 2832641531963459815L;

    @ApiModelProperty("主键")
    @TableId(type = IdType.AUTO)
    @Excel(name = "主键", width = 15)
    private Long id;
    @ApiModelProperty("货柜ID")
    @Excel(name = "货柜ID", width = 15)
    private Long containerId;
    @ApiModelProperty("经理用户ID")
    @Excel(name = "经理用户ID", width = 15)
    private Long managerId;
    @ApiModelProperty("网点ID")
    @Excel(name = "网点ID", width = 15)
    private Long siteId;

    @ApiModelProperty("数据状态")
    @TableLogic
    @Excel(name = "数据状态", width = 15)
    private Integer status;

    public CabinetSiteDO(Long containerId, Long siteId, Integer status) {
        this.containerId = containerId;
        this.siteId = siteId;
        this.status = status;
    }
}
