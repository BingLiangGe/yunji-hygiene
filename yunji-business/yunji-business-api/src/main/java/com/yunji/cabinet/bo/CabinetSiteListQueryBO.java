package com.yunji.cabinet.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CabinetSiteListQueryBO {

    private Long siteId;
    private Long managerId;
    private Long containerId;
}
