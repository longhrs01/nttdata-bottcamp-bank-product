package com.nttdata.bankproduct.service.validation.client;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import com.nttdata.bankproduct.service.ProductPolicyService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonalProductValidationStrategy
        implements ProductValidationStrategy {

    private final BankProductRepository repository;
    private final ProductPolicyService policyService;

    @Override
    public ClientType supportedClientType() {
        return ClientType.PERSONAL;
    }

    @Override
    public Completable validate(BankProduct product) {

        ProductType type = product.getProductType();

        if (type == ProductType.BUSINESS_CREDIT
                || type == ProductType.BUSINESS_CREDIT_CARD) {

            return Completable.error(
                    new BusinessException(
                            "Personal clients cannot acquire business products"
                    )
            );
        }

        Completable vipValidation = validateVipSavingsAccount(product);

        if (!hasSingleProductRestriction(type)) {
            return vipValidation;
        }

        return Single.fromPublisher(
                        repository.countByClientIdAndProductType(
                                product.getClientId(),
                                type
                        )
                )
                .flatMapCompletable(count -> {
                    if (count > 0) {
                        return Completable.error(
                                new BusinessException(
                                        "Personal client already has a product of type "
                                                + type
                                )
                        );
                    }

                    return Completable.complete();
                })
                .andThen(vipValidation);
    }

    private Completable validateVipSavingsAccount(BankProduct product) {
        if (product.getClientType() != ClientType.PERSONAL_VIP
                || product.getProductType() != ProductType.SAVINGS_ACCOUNT) {
            return Completable.complete();
        }

        return Single.fromPublisher(
                        repository.countByClientIdAndProductTypeInAndActive(
                                product.getClientId(),
                                List.of(ProductType.PERSONAL_CREDIT_CARD),
                                Boolean.TRUE
                        )
                )
                .flatMapCompletable(creditCards -> {
                    if (creditCards <= 0) {
                        return Completable.error(
                                new BusinessException(
                                        "VIP clients must have an active credit card before creating a savings account"
                                )
                        );
                    }

                    return policyService.getRequiredVipPolicy()
                            .flatMapCompletable(policy -> {
                                // Until monthly average balance is calculated
                                // from movements, opening balance enforces the
                                // VIP minimum at account creation.
                                BigDecimal balance = product.getBalance() == null
                                        ? BigDecimal.ZERO
                                        : product.getBalance();

                                if (balance.compareTo(
                                        policy.getVipMinimumAverageDailyBalance()
                                ) < 0) {
                                    return Completable.error(
                                            new BusinessException(
                                                    "VIP savings account initial balance must be at least "
                                                            + policy.getVipMinimumAverageDailyBalance()
                                            )
                                    );
                                }

                                return Completable.complete();
                            });
                });
    }

    private boolean hasSingleProductRestriction(ProductType type) {
        return type == ProductType.SAVINGS_ACCOUNT
                || type == ProductType.CURRENT_ACCOUNT
                || type == ProductType.FIXED_TERM_ACCOUNT
                || type == ProductType.PERSONAL_CREDIT;
    }
}
