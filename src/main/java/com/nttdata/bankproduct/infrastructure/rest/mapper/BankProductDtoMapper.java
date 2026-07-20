package com.nttdata.bankproduct.infrastructure.rest.mapper;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.dto.request.CreateBankProductRequest;
import com.nttdata.bankproduct.dto.request.UpdateBankProductRequest;
import com.nttdata.bankproduct.dto.response.BankProductResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BankProductDtoMapper {

    public BankProduct toDomain(CreateBankProductRequest request) {
        return new BankProduct(
                null,
                request.clientId(),
                request.clientType(),
                request.productType(),
                null,
                request.initialBalance(),
                request.creditLimit(),
                defaultList(request.holders()),
                defaultList(request.authorizedSigners()),
                Boolean.TRUE,
                Boolean.TRUE,
                null
        );
    }

    public BankProduct toDomain(UpdateBankProductRequest request) {
        BankProduct product = new BankProduct();

        product.setBalance(request.balance());
        product.setCreditLimit(request.creditLimit());
        product.setHolders(copyIfNotNull(request.holders()));
        product.setAuthorizedSigners(
                copyIfNotNull(request.authorizedSigners())
        );
        product.setActive(request.active());

        return product;
    }

    public BankProductResponse toResponse(BankProduct product) {
        return new BankProductResponse(
                product.getId(),
                product.getClientId(),
                product.getClientType(),
                product.getProductType(),
                product.getAccountNumber(),
                product.getBalance(),
                product.getCreditLimit(),
                product.getHolders(),
                product.getAuthorizedSigners(),
                product.getMaintenanceCommissionEnabled(),
                product.getActive(),
                product.getCreatedAt()
        );
    }

    private List<String> defaultList(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }

    private List<String> copyIfNotNull(List<String> values) {
        return values == null ? null : List.copyOf(values);
    }

}
