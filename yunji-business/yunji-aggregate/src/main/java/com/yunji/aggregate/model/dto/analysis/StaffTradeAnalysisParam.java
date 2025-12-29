package com.yunji.aggregate.model.dto.analysis;

import lombok.Builder;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/20 13:25
 * @description : TODO
 **/
@Data
@Builder
public class StaffTradeAnalysisParam {
    private Long staffId;
    private Integer day;
    private String month;
}
