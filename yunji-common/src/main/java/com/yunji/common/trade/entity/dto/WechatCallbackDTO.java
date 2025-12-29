package com.yunji.common.trade.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class WechatCallbackDTO {
    @JsonProperty("id")
    private String id;

    //FIXME 能用 但是解析出错
//    @JsonProperty("create_time")
//    @JsonSerialize(using = LocalDateTimeSerializer.class)
//    private Date createTime;

    @JsonProperty("resource_type")
    private String resourceType;

    @JsonProperty("event_type")
    private String eventType;

    private String summary;

    @JsonProperty("resource")
    private WechatCallbackInfo info;

}
