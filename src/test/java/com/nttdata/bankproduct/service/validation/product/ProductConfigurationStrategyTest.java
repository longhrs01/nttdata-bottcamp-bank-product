package com.nttdata.bankproduct.service.validation.product;

import com.nttdata.bankproduct.domain.model.BankProduct;
import com.nttdata.bankproduct.domain.model.enums.ProductType;
import com.nttdata.bankproduct.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductConfigurationStrategyTest {

    @Test
    void shouldConfigureBankAccountsWithDefaultZeroBalance() {
        List<ProductConfigurationStrategy> strategies = List.of(
                new SavingsAccountConfigurationStrategy(),
                new CurrentAccountConfigurationStrategy(),
                new FixedTermAccountConfigurationStrategy()
        );

        strategies.forEach(strategy -> {
            BankProduct product = new BankProduct();
            product.setCreditLimit(BigDecimal.valueOf(100));

            strategy.configure(product);

            assertThat(product.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(product.getCreditLimit()).isNull();
        });
    }

    @Test
    void shouldConfigureCreditProductsWithZeroDebt() {
        List<ProductConfigurationStrategy> strategies = List.of(
                new PersonalCreditConfigurationStrategy(),
                new BusinessCreditConfigurationStrategy(),
                new PersonalCreditCardConfigurationStrategy(),
                new BusinessCreditCardConfigurationStrategy()
        );

        strategies.forEach(strategy -> {
            BankProduct product = new BankProduct();
            product.setBalance(BigDecimal.valueOf(100));
            product.setCreditLimit(BigDecimal.valueOf(1000));

            strategy.configure(product);

            assertThat(product.getBalance()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(product.getCreditLimit()).isEqualByComparingTo("1000");
        });
    }

    @Test
    void shouldRejectCreditProductsWithoutPositiveLimit() {
        ProductConfigurationStrategy strategy =
                new PersonalCreditCardConfigurationStrategy();
        BankProduct product = new BankProduct();
        product.setCreditLimit(BigDecimal.ZERO);

        assertThrows(
                BusinessException.class,
                () -> strategy.configure(product)
        );
    }

    @Test
    void shouldReturnStrategyFromFactory() {
        ProductConfigurationFactory factory =
                new ProductConfigurationFactory(List.of(
                        new SavingsAccountConfigurationStrategy()
                ));

        assertThat(factory.getStrategy(ProductType.SAVINGS_ACCOUNT))
                .isInstanceOf(SavingsAccountConfigurationStrategy.class);
    }
}
