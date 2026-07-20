package com.nttdata.bankproduct.dto.request;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.List;

public record UpdateBankProductRequest(

        @DecimalMin(
                value = "0.00",
                message = "Balance cannot be negative"
        )
        BigDecimal balance,

        @DecimalMin(
                value = "0.01",
                message = "Credit limit must be greater than zero"
        )
        BigDecimal creditLimit,

        List<String> holders,

        List<String> authorizedSigners,

        Boolean active
) {
}