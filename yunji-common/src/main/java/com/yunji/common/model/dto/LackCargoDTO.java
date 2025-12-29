package com.yunji.common.model.dto;

import lombok.Data;

@Data
public class LackCargoDTO extends SysNoticeDTO {

    private String chipImei;

    private Long siteId;
    private String siteName;

    private Long locationId;
    private String locationName;

    private Long containerId;
    private String containerName;
}
