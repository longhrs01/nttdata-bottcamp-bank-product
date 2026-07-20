package com.nttdata.bankproduct.infrastructure.persistence.repository;

import com.nttdata.bankproduct.infrastructure.persistence.document.ProductPolicyDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

public interface ProductPolicyRepository
        extends ReactiveMongoRepository<ProductPolicyDocument, String> {
}
