package com.nttdata.bankproduct.infrastructure.persistence.repository;

import com.nttdata.bankproduct.infrastructure.persistence.document.BankMovementDocument;
import com.nttdata.bankproduct.domain.model.enums.MovementType;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Collection;

public interface BankMovementRepository
        extends ReactiveMongoRepository<BankMovementDocument, String> {

    Flux<BankMovementDocument> findByProductIdOrderByCreatedAtDesc(
            String productId
    );

    Mono<Long> countByProductIdAndMovementTypeInAndCreatedAtBetween(
            String productId,
            Collection<MovementType> movementTypes,
            LocalDateTime start,
            LocalDateTime end
    );

    Flux<BankMovementDocument> findByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end
    );

    Flux<BankMovementDocument> findTop10ByProductIdOrderByCreatedAtDesc(
            String productId
    );
}
