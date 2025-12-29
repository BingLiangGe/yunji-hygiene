package com.yunji.aggregate.model.vo.base;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/11/7 16:50
 * @description : TODO
 **/
@Data
@TableName("tt_site_scale")
public class SiteScaleVO extends BaseDO {
    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;
    @ApiModelProperty("审核ID")
    private Long auditId;
    @ApiModelProperty("网点ID")
    private Long siteId;
    @ApiModelProperty("名称")
    private String scaleName;
    @ApiModelProperty("分润比例")
    private BigDecimal scaleRatio;
    @ApiModelProperty("年")
    private Integer scaleYear;
}
