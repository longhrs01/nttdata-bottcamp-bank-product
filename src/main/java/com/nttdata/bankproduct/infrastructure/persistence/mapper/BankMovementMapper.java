package com.nttdata.bankproduct.infrastructure.persistence.mapper;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankMovementDocument;
import org.springframework.stereotype.Component;

@Component
public class BankMovementMapper {

    public BankMovement toDomain(BankMovementDocument document) {
        if (document == null) {
            return null;
        }

        return new BankMovement(
                document.getId(),
                document.getProductId(),
                document.getMovementType(),
                document.getAmount(),
                document.getBalanceAfterMovement(),
                document.getCreatedAt()
        );
    }

    public BankMovementDocument toDocument(BankMovement movement) {
        if (movement == null) {
            return null;
        }

        return BankMovementDocument.builder()
                .id(movement.getId())
                .productId(movement.getProductId())
                .movementType(movement.getMovementType())
                .amount(movement.getAmount())
                .balanceAfterMovement(movement.getBalanceAfterMovement())
                .createdAt(movement.getCreatedAt())
                .build();
    }
}