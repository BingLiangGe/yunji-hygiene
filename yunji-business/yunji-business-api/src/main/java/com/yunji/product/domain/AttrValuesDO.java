package com.yunji.product.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.product.domain
 * @Title: AttrValues
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 11:15:40      V1.0        HuaAo       新建类
 */
@EqualsAndHashCode(callSuper = true)
@TableName("v3_attr_values")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttrValuesDO extends BaseDelFlagDO implements Serializable {

    private static final long serialVersionUID = -7647559211180578575L;

    @ApiModelProperty("属性值ID")
    @TableId(type = IdType.AUTO)
    private Long valueId;

    @ApiModelProperty("属性ID")
    private Long attrId;

    @ApiModelProperty("属性值")
    private String attrValue;

    @ApiModelProperty("状态 0-启用 1-未启用")
    private Integer status;

}