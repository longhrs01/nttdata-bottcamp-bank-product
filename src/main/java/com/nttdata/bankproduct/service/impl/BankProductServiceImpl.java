package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.exception.ProductNotFoundException;
import com.nttdata.bankproduct.infrastructure.client.ClientGateway;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankProductMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.BankProductService;
import com.nttdata.bankproduct.service.generator.AccountNumberGenerator;
import com.nttdata.bankproduct.service.validation.client.ProductValidationFactory;
import com.nttdata.bankproduct.service.validation.product.ProductConfigurationFactory;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BankProductServiceImpl implements BankProductService {

    private final BankProductRepository repository;
    private final BankProductMapper mapper;
    private final ProductValidationFactory validationFactory;
    private final AccountNumberGenerator accountNumberGenerator;
    private final ProductConfigurationFactory productConfigurationFactory;
    private final ClientGateway clientGateway;

    @Override
    public Single<BankProduct> create(BankProduct product) {

        return clientGateway.findClientTypeById(product.getClientId())
                .flatMap(clientType -> {
                    if (product.getClientType() != clientType) {
                        return Single.error(
                                new BusinessException(
                                        "Product client type does not match registered client type"
                                )
                        );
                    }

                    return validationFactory
                            .getStrategy(product.getClientType())
                            .validate(product)
                            .andThen(Single.defer(() -> {
                    productConfigurationFactory
                            .getStrategy(product.getProductType())
                            .configure(product);


                    product.setAccountNumber(
                            accountNumberGenerator.generate()
                    );
                    product.setActive(Boolean.TRUE);
                    product.setCreatedAt(LocalDateTime.now());

                    return Single.fromPublisher(
                            repository.save(mapper.toDocument(product))
                                    .map(mapper::toDomain)
                    );
                            }));
                });
    }

    @Override
    public Maybe<BankProduct> findById(String id) {
        return Maybe.fromPublisher(
                repository.findById(id)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Flowable<BankProduct> findAll() {
        return Flowable.fromPublisher(
                repository.findAll()
                        .map(mapper::toDomain)
        );
    }
    @Override
    public Flowable<BankProduct> findByClientId(String clientId) {
        return Flowable.fromPublisher(
                repository.findByClientId(clientId)
                        .map(mapper::toDomain)
        );
    }
    @Override
    public Single<BankProduct> update(
            String id,
            BankProduct changes) {

        return findById(id)
                .switchIfEmpty(
                        Single.error(new ProductNotFoundException(id))
                )
                .flatMap(existing -> {

                    applyChanges(existing, changes);

                    return Single.fromPublisher(
                            repository.save(mapper.toDocument(existing))
                                    .map(mapper::toDomain)
                    );
                });
    }

    @Override
    public Completable delete(String id) {

        return findById(id)
                .switchIfEmpty(
                        Maybe.error(new ProductNotFoundException(id))
                )
                .flatMapCompletable(product ->
                        Completable.fromPublisher(
                                repository.deleteById(product.getId())
                        )
                );
    }

    private void applyChanges(
            BankProduct existing,
            BankProduct changes) {

        if (changes.getBalance() != null) {
            existing.setBalance(changes.getBalance());
        }

        if (changes.getCreditLimit() != null) {
            existing.setCreditLimit(changes.getCreditLimit());
        }

        if (changes.getHolders() != null) {
            existing.setHolders(changes.getHolders());
        }

        if (changes.getAuthorizedSigners() != null) {
            existing.setAuthorizedSigners(
                    changes.getAuthorizedSigners()
            );
        }

        if (changes.getActive() != null) {
            existing.setActive(changes.getActive());
        }
    }
}
