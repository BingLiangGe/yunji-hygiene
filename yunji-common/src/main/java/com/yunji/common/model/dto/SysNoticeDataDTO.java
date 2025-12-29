package com.yunji.common.model.dto;

import lombok.Data;

import java.util.List;

@Data
public class SysNoticeDataDTO extends SysNoticeDTO {

    private Long siteId;
    private String siteName;
    private Long locationId;
    private String locationName;
    private Long containerId;
    private String containerName;
    private String chipImei;
    private Integer alterCellNums;
    private List<NoticeDataCellDTO> cellList;

}
