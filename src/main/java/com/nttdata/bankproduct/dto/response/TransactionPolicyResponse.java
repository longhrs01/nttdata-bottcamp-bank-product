package com.nttdata.bankproduct.dto.response;

import java.math.BigDecimal;

public record TransactionPolicyResponse(
        Integer freeTransactionLimit,
        BigDecimal commissionAmount
) {
}
