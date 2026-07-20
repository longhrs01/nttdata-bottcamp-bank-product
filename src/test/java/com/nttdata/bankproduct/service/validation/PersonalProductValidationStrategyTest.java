package com.nttdata.bankproduct.service.validation;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.ProductPolicy;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.ProductPolicyService;
import com.nttdata.bankproduct.service.validation.client.PersonalProductValidationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PersonalProductValidationStrategyTest {

    private BankProductRepository repository;
    private ProductPolicyService policyService;
    private PersonalProductValidationStrategy strategy;

    @BeforeEach
    void setUp() {
        repository = mock(BankProductRepository.class);
        policyService = mock(ProductPolicyService.class);
        strategy = new PersonalProductValidationStrategy(repository, policyService);
    }

    @Test
    void shouldCompleteWhenPersonalClientDoesNotHaveSavingsAccount() {
        BankProduct product = buildProduct(ProductType.SAVINGS_ACCOUNT);

        when(repository.countByClientIdAndProductType(
                product.getClientId(),
                product.getProductType()
        )).thenReturn(Mono.just(0L));

        strategy.validate(product)
                .test()
                .assertComplete()
                .assertNoErrors();
    }

    @Test
    void shouldThrowExceptionWhenPersonalClientAlreadyHasSavingsAccount() {
        BankProduct product = buildProduct(ProductType.SAVINGS_ACCOUNT);

        when(repository.countByClientIdAndProductType(
                product.getClientId(),
                product.getProductType()
        )).thenReturn(Mono.just(1L));

        strategy.validate(product)
                .test()
                .assertError(error ->
                        error instanceof BusinessException
                                && error.getMessage().contains(
                                "already has a product"
                        )
                );
    }

    @Test
    void shouldThrowExceptionWhenPersonalClientUsesBusinessCredit() {
        BankProduct product = buildProduct(ProductType.BUSINESS_CREDIT);

        strategy.validate(product)
                .test()
                .assertError(BusinessException.class);
    }

    @Test
    void shouldCompleteWhenVipClientHasCreditCardAndRequiredBalance() {
        BankProduct product = buildProduct(ProductType.SAVINGS_ACCOUNT);
        product.setClientType(ClientType.PERSONAL_VIP);
        product.setBalance(BigDecimal.valueOf(500));

        when(repository.countByClientIdAndProductType(
                product.getClientId(),
                product.getProductType()
        )).thenReturn(Mono.just(0L));
        when(repository.countByClientIdAndProductTypeInAndActive(
                product.getClientId(),
                List.of(ProductType.PERSONAL_CREDIT_CARD),
                Boolean.TRUE
        )).thenReturn(Mono.just(1L));
        when(policyService.getRequiredVipPolicy())
                .thenReturn(io.reactivex.rxjava3.core.Single.just(
                        new ProductPolicy(
                                "vip-policy",
                                null,
                                null,
                                BigDecimal.valueOf(500)
                        )
                ));

        strategy.validate(product)
                .test()
                .assertComplete()
                .assertNoErrors();
    }

    @Test
    void shouldThrowExceptionWhenVipClientHasNoCreditCard() {
        BankProduct product = buildProduct(ProductType.SAVINGS_ACCOUNT);
        product.setClientType(ClientType.PERSONAL_VIP);
        product.setBalance(BigDecimal.valueOf(500));

        when(repository.countByClientIdAndProductType(
                product.getClientId(),
                product.getProductType()
        )).thenReturn(Mono.just(0L));
        when(repository.countByClientIdAndProductTypeInAndActive(
                product.getClientId(),
                List.of(ProductType.PERSONAL_CREDIT_CARD),
                Boolean.TRUE
        )).thenReturn(Mono.just(0L));

        strategy.validate(product)
                .test()
                .assertError(error ->
                        error instanceof BusinessException
                                && error.getMessage().contains(
                                "active credit card"
                        )
                );
    }

    private BankProduct buildProduct(ProductType productType) {
        BankProduct product = new BankProduct();
        product.setClientId("client-001");
        product.setProductType(productType);
        return product;
    }
}
