package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.BankMovementMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankMovementRepository;
import com.nttdata.bankproduct.service.BankMovementService;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BankMovementServiceImpl implements BankMovementService {

    private final BankMovementRepository repository;
    private final BankMovementMapper mapper;

    @Override
    public Single<BankMovement> save(BankMovement movement) {
        return Single.fromPublisher(
                repository.save(mapper.toDocument(movement))
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Flowable<BankMovement> findByProductId(String productId) {
        return Flowable.fromPublisher(
                repository.findByProductIdOrderByCreatedAtDesc(productId)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Flowable<BankMovement> findByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end) {

        return Flowable.fromPublisher(
                repository.findByCreatedAtBetween(start, end)
                        .map(mapper::toDomain)
        );
    }

    @Override
    public Flowable<BankMovement> findLatest10ByProductId(String productId) {
        return Flowable.fromPublisher(
                repository.findTop10ByProductIdOrderByCreatedAtDesc(productId)
                        .map(mapper::toDomain)
        );
    }
}
