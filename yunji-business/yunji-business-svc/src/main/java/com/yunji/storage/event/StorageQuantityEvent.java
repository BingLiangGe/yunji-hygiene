package com.yunji.storage.event;

import com.yunji.storage.dto.StorageProductDTO;
import lombok.Data;

import java.util.List;

@Data
public class StorageQuantityEvent {
    private Long belongId;
    private List<StorageProductDTO> detailList;

    public StorageQuantityEvent(Long belongId, List<StorageProductDTO> detailList) {
        this.belongId = belongId;
        this.detailList = detailList;
    }
}
