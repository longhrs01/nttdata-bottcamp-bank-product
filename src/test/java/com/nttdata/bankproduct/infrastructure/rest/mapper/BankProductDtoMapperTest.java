package com.nttdata.bankproduct.infrastructure.rest.mapper;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.dto.request.CreateBankProductRequest;
import com.nttdata.bankproduct.dto.request.UpdateBankProductRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BankProductDtoMapperTest {

    private final BankProductDtoMapper mapper = new BankProductDtoMapper();

    @Test
    void shouldMapCreateRequestToDomain() {
        CreateBankProductRequest request = new CreateBankProductRequest(
                "client-001",
                ClientType.BUSINESS_PYME,
                ProductType.CURRENT_ACCOUNT,
                BigDecimal.valueOf(1000),
                null,
                List.of("holder-001"),
                null
        );

        BankProduct product = mapper.toDomain(request);

        assertThat(product.getClientId()).isEqualTo("client-001");
        assertThat(product.getHolders()).containsExactly("holder-001");
        assertThat(product.getAuthorizedSigners()).isEmpty();
        assertThat(product.getMaintenanceCommissionEnabled()).isTrue();
    }

    @Test
    void shouldMapUpdateRequestToDomain() {
        UpdateBankProductRequest request = new UpdateBankProductRequest(
                BigDecimal.valueOf(500),
                null,
                List.of("holder-001"),
                List.of("signer-001"),
                Boolean.FALSE
        );

        BankProduct product = mapper.toDomain(request);

        assertThat(product.getBalance()).isEqualByComparingTo("500");
        assertThat(product.getActive()).isFalse();
    }

    @Test
    void shouldMapDomainToResponse() {
        BankProduct product = new BankProduct(
                "product-001",
                "client-001",
                ClientType.PERSONAL,
                ProductType.SAVINGS_ACCOUNT,
                "ACC-001",
                BigDecimal.valueOf(500),
                null,
                List.of(),
                List.of(),
                Boolean.TRUE,
                Boolean.TRUE,
                LocalDateTime.now()
        );

        assertThat(mapper.toResponse(product).id()).isEqualTo("product-001");
    }
}
