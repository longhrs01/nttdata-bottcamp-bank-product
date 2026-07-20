package com.nttdata.bankproduct.dto.response;

import com.nttdata.bankproduct.domain.model.enums.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BankMovementResponse(
        String id,
        String productId,
        MovementType movementType,
        BigDecimal amount,
        BigDecimal balanceAfterMovement,
        LocalDateTime createdAt
) {
}