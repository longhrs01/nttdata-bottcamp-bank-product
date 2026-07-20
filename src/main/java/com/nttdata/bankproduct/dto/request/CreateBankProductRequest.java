package com.nttdata.bankproduct.dto.request;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateBankProductRequest(

        @NotBlank(message = "Client id is required")
        String clientId,

        @NotNull(message = "Client type is required")
        ClientType clientType,

        @NotNull(message = "Product type is required")
        ProductType productType,

        @NotNull(message = "Initial balance is required")
        @DecimalMin(
                value = "0.00",
                inclusive = true,
                message = "Initial balance cannot be negative"
        )
        BigDecimal initialBalance,

        @DecimalMin(
                value = "0.01",
                inclusive = true,
                message = "Credit limit must be greater than zero"
        )
        BigDecimal creditLimit,

        List<@NotBlank(message = "Holder id cannot be blank") String> holders,

        List<@NotBlank(message = "Authorized signer id cannot be blank") String>
        authorizedSigners

) {

    @AssertTrue(
            message = "Business clients can only have current accounts, business credits or business credit cards"
    )
    public boolean isProductAllowedForBusinessClient() {

        if (clientType == null || productType == null) {
            return true;
        }

        if (clientType != ClientType.BUSINESS
                && clientType != ClientType.BUSINESS_PYME) {
            return true;
        }

        return productType == ProductType.CURRENT_ACCOUNT
                || productType == ProductType.BUSINESS_CREDIT
                || productType == ProductType.BUSINESS_CREDIT_CARD;
    }

    @AssertTrue(
            message = "Personal clients cannot acquire business products"
    )
    public boolean isProductAllowedForPersonalClient() {

        if (clientType == null || productType == null) {
            return true;
        }

        if (clientType != ClientType.PERSONAL
                && clientType != ClientType.PERSONAL_VIP) {
            return true;
        }

        return productType != ProductType.BUSINESS_CREDIT
                && productType != ProductType.BUSINESS_CREDIT_CARD;
    }

    @AssertTrue(
            message = "Credit limit is required for credit products"
    )
    public boolean isCreditLimitValid() {

        if (productType == null) {
            return true;
        }

        if (!isCreditProduct()) {
            return creditLimit == null;
        }

        return creditLimit != null
                && creditLimit.compareTo(BigDecimal.ZERO) > 0;
    }

    @AssertTrue(
            message = "Business bank accounts must have at least one holder"
    )
    public boolean hasRequiredBusinessHolders() {

        if (clientType == null || productType == null) {
            return true;
        }

        if ((clientType != ClientType.BUSINESS
                && clientType != ClientType.BUSINESS_PYME)
                || !isBankAccount()) {
            return true;
        }

        return holders != null && !holders.isEmpty();
    }

    @AssertTrue(
            message = "Holders and authorized signers are only allowed for business bank accounts"
    )
    public boolean hasValidParticipants() {

        if (clientType == null || productType == null) {
            return true;
        }

        boolean hasHolders = holders != null && !holders.isEmpty();
        boolean hasSigners =
                authorizedSigners != null && !authorizedSigners.isEmpty();

        if (!hasHolders && !hasSigners) {
            return true;
        }

        return (clientType == ClientType.BUSINESS
                || clientType == ClientType.BUSINESS_PYME)
                && isBankAccount();
    }

    @AssertTrue(
            message = "Initial balance only applies to bank accounts"
    )
    public boolean isInitialBalanceValid() {

        if (productType == null || initialBalance == null) {
            return true;
        }

        if (isBankAccount()) {
            return initialBalance.compareTo(BigDecimal.ZERO) >= 0;
        }

        return initialBalance.compareTo(BigDecimal.ZERO) == 0;
    }

    private boolean isBankAccount() {
        return productType == ProductType.SAVINGS_ACCOUNT
                || productType == ProductType.CURRENT_ACCOUNT
                || productType == ProductType.FIXED_TERM_ACCOUNT;
    }

    private boolean isCreditProduct() {
        return productType == ProductType.PERSONAL_CREDIT
                || productType == ProductType.BUSINESS_CREDIT
                || productType == ProductType.PERSONAL_CREDIT_CARD
                || productType == ProductType.BUSINESS_CREDIT_CARD;
    }
}
