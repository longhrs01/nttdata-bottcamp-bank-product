package com.nttdata.bankproduct.service;

import com.nttdata.bankproduct.domain.model.BankMovement;
import com.nttdata.bankproduct.domain.model.BankProduct;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

import java.math.BigDecimal;

public interface BankOperationService {
    Single<BankMovement> deposit(
            String productId,
            BigDecimal amount);

    Single<BankMovement> withdraw(
            String productId,
            BigDecimal amount);

    Single<BankMovement> payCredit(
            String productId,
            BigDecimal amount);

    Single<BankMovement> consumeCreditCard(
            String productId,
            BigDecimal amount);
}
