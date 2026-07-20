package com.nttdata.bankproduct.service.impl;

import com.nttdata.bankproduct.domain.model.ProductPolicy;
import com.nttdata.bankproduct.exception.InvalidOperationException;
import com.nttdata.bankproduct.infrastructure.persistence.mapper.ProductPolicyMapper;
import com.nttdata.bankproduct.infrastructure.persistence.repository.ProductPolicyRepository;
import com.nttdata.bankproduct.service.ProductPolicyService;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ProductPolicyServiceImpl implements ProductPolicyService {

    private static final String TRANSACTION_POLICY_ID = "transaction-policy";
    private static final String VIP_POLICY_ID = "vip-policy";

    private final ProductPolicyRepository repository;
    private final ProductPolicyMapper mapper;

    @Override
    public Single<ProductPolicy> configureTransactionPolicy(
            Integer freeTransactionLimit,
            BigDecimal commissionAmount) {

        ProductPolicy policy = new ProductPolicy(
                TRANSACTION_POLICY_ID,
                freeTransactionLimit,
                commissionAmount,
                null
        );

        return save(policy);
    }

    @Override
    public Single<ProductPolicy> configureVipPolicy(
            BigDecimal minimumAverageDailyBalance) {

        ProductPolicy policy = new ProductPolicy(
                VIP_POLICY_ID,
                null,
                null,
                minimumAverageDailyBalance
        );

        return save(policy);
    }

    @Override
    public Single<ProductPolicy> getRequiredTransactionPolicy() {
        return findById(TRANSACTION_POLICY_ID)
                .filter(policy -> policy.getFreeTransactionLimit() != null
                        && policy.getCommissionAmount() != null)
                .switchIfEmpty(Single.error(
                        new InvalidOperationException(
                                "Transaction policy must be initialized before performing bank account operations"
                        )
                ));
    }

    @Override
    public Single<ProductPolicy> getRequiredVipPolicy() {
        return findById(VIP_POLICY_ID)
                .filter(policy ->
                        policy.getVipMinimumAverageDailyBalance() != null)
                .switchIfEmpty(Single.error(
                        new InvalidOperationException(
                                "VIP minimum average daily balance must be initialized before creating VIP savings accounts"
                        )
                ));
    }

    private Maybe<ProductPolicy> findById(String id) {
        return Maybe.fromPublisher(
                repository.findById(id)
                        .map(mapper::toDomain)
        );
    }

    private Single<ProductPolicy> save(ProductPolicy policy) {
        return Single.fromPublisher(
                repository.save(mapper.toDocument(policy))
                        .map(mapper::toDomain)
        );
    }
}
