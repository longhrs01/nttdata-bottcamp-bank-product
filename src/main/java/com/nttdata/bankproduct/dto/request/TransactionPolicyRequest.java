package com.nttdata.bankproduct.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransactionPolicyRequest(

        @NotNull(message = "Free transaction limit is required")
        @Min(value = 0, message = "Free transaction limit cannot be negative")
        Integer freeTransactionLimit,

        @NotNull(message = "Commission amount is required")
        @DecimalMin(
                value = "0.00",
                inclusive = true,
                message = "Commission amount cannot be negative"
        )
        BigDecimal commissionAmount
) {
}
