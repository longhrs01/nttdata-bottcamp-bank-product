package com.nttdata.bankproduct.dto.response;

import java.math.BigDecimal;

public record ProductBalanceResponse(
        String productId,
        BigDecimal balance,
        BigDecimal availableBalance
) {
}
