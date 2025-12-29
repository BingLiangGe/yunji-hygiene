package com.yunji.order.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author : peter-zhu
 * @date : 2024/11/30 11:37
 * @description : TODO
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrderUnFrozenBO {
    private Long orderId;
    private Integer orderStatus;
    private Long siteId;
    private Long agentId;
    private Integer frozen;
    private String orderCode;
}
