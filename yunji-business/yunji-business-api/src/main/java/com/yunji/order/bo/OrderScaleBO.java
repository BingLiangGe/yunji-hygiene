package com.yunji.order.bo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/29 10:33
 * @description : TODO
 **/
@Builder
@Data
public class OrderScaleBO {
    private Long orderId;
    private List<Integer> scaleTypeList;
    // 可能是订单号  可能是退款单号
    private String dataCode;
}
