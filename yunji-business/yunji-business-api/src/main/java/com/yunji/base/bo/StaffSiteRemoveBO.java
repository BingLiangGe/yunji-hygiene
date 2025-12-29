package com.yunji.base.bo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/13 15:43
 * @description : TODO
 **/
@Data
@Builder
public class StaffSiteRemoveBO {
    private Long id;
    private Long siteId;
    private Long staffId;
    private List<String> staffIds;
}
