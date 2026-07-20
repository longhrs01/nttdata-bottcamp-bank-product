package com.nttdata.bankproduct.dto.request;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CreateBankProductRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void shouldAllowBankAccountOpeningAmountToBeZero() {
        CreateBankProductRequest request = new CreateBankProductRequest(
                "client-001",
                ClientType.PERSONAL,
                ProductType.SAVINGS_ACCOUNT,
                BigDecimal.ZERO,
                null,
                List.of(),
                List.of()
        );

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void shouldRejectNegativeBankAccountOpeningAmount() {
        CreateBankProductRequest request = new CreateBankProductRequest(
                "client-001",
                ClientType.PERSONAL,
                ProductType.SAVINGS_ACCOUNT,
                BigDecimal.valueOf(-1),
                null,
                List.of(),
                List.of()
        );

        assertThat(validator.validate(request))
                .anyMatch(violation ->
                        violation.getPropertyPath()
                                .toString()
                                .equals("initialBalance"));
    }
}
