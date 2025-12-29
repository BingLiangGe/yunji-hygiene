package com.yunji.common.model.dto;

import lombok.Data;

@Data
public class StockWarmDTO extends SysNoticeDTO {

    private String chipImei;
    private Long siteId;
    private String siteName;
    private Long locationId;
    private String locationName;
    private Long containerId;
    private String containerName;

    /** 你原来就有 productId，这里可选写进去，方便前端展示/定位 */
    private Long productId;
    private String productName;
}

