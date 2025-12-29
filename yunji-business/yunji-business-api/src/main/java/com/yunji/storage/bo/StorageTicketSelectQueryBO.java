package com.yunji.storage.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StorageTicketSelectQueryBO {

    private Long businessId;

    private String businessCode;

    private Integer storageType;

}
