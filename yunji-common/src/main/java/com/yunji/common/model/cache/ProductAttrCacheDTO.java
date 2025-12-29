package com.yunji.common.model.cache;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author : peter-zhu
 * @date : 2025/3/13 15:06
 * @description : TODO
 **/
@Data
@NoArgsConstructor
public class ProductAttrCacheDTO {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("关联ID")
    @Excel(name = "关联ID", width = 15)
    private Long bindId;

    @ApiModelProperty("商品ID")
    @Excel(name = "商品ID", width = 15)
    private Long productId;

    @ApiModelProperty("属性ID")
    @Excel(name = "属性ID", width = 15)
    private Long attrId;

    @ApiModelProperty("属性名")
    @Excel(name = "属性名", width = 15)
    private String attrName;

    @ApiModelProperty("属性值ID")
    @Excel(name = "属性值ID", width = 15)
    private Long valueId;

    @ApiModelProperty("属性值")
    @Excel(name = "属性值", width = 15)
    private String attrValue;
}
