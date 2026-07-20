package com.nttdata.bankproduct.service;

import com.nttdata.bankproduct.domain.model.BankMovement;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

import java.time.LocalDateTime;

public interface BankMovementService {
    Single<BankMovement> save(BankMovement movement);
    Flowable<BankMovement> findByProductId(String productId);
    Flowable<BankMovement> findByCreatedAtBetween(
            LocalDateTime start,
            LocalDateTime end
    );
    Flowable<BankMovement> findLatest10ByProductId(String productId);
}
