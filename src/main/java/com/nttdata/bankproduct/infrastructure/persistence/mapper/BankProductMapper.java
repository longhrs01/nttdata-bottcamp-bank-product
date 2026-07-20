package com.nttdata.bankproduct.infrastructure.persistence.mapper;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankProductDocument;
import org.springframework.stereotype.Component;

@Component
public class BankProductMapper {

    public BankProduct toDomain(BankProductDocument entity) {
        if (entity == null) {
            return null;
        }

        return new BankProduct(
                entity.getId(),
                entity.getClientId(),
                entity.getClientType(),
                entity.getProductType(),
                entity.getAccountNumber(),
                entity.getBalance(),
                entity.getCreditLimit(),
                entity.getHolders(),
                entity.getAuthorizedSigners(),
                entity.getMaintenanceCommissionEnabled(),
                entity.getActive(),
                entity.getCreatedAt()
        );
    }

    public BankProductDocument toDocument(BankProduct domain) {
        if (domain == null) {
            return null;
        }

        return BankProductDocument.builder()
                .id(domain.getId())
                .clientId(domain.getClientId())
                .clientType(domain.getClientType())
                .productType(domain.getProductType())
                .accountNumber(domain.getAccountNumber())
                .balance(domain.getBalance())
                .creditLimit(domain.getCreditLimit())
                .holders(domain.getHolders())
                .authorizedSigners(domain.getAuthorizedSigners())
                .maintenanceCommissionEnabled(
                        domain.getMaintenanceCommissionEnabled()
                )
                .active(domain.getActive())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
