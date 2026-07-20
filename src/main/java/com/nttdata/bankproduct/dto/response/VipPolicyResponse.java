package com.nttdata.bankproduct.dto.response;

import java.math.BigDecimal;

public record VipPolicyResponse(
        BigDecimal minimumAverageDailyBalance
) {
}
