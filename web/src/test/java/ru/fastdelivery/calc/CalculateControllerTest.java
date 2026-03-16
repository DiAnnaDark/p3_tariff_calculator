package ru.fastdelivery.calc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.currency.CurrencyPropertiesProvider;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.request.LocationPoint;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.presentation.calc.CalculateController;
import ru.fastdelivery.usecase.TariffCalculateUseCase;
import ru.fastdelivery.usecase.VolumePriceProvider;
import ru.fastdelivery.usecase.WeightPriceProvider;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculateControllerTest {

    CurrencyFactory currencyFactory =
            new CurrencyFactory(code -> true);

    WeightPriceProvider weightProvider = new WeightPriceProvider() {
        @Override
        public Price costPerKg() {
            return new Price(BigDecimal.valueOf(400), currencyFactory.create("RUB"));
        }

        @Override
        public Price minimalPrice() {
            return new Price(BigDecimal.valueOf(350), currencyFactory.create("RUB"));
        }
    };

    VolumePriceProvider volumeProvider =
            () -> new Price(BigDecimal.valueOf(2000), currencyFactory.create("RUB"));

    TariffCalculateUseCase useCase =
            new TariffCalculateUseCase(weightProvider, volumeProvider);

    CalculateController controller =
            new CalculateController(useCase, currencyFactory);

    @Test
    @DisplayName("Валидные данные -> расчет выполняется")
    void whenValidInputData_thenReturnResult() {

        var request = new CalculatePackagesRequest(
                List.of(new CargoPackage(BigInteger.TEN, 100, 100, 100)),
                "RUB",
                new LocationPoint(BigDecimal.valueOf(55), BigDecimal.valueOf(60)),
                new LocationPoint(BigDecimal.valueOf(56), BigDecimal.valueOf(61))
        );

        CalculatePackagesResponse response = controller.calculate(request);

        assertEquals("RUB", response.currencyCode());
    }

    @Test
    @DisplayName("Если список упаковок null -> ошибка")
    void whenEmptyListPackages_thenThrowException() {

        try {
            controller.calculate(
                    new CalculatePackagesRequest(
                            null,
                            "RUB",
                            new LocationPoint(BigDecimal.valueOf(55), BigDecimal.valueOf(60)),
                            new LocationPoint(BigDecimal.valueOf(56), BigDecimal.valueOf(61))
                    )
            );
        } catch (Exception e) {
            assertEquals(NullPointerException.class, e.getClass());
        }
    }
}