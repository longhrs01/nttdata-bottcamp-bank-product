package com.nttdata.bankproduct.dto.response;

import com.nttdata.bankproduct.domain.model.enums.ProductType;

import java.math.BigDecimal;

public record ProductMovementSummaryResponse(
        ProductType productType,
        long movementCount,
        BigDecimal totalDeposits,
        BigDecimal totalWithdrawals,
        BigDecimal totalCreditPayments,
        BigDecimal totalCreditCardConsumptions,
        BigDecimal totalCommissions
) {
}
