package com.nttdata.bankproduct.service.validation.client;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class ProductValidationFactory {

    private final Map<ClientType, ProductValidationStrategy> strategies;

    public ProductValidationFactory(
            List<ProductValidationStrategy> strategies) {

        this.strategies = new EnumMap<>(ClientType.class);

        strategies.forEach(strategy ->
                this.strategies.put(
                        strategy.supportedClientType(),
                        strategy
                )
        );
    }

    public ProductValidationStrategy getStrategy(ClientType clientType) {

        ProductValidationStrategy strategy =
                strategies.get(resolveBaseType(clientType));

        if (strategy == null) {
            throw new BusinessException(
                    "Unsupported client type: " + clientType
            );
        }

        return strategy;
    }

    private ClientType resolveBaseType(ClientType clientType) {
        if (clientType == ClientType.PERSONAL_VIP) {
            return ClientType.PERSONAL;
        }

        if (clientType == ClientType.BUSINESS_PYME) {
            return ClientType.BUSINESS;
        }

        return clientType;
    }
}
