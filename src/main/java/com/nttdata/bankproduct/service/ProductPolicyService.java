package com.nttdata.bankproduct.service;

import com.nttdata.bankproduct.domain.model.ProductPolicy;
import io.reactivex.rxjava3.core.Single;

import java.math.BigDecimal;

public interface ProductPolicyService {

    Single<ProductPolicy> configureTransactionPolicy(
            Integer freeTransactionLimit,
            BigDecimal commissionAmount
    );

    Single<ProductPolicy> configureVipPolicy(
            BigDecimal minimumAverageDailyBalance
    );

    Single<ProductPolicy> getRequiredTransactionPolicy();

    Single<ProductPolicy> getRequiredVipPolicy();
}
