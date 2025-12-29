package com.yunji.common.model.domain;

import com.yunji.common.annotation.Excel;
import com.yunji.common.annotation.Excel.ColumnType;
import com.yunji.common.base.ParamsHandleDTO;
import com.yunji.common.base.RuoYiBaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

/**
 * 参数配置表 sys_config
 *
 * @author yunji
 */
@Data
public class SysConfigDO extends RuoYiBaseEntity implements Serializable, ParamsHandleDTO {
    private static final long serialVersionUID = 1L;

    /**
     * 参数主键
     */
    @ApiModelProperty("参数主键")
    @Excel(name = "参数主键", cellType = ColumnType.NUMERIC)
    private Long configId;

    /**
     * 参数名称
     */
    @ApiModelProperty("参数名称")
    @Excel(name = "参数名称")
    private String configName;

    /**
     * 参数键名
     */
    @ApiModelProperty("参数键名")
    @Excel(name = "参数键名")
    private String configKey;

    /**
     * 参数键值
     */
    @ApiModelProperty("参数键值")
    @Excel(name = "参数键值")
    private String configValue;

    /**
     * 系统内置（Y是 N否）
     */
    @ApiModelProperty("系统内置（Y是 N否）")
    @Excel(name = "系统内置", readConverterExp = "Y=是,N=否")
    private String configType;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("configId", getConfigId())
                .append("configName", getConfigName())
                .append("configKey", getConfigKey())
                .append("configValue", getConfigValue())
                .append("configType", getConfigType())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("remark", getRemark())
                .toString();
    }
}
