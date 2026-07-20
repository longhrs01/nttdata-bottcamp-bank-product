package com.nttdata.bankproduct.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record VipPolicyRequest(

        @NotNull(message = "VIP minimum average daily balance is required")
        @DecimalMin(
                value = "0.00",
                inclusive = true,
                message = "VIP minimum average daily balance cannot be negative"
        )
        BigDecimal minimumAverageDailyBalance
) {
}
