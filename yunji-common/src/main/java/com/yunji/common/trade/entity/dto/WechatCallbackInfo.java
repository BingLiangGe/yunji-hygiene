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
public class WechatCallbackInfo {

    @JsonProperty("original_type")
    private String originalType;

    @JsonProperty("algorithm")
    private String algorithm;

    @JsonProperty("ciphertext")
    private String ciphertext;

    @JsonProperty("associated_data")
    private String associatedData;

    @JsonProperty("nonce")
    private String nonce;

}
