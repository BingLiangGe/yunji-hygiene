package com.yunji.storage.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StorageTicketListQueryBO {

    private Long businessId;
    private Integer storageType;

}
