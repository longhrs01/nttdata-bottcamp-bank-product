package com.nttdata.bankproduct.service.validation.product;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CurrentAccountConfigurationStrategy
        implements ProductConfigurationStrategy {

    @Override
    public ProductType supportedProductType() {
        return ProductType.CURRENT_ACCOUNT;
    }

    @Override
    public void configure(BankProduct product) {
        product.setBalance(defaultAmount(product.getBalance()));
        product.setCreditLimit(null);
    }

    private BigDecimal defaultAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}