package com.nttdata.bankproduct.domain.model;

import com.nttdata.bankproduct.domain.model.enums.MovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BankMovement {

    private String id;
    private String productId;
    private MovementType movementType;
    private BigDecimal amount;
    private BigDecimal balanceAfterMovement;
    private LocalDateTime createdAt;

    public BankMovement() {
    }

    public BankMovement(
            String id,
            String productId,
            MovementType movementType,
            BigDecimal amount,
            BigDecimal balanceAfterMovement,
            LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.movementType = movementType;
        this.amount = amount;
        this.balanceAfterMovement = balanceAfterMovement;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public MovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(MovementType movementType) {
        this.movementType = movementType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getBalanceAfterMovement() {
        return balanceAfterMovement;
    }

    public void setBalanceAfterMovement(BigDecimal balanceAfterMovement) {
        this.balanceAfterMovement = balanceAfterMovement;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}