package com.nttdata.bankproduct.service.validation.product;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ProductType;

public interface ProductConfigurationStrategy {

    ProductType supportedProductType();

    void configure(BankProduct product);
}