package com.nttdata.bankproduct.domain.model;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class BankProduct {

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

    public BankProduct() {
    }

    public BankProduct(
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
            LocalDateTime createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.clientType = clientType;
        this.productType = productType;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.creditLimit = creditLimit;
        this.holders = holders;
        this.authorizedSigners = authorizedSigners;
        this.maintenanceCommissionEnabled = maintenanceCommissionEnabled;
        this.active = active;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public ClientType getClientType() {
        return clientType;
    }

    public void setClientType(ClientType clientType) {
        this.clientType = clientType;
    }

    public ProductType getProductType() {
        return productType;
    }

    public void setProductType(ProductType productType) {
        this.productType = productType;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public List<String> getHolders() {
        return holders;
    }

    public void setHolders(List<String> holders) {
        this.holders = holders;
    }

    public List<String> getAuthorizedSigners() {
        return authorizedSigners;
    }

    public void setAuthorizedSigners(List<String> authorizedSigners) {
        this.authorizedSigners = authorizedSigners;
    }

    public Boolean getMaintenanceCommissionEnabled() {
        return maintenanceCommissionEnabled;
    }

    public void setMaintenanceCommissionEnabled(
            Boolean maintenanceCommissionEnabled) {
        this.maintenanceCommissionEnabled = maintenanceCommissionEnabled;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
