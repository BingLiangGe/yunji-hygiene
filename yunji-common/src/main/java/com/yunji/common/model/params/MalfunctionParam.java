package com.yunji.common.model.params;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.params
 * @Title: MalfunctionParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 14:36:27      V1.0        HuaAo       新建类
 */
@Data
public class MalfunctionParam extends PageDTO {

    @ApiModelProperty("类型名称")
    private String malfunctionName;

}