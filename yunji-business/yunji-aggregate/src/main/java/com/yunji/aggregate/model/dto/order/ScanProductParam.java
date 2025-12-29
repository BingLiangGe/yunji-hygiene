package com.yunji.aggregate.model.dto.order;

import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @author : peter-zhu
 * @date : 2025/6/23 15:05
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class ScanProductParam extends PageDTO {
    @ApiModelProperty("扫码时间戳码")
    private String scanCode;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "时间开始")
    private LocalDate scanTimeS;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "时间结束")
    private LocalDate scanTimeE;
    @ApiModelProperty("货柜id")
    private Long containerId;
}
