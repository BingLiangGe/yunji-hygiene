package com.yunji.storage.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class AllocateSelectQueryBO {

    @ApiModelProperty("单据单号")
    @Length(message = "单据编号不能超过{}个字符", max = 20)
    private String allocateCode;

    public AllocateSelectQueryBO(String allocateCode) {
        this.allocateCode = allocateCode;
    }
}
