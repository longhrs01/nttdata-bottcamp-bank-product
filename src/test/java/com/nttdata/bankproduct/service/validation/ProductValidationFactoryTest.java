package com.nttdata.bankproduct.service.validation;

import com.nttdata.bankproduct.domain.model.enums.ClientType;
import com.nttdata.bankproduct.exception.BusinessException;
import com.nttdata.bankproduct.service.validation.client.BusinessProductValidationStrategy;
import com.nttdata.bankproduct.service.validation.client.PersonalProductValidationStrategy;
import com.nttdata.bankproduct.service.validation.client.ProductValidationFactory;
import com.nttdata.bankproduct.service.validation.client.ProductValidationStrategy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class ProductValidationFactoryTest {

    @Test
    void shouldResolveVipAndPymeToBaseStrategies() {
        PersonalProductValidationStrategy personalStrategy =
                mock(PersonalProductValidationStrategy.class);
        BusinessProductValidationStrategy businessStrategy =
                mock(BusinessProductValidationStrategy.class);

        org.mockito.Mockito.when(personalStrategy.supportedClientType())
                .thenReturn(ClientType.PERSONAL);
        org.mockito.Mockito.when(businessStrategy.supportedClientType())
                .thenReturn(ClientType.BUSINESS);

        ProductValidationFactory factory =
                new ProductValidationFactory(List.of(
                        personalStrategy,
                        businessStrategy
                ));

        ProductValidationStrategy vipStrategy =
                factory.getStrategy(ClientType.PERSONAL_VIP);
        ProductValidationStrategy pymeStrategy =
                factory.getStrategy(ClientType.BUSINESS_PYME);

        assertThat(vipStrategy).isSameAs(personalStrategy);
        assertThat(pymeStrategy).isSameAs(businessStrategy);
    }

    @Test
    void shouldFailWhenStrategyIsMissing() {
        ProductValidationFactory factory =
                new ProductValidationFactory(List.of());

        assertThrows(
                BusinessException.class,
                () -> factory.getStrategy(ClientType.PERSONAL)
        );
    }
}
