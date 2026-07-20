package com.nttdata.bankproduct.service.validation.product;

import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class ProductConfigurationFactory {

    private final Map<ProductType, ProductConfigurationStrategy> strategies;

    public ProductConfigurationFactory(
            List<ProductConfigurationStrategy> strategies) {

        this.strategies = new EnumMap<>(ProductType.class);

        strategies.forEach(strategy ->
                this.strategies.put(
                        strategy.supportedProductType(),
                        strategy
                )
        );
    }

    public ProductConfigurationStrategy getStrategy(ProductType productType) {
        ProductConfigurationStrategy strategy = strategies.get(productType);

        if (strategy == null) {
            throw new BusinessException(
                    "Unsupported product type: " + productType
            );
        }

        return strategy;
    }
}