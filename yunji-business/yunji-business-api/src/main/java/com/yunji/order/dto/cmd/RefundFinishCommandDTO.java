package com.yunji.order.dto.cmd;

import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.order.domain.RefundDO;
import com.yunji.order.emuns.RefundStatusEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author : peter-zhu
 * @date : 2025/3/29 14:55
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class RefundFinishCommandDTO extends RefundCommandDTO {

    private ApiResponseDTO callbackDTO;

    public RefundFinishCommandDTO() {
    }

    public RefundFinishCommandDTO(RefundDO refundDO, RefundStatusEnum newStatus, ApiResponseDTO callbackDTO) {
        super(refundDO, newStatus);
        this.callbackDTO = callbackDTO;
    }

}