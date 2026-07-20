package com.nttdata.bankproduct.infrastructure.persistence.mapper;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.infrastructure.persistence.document.BankProductDocument;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BankProductMapperTest {

    private final BankProductMapper mapper = new BankProductMapper();

    @Test
    void shouldMapDocumentToDomainAndBack() {
        BankProductDocument document = BankProductDocument.builder()
                .id("product-001")
                .clientId("client-001")
                .clientType(ClientType.BUSINESS_PYME)
                .productType(ProductType.CURRENT_ACCOUNT)
                .accountNumber("001")
                .balance(BigDecimal.valueOf(1000))
                .holders(List.of("holder-001"))
                .authorizedSigners(List.of("signer-001"))
                .maintenanceCommissionEnabled(Boolean.FALSE)
                .active(Boolean.TRUE)
                .createdAt(LocalDateTime.now())
                .build();

        BankProduct domain = mapper.toDomain(document);
        BankProductDocument mappedDocument = mapper.toDocument(domain);

        assertThat(domain.getId()).isEqualTo("product-001");
        assertThat(mappedDocument.getClientType())
                .isEqualTo(ClientType.BUSINESS_PYME);
        assertThat(mappedDocument.getMaintenanceCommissionEnabled()).isFalse();
    }

    @Test
    void shouldReturnNullWhenInputIsNull() {
        assertThat(mapper.toDomain(null)).isNull();
        assertThat(mapper.toDocument(null)).isNull();
    }
}
