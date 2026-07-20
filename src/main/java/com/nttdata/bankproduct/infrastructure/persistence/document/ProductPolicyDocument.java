package com.nttdata.bankproduct.infrastructure.persistence.document;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "product_policies")
public class ProductPolicyDocument {

    @Id
    private String id;

    private Integer freeTransactionLimit;

    private BigDecimal commissionAmount;

    private BigDecimal vipMinimumAverageDailyBalance;
}
