package com.nttdata.bankproduct.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BankOperationRequest(

        @NotNull(message = "Amount is required")
        @DecimalMin(
                value = "0.01",
                inclusive = true,
                message = "Amount must be greater than zero"
        )
        BigDecimal amount

) {
}