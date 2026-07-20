package com.nttdata.bankproduct.service.validation.client;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.infrastructure.persistence.repository.BankProductRepository;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BusinessProductValidationStrategy
        implements ProductValidationStrategy {

    private final BankProductRepository repository;

    @Override
    public ClientType supportedClientType() {
        return ClientType.BUSINESS;
    }

    @Override
    public Completable validate(BankProduct product) {

        ProductType type = product.getProductType();

        boolean allowed =
                type == ProductType.CURRENT_ACCOUNT
                        || type == ProductType.BUSINESS_CREDIT
                        || type == ProductType.BUSINESS_CREDIT_CARD;

        if (!allowed) {
            return Completable.error(
                    new BusinessException(
                            "Business clients can only acquire current accounts, "
                                    + "business credits or business credit cards"
                    )
            );
        }

        if (type == ProductType.CURRENT_ACCOUNT
                && isEmpty(product.getHolders())) {

            return Completable.error(
                    new BusinessException(
                            "Business current accounts must have at least one holder"
                    )
            );
        }

        return validatePymeCurrentAccount(product);
    }

    private Completable validatePymeCurrentAccount(BankProduct product) {
        if (product.getClientType() != ClientType.BUSINESS_PYME
                || product.getProductType() != ProductType.CURRENT_ACCOUNT) {
            return Completable.complete();
        }

        return Single.fromPublisher(
                        repository.countByClientIdAndProductTypeInAndActive(
                                product.getClientId(),
                                List.of(ProductType.BUSINESS_CREDIT_CARD),
                                Boolean.TRUE
                        )
                )
                .flatMapCompletable(creditCards -> {
                    if (creditCards <= 0) {
                        return Completable.error(
                                new BusinessException(
                                        "PYME clients must have an active credit card before creating a current account"
                                )
                        );
                    }

                    product.setMaintenanceCommissionEnabled(Boolean.FALSE);
                    return Completable.complete();
                });
    }

    private boolean isEmpty(List<String> values) {
        return values == null || values.isEmpty();
    }
}
