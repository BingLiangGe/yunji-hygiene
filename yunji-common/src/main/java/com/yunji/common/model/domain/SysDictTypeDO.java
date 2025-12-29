package com.yunji.common.model.domain;

import com.yunji.common.annotation.Excel;
import com.yunji.common.annotation.Excel.ColumnType;
import com.yunji.common.base.RuoYiBaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

;

/**
 * 字典类型表 sys_dict_type
 *
 * @author yunji
 */
@Data
public class SysDictTypeDO extends RuoYiBaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 字典主键
     */
    @ApiModelProperty("字典主键")
    @Excel(name = "字典主键", cellType = ColumnType.NUMERIC)
    private Long dictId;

    /**
     * 字典名称
     */
    @ApiModelProperty("字典名称")
    @Excel(name = "字典名称")
    private String dictName;

    /**
     * 字典类型
     */
    @ApiModelProperty("字典类型")
    @Excel(name = "字典类型")
    private String dictType;

    /**
     * 状态（0正常 1停用）
     */
    @ApiModelProperty("状态 0-正常 1-停用")
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;


    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("dictId", getDictId())
                .append("dictName", getDictName())
                .append("dictType", getDictType())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
