package com.nttdata.bankproduct.dto.response;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BankProductResponse(
        String id,
        String clientId,
        ClientType clientType,
        ProductType productType,
        String accountNumber,
        BigDecimal balance,
        BigDecimal creditLimit,
        List<String> holders,
        List<String> authorizedSigners,
        Boolean maintenanceCommissionEnabled,
        Boolean active,
        LocalDateTime createdAt
) {
}
