package com.nttdata.bankproduct.service.validation.product;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class BusinessCreditCardConfigurationStrategy
        implements ProductConfigurationStrategy {

    @Override
    public ProductType supportedProductType() {
        return ProductType.BUSINESS_CREDIT_CARD;
    }

    @Override
    public void configure(BankProduct product) {
        validateCreditLimit(product);
        product.setBalance(BigDecimal.ZERO);
    }

    private void validateCreditLimit(BankProduct product) {
        if (product.getCreditLimit() == null
                || product.getCreditLimit().compareTo(BigDecimal.ZERO) <= 0) {

            throw new BusinessException(
                    "Credit limit must be greater than zero"
            );
        }
    }
}
