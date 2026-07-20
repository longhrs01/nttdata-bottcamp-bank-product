package com.nttdata.bankproduct.domain.model;

import java.math.BigDecimal;

public class ProductPolicy {

    private String id;
    private Integer freeTransactionLimit;
    private BigDecimal commissionAmount;
    private BigDecimal vipMinimumAverageDailyBalance;

    public ProductPolicy() {
    }

    public ProductPolicy(
            String id,
            Integer freeTransactionLimit,
            BigDecimal commissionAmount,
            BigDecimal vipMinimumAverageDailyBalance) {
        this.id = id;
        this.freeTransactionLimit = freeTransactionLimit;
        this.commissionAmount = commissionAmount;
        this.vipMinimumAverageDailyBalance = vipMinimumAverageDailyBalance;
    }

    public String getId() {
        return id;
    }

    public Integer getFreeTransactionLimit() {
        return freeTransactionLimit;
    }

    public BigDecimal getCommissionAmount() {
        return commissionAmount;
    }

    public BigDecimal getVipMinimumAverageDailyBalance() {
        return vipMinimumAverageDailyBalance;
    }
}
