package com.yunji.coupon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.base.PageDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.Set;

/**
 * @author : peter-zhu
 * @date : 2024/10/22 19:57
 * @description : TODO
 **/
@Data
public class CouponTmplPageDTO extends PageDTO {
    @ApiModelProperty("优惠券名称")
    private String couponName;
    @ApiModelProperty("优惠券状态 0 未开始 1 已开始 2 已结束")
    private Set<Integer> statusList;
    @ApiModelProperty("创建开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeS;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建结束时间")
    private Date createTimeE;
}
