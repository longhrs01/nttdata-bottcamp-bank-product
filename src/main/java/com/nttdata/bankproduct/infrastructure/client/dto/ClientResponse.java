package com.nttdata.bankproduct.infrastructure.client.dto;

import com.nttdata.bankproduct.domain.model.enums.ClientType;

public record ClientResponse(
        String id,
        ClientType clientType,
        String documentType,
        String documentNumber,
        String displayName,
        Boolean active
) {
}
