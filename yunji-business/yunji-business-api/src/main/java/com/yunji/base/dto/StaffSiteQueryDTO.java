package com.yunji.base.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/13 15:13
 * @description : TODO
 **/
@Data
@Builder
public class StaffSiteQueryDTO {
    private Long staffId;
    private Long siteId;
    private List<Long> siteIds;
}
