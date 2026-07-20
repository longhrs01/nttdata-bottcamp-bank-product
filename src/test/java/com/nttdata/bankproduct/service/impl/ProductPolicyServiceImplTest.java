package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.exception.InvalidOperationException;
import com.nttdata.bankproduct.infrastructure.persistence.document.ProductPolicyDocument;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.ProductPolicyMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.ProductPolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductPolicyServiceImplTest {

    private ProductPolicyRepository repository;
    private ProductPolicyServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(ProductPolicyRepository.class);
        service = new ProductPolicyServiceImpl(
                repository,
                new ProductPolicyMapper()
        );
    }

    @Test
    void shouldConfigureTransactionPolicy() {
        ProductPolicyDocument saved = ProductPolicyDocument.builder()
                .id("transaction-policy")
                .freeTransactionLimit(10)
                .commissionAmount(BigDecimal.valueOf(5))
                .build();

        when(repository.save(any(ProductPolicyDocument.class)))
                .thenReturn(Mono.just(saved));

        service.configureTransactionPolicy(10, BigDecimal.valueOf(5))
                .test()
                .assertValue(policy ->
                        policy.getFreeTransactionLimit() == 10
                                && policy.getCommissionAmount()
                                .compareTo(BigDecimal.valueOf(5)) == 0
                )
                .assertNoErrors()
                .assertComplete();
    }

    @Test
    void shouldReturnRequiredVipPolicy() {
        ProductPolicyDocument policy = ProductPolicyDocument.builder()
                .id("vip-policy")
                .vipMinimumAverageDailyBalance(BigDecimal.valueOf(500))
                .build();

        when(repository.findById("vip-policy")).thenReturn(Mono.just(policy));

        service.getRequiredVipPolicy()
                .test()
                .assertValue(value ->
                        value.getVipMinimumAverageDailyBalance()
                                .compareTo(BigDecimal.valueOf(500)) == 0
                )
                .assertNoErrors()
                .assertComplete();
    }

    @Test
    void shouldFailWhenTransactionPolicyIsMissing() {
        when(repository.findById("transaction-policy")).thenReturn(Mono.empty());

        service.getRequiredTransactionPolicy()
                .test()
                .assertError(InvalidOperationException.class);
    }
}
