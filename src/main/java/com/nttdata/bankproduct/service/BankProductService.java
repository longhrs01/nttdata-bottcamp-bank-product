package com.nttdata.bankproduct.service;

import com.nttdata.bankproduct.domain.model.BankProduct;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

public interface BankProductService {
    Single<BankProduct> create(BankProduct product);
    Maybe<BankProduct> findById(String id);
    Flowable<BankProduct> findAll();
    Flowable<BankProduct> findByClientId(String clientId);
    Single<BankProduct> update(
            String id,
            BankProduct changes);
    Completable delete(String id);
}
