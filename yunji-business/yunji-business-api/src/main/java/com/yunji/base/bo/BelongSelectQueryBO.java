package com.yunji.base.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BelongSelectQueryBO {

    private Long belongId;
    private String belongType;
    private Long agentId;
    private Long siteId;

}
