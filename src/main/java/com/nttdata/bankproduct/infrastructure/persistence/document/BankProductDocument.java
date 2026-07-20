package com.nttdata.bankproduct.infrastructure.persistence.document;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "products")
public class BankProductDocument {

    @Id
    private String id;

    private String clientId;

    private ClientType clientType;

    private ProductType productType;

    private String accountNumber;

    private BigDecimal balance;

    private BigDecimal creditLimit;

    private List<String> holders;

    private List<String> authorizedSigners;

    private Boolean maintenanceCommissionEnabled;

    private Boolean active;

    private LocalDateTime createdAt;
}
