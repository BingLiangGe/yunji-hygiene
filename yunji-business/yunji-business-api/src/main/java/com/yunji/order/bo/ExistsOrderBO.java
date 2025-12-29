package com.yunji.order.bo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/17 10:11
 * @description : TODO
 **/
@Builder
@Data
public class ExistsOrderBO {
    private Long agentId;
    private List<Integer> statusList;
    private Integer orderStatus;
    private Long containerId;
    private Long memberId;
}
