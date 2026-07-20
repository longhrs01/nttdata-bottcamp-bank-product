package com.nttdata.bankproduct.infrastructure.rest.mapper;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.dto.response.BankMovementResponse;
import org.springframework.stereotype.Component;

@Component
public class BankMovementDtoMapper {

    public BankMovementResponse toResponse(BankMovement movement) {
        return new BankMovementResponse(
                movement.getId(),
                movement.getProductId(),
                movement.getMovementType(),
                movement.getAmount(),
                movement.getBalanceAfterMovement(),
                movement.getCreatedAt()
        );
    }
}