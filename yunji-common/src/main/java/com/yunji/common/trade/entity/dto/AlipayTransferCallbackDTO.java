package com.yunji.common.trade.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AlipayTransferCallbackDTO implements Serializable {
    private static final long serialVersionUID = 112313L;

    @JsonProperty("notify_id")
    public String notifyId;
    @JsonProperty("app_id")
    public String appId;
    @JsonProperty("biz_content")
    public AlipayTransferCallbackInfoDTO info;

}
