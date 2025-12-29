package com.yunji.storage.dto;

import lombok.Data;

@Data
public class StorageFiledDTO {

    private Long managerId;
    private String siteName;
    private Long agentId;
    private String agentName;
    private String containerName;
    private String searchFiled;
    private Integer bindSearch;
    private Long belongId;
    private Long parentId;
}
