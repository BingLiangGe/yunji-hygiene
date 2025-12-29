package com.yunji.cabinet.dto;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Project yunji-hygiene
 * @Package com.yunji.cabinet.dto
 * @FileName CabinetChipDTO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * @Company com
 * @Version 1.0
 * @Since JDK1.8.0_201
 * @CreateTime 2024-06-10 18:04:47
 * @Description 货柜芯片请求参数
 * @Modification History
 * Author					History Time			Version			Description
 * -------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-06-10 18:04:47		1.0				1.0
 */
public class CabinetChipDTO {
    @ApiModelProperty(value = "二维码Code", required = true)
    private String randomCode;

    @ApiModelProperty(value = "货柜外形ID", required = true)
    private Long shapeId;

    @ApiModelProperty("货柜格子数字,逗号分割")
    private String nums;

    public String getRandomCode() {
        return randomCode;
    }

    public void setRandomCode(String randomCode) {
        this.randomCode = randomCode;
    }

    public Long getShapeId() {
        return shapeId;
    }

    public void setShapeId(Long shapeId) {
        this.shapeId = shapeId;
    }

    public String getNums() {
        return nums;
    }

    public void setNums(String nums) {
        this.nums = nums;
    }
}