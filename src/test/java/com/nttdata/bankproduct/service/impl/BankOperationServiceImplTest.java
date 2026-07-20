package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.ProductPolicy;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.InvalidOperationException;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankProductDocument;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankProductMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankMovementRepository;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.BankMovementService;
import com.nttdata.bankproduct.service.ProductPolicyService;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BankOperationServiceImplTest {

    private BankProductRepository productRepository;
    private BankMovementRepository movementRepository;
    private BankMovementService movementService;
    private ProductPolicyService policyService;
    private BankOperationServiceImpl service;

    @BeforeEach
    void setUp() {
        productRepository = mock(BankProductRepository.class);
        movementRepository = mock(BankMovementRepository.class);
        movementService = mock(BankMovementService.class);
        policyService = mock(ProductPolicyService.class);
        service = new BankOperationServiceImpl(
                productRepository,
                movementRepository,
                new BankProductMapper(),
                movementService,
                policyService
        );
    }

    @Test
    void shouldDepositWithoutCommissionWhenFreeLimitIsNotExceeded() {
        when(productRepository.findById("product-001"))
                .thenReturn(Mono.just(account(BigDecimal.valueOf(500))));
        when(policyService.getRequiredTransactionPolicy())
                .thenReturn(Single.just(transactionPolicy(3, 5)));
        when(movementRepository.countByProductIdAndMovementTypeInAndCreatedAtBetween(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(Mono.just(2L));
        when(productRepository.save(any(BankProductDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(movementService.save(any(BankMovement.class)))
                .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

        service.deposit("product-001", BigDecimal.valueOf(100))
                .test()
                .assertValue(movement ->
                        movement.getMovementType() == MovementType.DEPOSIT
                                && movement.getBalanceAfterMovement()
                                .compareTo(BigDecimal.valueOf(600)) == 0
                )
                .assertNoErrors()
                .assertComplete();

        verify(movementService, times(1)).save(any(BankMovement.class));
    }

    @Test
    void shouldWithdrawAndRegisterCommissionWhenFreeLimitIsExceeded() {
        when(productRepository.findById("product-001"))
                .thenReturn(Mono.just(account(BigDecimal.valueOf(500))));
        when(policyService.getRequiredTransactionPolicy())
                .thenReturn(Single.just(transactionPolicy(3, 5)));
        when(movementRepository.countByProductIdAndMovementTypeInAndCreatedAtBetween(
                any(),
                any(),
                any(),
                any()
        )).thenReturn(Mono.just(3L));
        when(productRepository.save(any(BankProductDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));
        when(movementService.save(any(BankMovement.class)))
                .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

        service.withdraw("product-001", BigDecimal.valueOf(100))
                .test()
                .assertValue(movement ->
                        movement.getMovementType() == MovementType.WITHDRAWAL
                                && movement.getBalanceAfterMovement()
                                .compareTo(BigDecimal.valueOf(395)) == 0
                )
                .assertNoErrors()
                .assertComplete();

        ArgumentCaptor<BankMovement> movementCaptor =
                ArgumentCaptor.forClass(BankMovement.class);

        verify(movementService, times(2)).save(movementCaptor.capture());

        assertThat(movementCaptor.getAllValues())
                .extracting(BankMovement::getMovementType)
                .containsExactly(
                        MovementType.WITHDRAWAL,
                        MovementType.COMMISSION
                );
    }

    @Test
    void shouldFailDepositWhenTransactionPolicyIsMissing() {
        when(productRepository.findById("product-001"))
                .thenReturn(Mono.just(account(BigDecimal.valueOf(500))));
        when(policyService.getRequiredTransactionPolicy())
                .thenReturn(Single.error(
                        new InvalidOperationException("missing policy")
                ));

        service.deposit("product-001", BigDecimal.valueOf(100))
                .test()
                .assertError(InvalidOperationException.class);
    }

    @Test
    void shouldRejectDepositForCreditCard() {
        when(productRepository.findById("product-001"))
                .thenReturn(Mono.just(creditCard()));

        service.deposit("product-001", BigDecimal.valueOf(100))
                .test()
                .assertError(InvalidOperationException.class);
    }

    private ProductPolicy transactionPolicy(
            int freeTransactionLimit,
            int commissionAmount) {

        return new ProductPolicy(
                "transaction-policy",
                freeTransactionLimit,
                BigDecimal.valueOf(commissionAmount),
                null
        );
    }

    private BankProductDocument account(BigDecimal balance) {
        return BankProductDocument.builder()
                .id("product-001")
                .clientId("client-001")
                .clientType(ClientType.PERSONAL)
                .productType(ProductType.SAVINGS_ACCOUNT)
                .accountNumber("001")
                .balance(balance)
                .active(Boolean.TRUE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private BankProductDocument creditCard() {
        return BankProductDocument.builder()
                .id("product-001")
                .clientId("client-001")
                .clientType(ClientType.PERSONAL)
                .productType(ProductType.PERSONAL_CREDIT_CARD)
                .balance(BigDecimal.ZERO)
                .creditLimit(BigDecimal.valueOf(1000))
                .active(Boolean.TRUE)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
