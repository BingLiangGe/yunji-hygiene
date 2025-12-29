package com.yunji.common.model.bo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EventRecordSelectBO {

    private String businessType;
    private Long eventDataId;
    private String eventType;
    private Integer eventStatus;

}
