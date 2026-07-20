package com.nttdata.bankproduct.infrastructure.persistence.document;

import com.nttdata.bankproduct.domain.model.enums.MovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "movements")
public class BankMovementDocument {

    @Id
    private String id;

    private String productId;

    private MovementType movementType;

    private BigDecimal amount;

    private BigDecimal balanceAfterMovement;

    private LocalDateTime createdAt;
}