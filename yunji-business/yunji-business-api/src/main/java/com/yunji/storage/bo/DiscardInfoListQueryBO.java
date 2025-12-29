package com.yunji.storage.bo;

import lombok.Data;

@Data
public class DiscardInfoListQueryBO {

    private Long discardId;

    public DiscardInfoListQueryBO() {
    }

    public DiscardInfoListQueryBO(Long discardId) {
        this.discardId = discardId;
    }
}
