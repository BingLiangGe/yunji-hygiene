package com.yunji.common.base;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2024/10/22 19:25
 * @description : TODO
 **/
@Data
public class BaseDelFlagDO implements ParamsHandleDTO, Serializable {
    // 单独一个类 是因为有的根本不需要假删除，比如关系表就去直接继承BaseDO 关系表是真删除
    private static final long serialVersionUID = -8715424234155355890L;
    /**
     * 创建人ID
     */
    @ApiModelProperty("创建人ID")
    private Long creator;
    /**
     * 创建人名称
     */
    @Excel(name = "创建人名称")
    @ApiModelProperty("创建人名称")
    private String createName;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private Date createTime;
    /**
     * 更新人ID
     */
    @ApiModelProperty("更新人ID")
    private Long updater;

    /**
     * 更新人名称
     */
    @Excel(name = "更新人名称")
    @ApiModelProperty("更新人名称")
    private String updateName;
    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间", dateFormat = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("更新时间")
    private Date updateTime;

    @TableLogic
    @ApiModelProperty("删除状态 0-未删除 1-已删除")
    //@Excel(name = "删除状态 0-未删除 1-已删除")
    private Integer delFlag;
}
