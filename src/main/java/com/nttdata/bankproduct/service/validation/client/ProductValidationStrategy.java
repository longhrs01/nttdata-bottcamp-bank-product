package com.nttdata.bankproduct.service.validation.client;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import io.reactivex.rxjava3.core.Completable;

public interface ProductValidationStrategy {

    ClientType supportedClientType();

    Completable validate(BankProduct product);
}