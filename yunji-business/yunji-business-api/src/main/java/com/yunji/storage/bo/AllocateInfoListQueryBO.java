package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.params
 * @Title: AllocateInfoParam
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-20 17:19:49      V1.0        HuaAo       新建类
 */

public class AllocateInfoListQueryBO {

    @ApiModelProperty("详情ID")
    private Long infoId;

    @ApiModelProperty("调拨单据ID")
    private Long allocateId;

    @ApiModelProperty("调拨单号")
    private String allocateCode;

    public AllocateInfoListQueryBO() {
    }

    public AllocateInfoListQueryBO(Long allocateId) {
        this.allocateId = allocateId;
    }

    public Long getInfoId() {
        return infoId;
    }

    public void setInfoId(Long infoId) {
        this.infoId = infoId;
    }

    public Long getAllocateId() {
        return allocateId;
    }

    public void setAllocateId(Long allocateId) {
        this.allocateId = allocateId;
    }

    public String getAllocateCode() {
        return allocateCode;
    }

    public void setAllocateCode(String allocateCode) {
        this.allocateCode = allocateCode;
    }
}