package com.nttdata.bankproduct.service.validation;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.validation.client.BusinessProductValidationStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.mock;

class BusinessProductValidationStrategyTest {

    private BankProductRepository repository;
    private BusinessProductValidationStrategy strategy;

    @BeforeEach
    void setUp() {
        repository = mock(BankProductRepository.class);
        strategy = new BusinessProductValidationStrategy(repository);
    }

    @Test
    void shouldCompleteWhenBusinessClientUsesCurrentAccount() {
        BankProduct product = new BankProduct();
        product.setProductType(ProductType.CURRENT_ACCOUNT);
        product.setHolders(List.of("holder-001"));

        strategy.validate(product)
                .test()
                .assertComplete()
                .assertNoErrors();
    }

    @Test
    void shouldCompleteWhenBusinessClientUsesBusinessCredit() {
        BankProduct product = new BankProduct();
        product.setProductType(ProductType.BUSINESS_CREDIT);

        strategy.validate(product)
                .test()
                .assertComplete()
                .assertNoErrors();
    }

    @Test
    void shouldThrowExceptionWhenBusinessCurrentAccountHasNoHolders() {
        BankProduct product = new BankProduct();
        product.setProductType(ProductType.CURRENT_ACCOUNT);

        strategy.validate(product)
                .test()
                .assertError(error ->
                        error instanceof BusinessException
                                && error.getMessage().contains(
                                "must have at least one holder"
                        )
                );
    }

    @Test
    void shouldThrowExceptionWhenBusinessClientUsesSavingsAccount() {
        BankProduct product = new BankProduct();
        product.setProductType(ProductType.SAVINGS_ACCOUNT);

        strategy.validate(product)
                .test()
                .assertError(error ->
                        error instanceof BusinessException
                                && error.getMessage().contains(
                                "Business clients can only acquire"
                        )
                );
    }
}
