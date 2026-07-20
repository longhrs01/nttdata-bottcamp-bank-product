package com.nttdata.bankproduct.infrastructure.persistence.mapper;

import com.nttdata.bankproduct.domain.model.ProductPolicy;
import com.nttdata.bankproduct.infrastructure.persistence.document.ProductPolicyDocument;
import org.springframework.stereotype.Component;

@Component
public class ProductPolicyMapper {

    public ProductPolicy toDomain(ProductPolicyDocument document) {
        if (document == null) {
            return null;
        }

        return new ProductPolicy(
                document.getId(),
                document.getFreeTransactionLimit(),
                document.getCommissionAmount(),
                document.getVipMinimumAverageDailyBalance()
        );
    }

    public ProductPolicyDocument toDocument(ProductPolicy policy) {
        if (policy == null) {
            return null;
        }

        return ProductPolicyDocument.builder()
                .id(policy.getId())
                .freeTransactionLimit(policy.getFreeTransactionLimit())
                .commissionAmount(policy.getCommissionAmount())
                .vipMinimumAverageDailyBalance(
                        policy.getVipMinimumAverageDailyBalance()
                )
                .build();
    }
}
