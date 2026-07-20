package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankProductDocument;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankProductMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.BankMovementService;
import io.reactivex.rxjava3.core.Flowable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductReportServiceImplTest {

    private BankMovementService movementService;
    private BankProductRepository productRepository;
    private ProductReportServiceImpl service;

    @BeforeEach
    void setUp() {
        movementService = mock(BankMovementService.class);
        productRepository = mock(BankProductRepository.class);
        service = new ProductReportServiceImpl(
                movementService,
                productRepository,
                new BankProductMapper()
        );
    }

    @Test
    void shouldSummarizeMovementsByProductType() {
        LocalDateTime from = LocalDateTime.of(2026, 7, 1, 0, 0);
        LocalDateTime to = LocalDateTime.of(2026, 7, 31, 23, 59);

        when(movementService.findByCreatedAtBetween(from, to))
                .thenReturn(Flowable.just(
                        movement("movement-001", "account-001", MovementType.DEPOSIT, 100),
                        movement("movement-002", "account-001", MovementType.WITHDRAWAL, 30),
                        movement("movement-003", "card-001", MovementType.CREDIT_CARD_CONSUMPTION, 80),
                        movement("movement-004", "account-001", MovementType.COMMISSION, 5)
                ));

        when(productRepository.findById("account-001"))
                .thenReturn(Mono.just(product(
                        "account-001",
                        ProductType.SAVINGS_ACCOUNT
                )));
        when(productRepository.findById("card-001"))
                .thenReturn(Mono.just(product(
                        "card-001",
                        ProductType.PERSONAL_CREDIT_CARD
                )));

        service.summarizeMovementsByProductType(from, to)
                .test()
                .assertValue(summaries ->
                        summaries.size() == 2
                                && summaries.stream().anyMatch(summary ->
                                summary.productType() == ProductType.SAVINGS_ACCOUNT
                                        && summary.movementCount() == 3
                                        && summary.totalDeposits()
                                        .compareTo(BigDecimal.valueOf(100)) == 0
                                        && summary.totalWithdrawals()
                                        .compareTo(BigDecimal.valueOf(30)) == 0
                                        && summary.totalCommissions()
                                        .compareTo(BigDecimal.valueOf(5)) == 0
                        )
                                && summaries.stream().anyMatch(summary ->
                                summary.productType() == ProductType.PERSONAL_CREDIT_CARD
                                        && summary.totalCreditCardConsumptions()
                                        .compareTo(BigDecimal.valueOf(80)) == 0
                        )
                )
                .assertNoErrors()
                .assertComplete();
    }

    private BankMovement movement(
            String id,
            String productId,
            MovementType movementType,
            int amount) {

        return new BankMovement(
                id,
                productId,
                movementType,
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(500),
                LocalDateTime.now()
        );
    }

    private BankProductDocument product(
            String id,
            ProductType productType) {

        return BankProductDocument.builder()
                .id(id)
                .clientId("client-001")
                .clientType(ClientType.PERSONAL)
                .productType(productType)
                .balance(BigDecimal.valueOf(500))
                .active(Boolean.TRUE)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
