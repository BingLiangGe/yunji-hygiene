package com.yunji.base.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunji.common.base.BaseDelFlagDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.domain
 * @Title: Malfunction
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 14:31:41      V1.0        HuaAo       新建类
 */
@Data
@TableName("tt_malfunction")
public class MalfunctionDO extends BaseDelFlagDO {

    @TableId(type = IdType.AUTO)
    @ApiModelProperty("故障类型ID")
    private Long malfunctionId;

    @ApiModelProperty("类型名称")
    private String malfunctionName;

    @ApiModelProperty("故障说明")
    private String malfunctionExplain;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("备注")
    private String remarks;
}