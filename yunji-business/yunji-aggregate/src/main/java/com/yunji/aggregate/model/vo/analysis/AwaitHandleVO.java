package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.vo
 * @Title: AwaitHandleData
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-09-05 15:54:14      V1.0        HuaAo       新建类
 */
@Data
public class AwaitHandleVO {

    @ApiModelProperty("待审核单")
    private Map<Integer, Integer> auditMap;


    @ApiModelProperty("待入库单")
    private Integer intoStorage;

    @ApiModelProperty("待上传物流信息")
    private Integer expressStorage;
}