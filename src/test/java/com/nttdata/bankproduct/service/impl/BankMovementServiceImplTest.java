package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankMovementDocument;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankMovementMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BankMovementServiceImplTest {

    private BankMovementRepository repository;
    private BankMovementServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(BankMovementRepository.class);
        service = new BankMovementServiceImpl(
                repository,
                new BankMovementMapper()
        );
    }

    @Test
    void shouldSaveMovement() {
        BankMovementDocument saved = buildDocument("movement-001");

        when(repository.save(any(BankMovementDocument.class)))
                .thenReturn(Mono.just(saved));

        service.save(new BankMovement(
                        null,
                        "product-001",
                        MovementType.DEPOSIT,
                        BigDecimal.valueOf(100),
                        BigDecimal.valueOf(600),
                        LocalDateTime.now()
                ))
                .test()
                .assertValue(movement -> "movement-001".equals(movement.getId()))
                .assertNoErrors()
                .assertComplete();
    }

    @Test
    void shouldFindLatest10ByProductId() {
        when(repository.findTop10ByProductIdOrderByCreatedAtDesc("product-001"))
                .thenReturn(Flux.just(buildDocument("movement-001")));

        service.findLatest10ByProductId("product-001")
                .test()
                .assertValue(movement -> "movement-001".equals(movement.getId()))
                .assertNoErrors()
                .assertComplete();
    }

    private BankMovementDocument buildDocument(String id) {
        return BankMovementDocument.builder()
                .id(id)
                .productId("product-001")
                .movementType(MovementType.DEPOSIT)
                .amount(BigDecimal.valueOf(100))
                .balanceAfterMovement(BigDecimal.valueOf(600))
                .createdAt(LocalDateTime.now())
                .build();
    }
}
