package com.nttdata.bankproduct.infrastructure.rest.mapper;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BankMovementDtoMapperTest {

    private final BankMovementDtoMapper mapper = new BankMovementDtoMapper();

    @Test
    void shouldMapMovementToResponse() {
        BankMovement movement = new BankMovement(
                "movement-001",
                "product-001",
                MovementType.DEPOSIT,
                BigDecimal.valueOf(100),
                BigDecimal.valueOf(600),
                LocalDateTime.now()
        );

        assertThat(mapper.toResponse(movement).id())
                .isEqualTo("movement-001");
    }
}
