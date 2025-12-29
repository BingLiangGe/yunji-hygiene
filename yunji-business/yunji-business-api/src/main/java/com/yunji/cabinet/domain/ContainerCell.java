package com.yunji.cabinet.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;


@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "t_container_cell", description = "货柜格子信息")
@Data
@TableName("t_container_cell")
public class ContainerCell extends BaseDelFlagDO implements Serializable {
    private static final long serialVersionUID = -6138070539751882546L;

    public ContainerCell() {
    }

    @ApiModelProperty("主键ID")
    @TableId(type = IdType.AUTO)
    private Long cellId;

    @ApiModelProperty(value = "货柜ID")
    private Long containerId;

    @ApiModelProperty(value = "商品ID", required = true)
    private Long productId;

    @ApiModelProperty(value = "格子号", required = true)
    private Integer ordinal;

    @ApiModelProperty("格子状态 0 无货 1 满货 2 缺货")
    private Integer status;

    @ApiModelProperty("消息发送 0-未发送 1-已发送")
    private Integer sendStatus;

    @ApiModelProperty(value = "状态最后更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date statusUpdateTime;

    @ApiModelProperty("商品数量")
    private Integer productQuantity;

    @ApiModelProperty("最大商品上限")
    private Integer ceilingQuantity;

    @ApiModelProperty("设备实际数量")
    private Integer deviceQuantity;

    @ApiModelProperty("红外异常状态")
    private Integer infraredStatus;

    @ApiModelProperty("红外检测距离")
    private Integer distance;

    public ContainerCell(Long containerId, Integer ordinal, Long productId) {
        this.containerId = containerId;
        this.ordinal = ordinal;
        this.productId = productId;
    }
}
