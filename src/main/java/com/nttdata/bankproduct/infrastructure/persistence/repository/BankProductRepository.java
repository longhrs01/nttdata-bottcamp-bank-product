package com.nttdata.bankproduct.infrastructure.persistence.repository;

import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankProductDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface BankProductRepository
        extends ReactiveMongoRepository<BankProductDocument, String> {

    Flux<BankProductDocument> findByClientId(String clientId);
    Mono<Long> countByClientIdAndProductType(
            String clientId,
            ProductType productType
    );

    Mono<Long> countByClientIdAndProductTypeInAndActive(
            String clientId,
            Collection<ProductType> productTypes,
            Boolean active
    );
}
