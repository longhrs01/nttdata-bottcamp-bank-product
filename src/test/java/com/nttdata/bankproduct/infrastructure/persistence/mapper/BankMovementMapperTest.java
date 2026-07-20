package com.nttdata.bankproduct.infrastructure.persistence.mapper;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankMovementDocument;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class BankMovementMapperTest {

    private final BankMovementMapper mapper = new BankMovementMapper();

    @Test
    void shouldMapDocumentToDomainAndBack() {
        BankMovementDocument document = BankMovementDocument.builder()
                .id("movement-001")
                .productId("product-001")
                .movementType(MovementType.COMMISSION)
                .amount(BigDecimal.valueOf(5))
                .balanceAfterMovement(BigDecimal.valueOf(495))
                .createdAt(LocalDateTime.now())
                .build();

        BankMovement domain = mapper.toDomain(document);
        BankMovementDocument mappedDocument = mapper.toDocument(domain);

        assertThat(domain.getMovementType()).isEqualTo(MovementType.COMMISSION);
        assertThat(mappedDocument.getBalanceAfterMovement())
                .isEqualByComparingTo(BigDecimal.valueOf(495));
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toDomain(null)).isNull();
        assertThat(mapper.toDocument(null)).isNull();
    }
}
