package com.yunji.common.enums.business;

import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.event.entity.BalanceAmountModifyBuilder;
import com.yunji.common.event.entity.BalanceEventDTO;
import com.yunji.common.exception.ServiceException;

import java.math.BigDecimal;
import java.util.function.Function;

/**
 * @author : peter-zhu
 * @date : 2025/7/11 16:13
 * @description : TODO
 **/
public enum BalanceEventEnum {
    // F 代表解冻  R 代表余额   DEDUCT减少金额  ADD增加金额
    R_DEDUCT_F_ADD(dto ->
            BalanceAmountModifyBuilder.builder()
                    .accountId(dto.getAccountId())
                    .frozenAmount(dto.getAmount())
                    .remainAmount(dto.getAmount().negate())
                    .build()
    ),
    R_ADD_F_DEDUCT(dto ->
            BalanceAmountModifyBuilder.builder()
                    .accountId(dto.getAccountId())
                    .frozenAmount(dto.getAmount().negate())
                    .remainAmount(dto.getAmount())
                    .build()
    ),
    R_DEDUCT(dto ->
            BalanceAmountModifyBuilder.builder()
                    .accountId(dto.getAccountId())
                    .remainAmount(dto.getAmount().negate())
                    .build()
    ),
    F_ADD(dto ->
            BalanceAmountModifyBuilder.builder()
                    .accountId(dto.getAccountId())
                    .frozenAmount(dto.getAmount())
                    .build()
    ),
    F_DEDUCT(dto ->
            BalanceAmountModifyBuilder.builder()
                    .accountId(dto.getAccountId())
                    .frozenAmount(dto.getAmount().negate())
                    .build()
    );

    private final Function<BalanceEventDTO, BalanceAmountDTO> operation;

    BalanceEventEnum(Function<BalanceEventDTO, BalanceAmountDTO> operation) {
        this.operation = operation;
    }

    public BalanceAmountDTO execute(BalanceEventDTO dto) {
        BigDecimal amount = dto.getAmount();
        ServiceException.throwException(amount == null, "修改账户金额为null,账户id:" + dto.getAccountId());
        BalanceAmountDTO apply = operation.apply(dto);
        if (dto.isCompletion() && dto.getCompletionType() != null) {
            switch (dto.getCompletionType()) {
                case 1:
                    apply.setEarnAmount(amount);
                    break;
                case 2:
                    apply.setCashAmount(amount);
                    break;
                case 3:
                    apply.setRefundAmount(amount);
                    break;
            }
        }
        return apply;
    }
}
