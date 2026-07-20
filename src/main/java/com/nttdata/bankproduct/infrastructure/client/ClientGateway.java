package com.nttdata.bankproduct.infrastructure.client;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import io.reactivex.rxjava3.core.Single;

public interface ClientGateway {

    Single<ClientType> findClientTypeById(String clientId);
}
