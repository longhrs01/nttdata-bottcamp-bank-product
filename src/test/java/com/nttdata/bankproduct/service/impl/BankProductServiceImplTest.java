package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.infrastructure.client.ClientGateway;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankProductDocument;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankProductMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.generator.AccountNumberGenerator;
import com.nttdata.bankproduct.service.validation.client.ProductValidationFactory;
import com.nttdata.bankproduct.service.validation.client.ProductValidationStrategy;
import com.nttdata.bankproduct.service.validation.product.ProductConfigurationFactory;
import com.nttdata.bankproduct.service.validation.product.ProductConfigurationStrategy;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BankProductServiceImplTest {

    private BankProductRepository repository;
    private ProductValidationFactory validationFactory;
    private AccountNumberGenerator accountNumberGenerator;
    private ProductConfigurationFactory productConfigurationFactory;
    private ClientGateway clientGateway;
    private BankProductServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(BankProductRepository.class);
        validationFactory = mock(ProductValidationFactory.class);
        accountNumberGenerator = mock(AccountNumberGenerator.class);
        productConfigurationFactory = mock(ProductConfigurationFactory.class);
        clientGateway = mock(ClientGateway.class);
        service = new BankProductServiceImpl(
                repository,
                new BankProductMapper(),
                validationFactory,
                accountNumberGenerator,
                productConfigurationFactory,
                clientGateway
        );
    }

    @Test
    void shouldCreateProductWhenClientTypeMatches() {
        ProductValidationStrategy validationStrategy =
                mock(ProductValidationStrategy.class);
        ProductConfigurationStrategy configurationStrategy =
                mock(ProductConfigurationStrategy.class);

        when(clientGateway.findClientTypeById("client-001"))
                .thenReturn(Single.just(ClientType.PERSONAL));
        when(validationFactory.getStrategy(ClientType.PERSONAL))
                .thenReturn(validationStrategy);
        when(validationStrategy.validate(any(BankProduct.class)))
                .thenReturn(Completable.complete());
        when(productConfigurationFactory.getStrategy(ProductType.SAVINGS_ACCOUNT))
                .thenReturn(configurationStrategy);
        when(accountNumberGenerator.generate()).thenReturn("ACC-001");
        when(repository.save(any(BankProductDocument.class)))
                .thenAnswer(invocation -> {
                    BankProductDocument document = invocation.getArgument(0);
                    document.setId("product-001");
                    return Mono.just(document);
                });

        service.create(product())
                .test()
                .assertValue(created ->
                        "product-001".equals(created.getId())
                                && "ACC-001".equals(created.getAccountNumber())
                                && Boolean.TRUE.equals(created.getActive())
                                && created.getCreatedAt() != null
                )
                .assertNoErrors()
                .assertComplete();
    }

    @Test
    void shouldFailCreateWhenClientTypeDoesNotMatchRegisteredClient() {
        when(clientGateway.findClientTypeById("client-001"))
                .thenReturn(Single.just(ClientType.BUSINESS));

        service.create(product())
                .test()
                .assertError(error -> error.getMessage()
                        .contains("does not match"));
    }

    @Test
    void shouldFindProductsByClientId() {
        when(repository.findByClientId("client-001"))
                .thenReturn(Flux.just(document("product-001")));

        service.findByClientId("client-001")
                .test()
                .assertValue(product -> "product-001".equals(product.getId()))
                .assertNoErrors()
                .assertComplete();
    }

    @Test
    void shouldUpdateProductBalance() {
        when(repository.findById("product-001"))
                .thenReturn(Mono.just(document("product-001")));
        when(repository.save(any(BankProductDocument.class)))
                .thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        BankProduct changes = new BankProduct();
        changes.setBalance(BigDecimal.valueOf(700));

        service.update("product-001", changes)
                .test()
                .assertValue(updated ->
                        updated.getBalance()
                                .compareTo(BigDecimal.valueOf(700)) == 0
                )
                .assertNoErrors()
                .assertComplete();
    }

    @Test
    void shouldDeleteExistingProduct() {
        when(repository.findById("product-001"))
                .thenReturn(Mono.just(document("product-001")));
        when(repository.deleteById("product-001")).thenReturn(Mono.empty());

        service.delete("product-001")
                .test()
                .assertNoErrors()
                .assertComplete();
    }

    private BankProduct product() {
        BankProduct product = new BankProduct();
        product.setClientId("client-001");
        product.setClientType(ClientType.PERSONAL);
        product.setProductType(ProductType.SAVINGS_ACCOUNT);
        product.setBalance(BigDecimal.valueOf(500));
        return product;
    }

    private BankProductDocument document(String id) {
        return BankProductDocument.builder()
                .id(id)
                .clientId("client-001")
                .clientType(ClientType.PERSONAL)
                .productType(ProductType.SAVINGS_ACCOUNT)
                .balance(BigDecimal.valueOf(500))
                .active(Boolean.TRUE)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
