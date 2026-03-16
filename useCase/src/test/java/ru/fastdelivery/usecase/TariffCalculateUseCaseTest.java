package ru.fastdelivery.usecase;

import org.junit.jupiter.api.Test;
import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TariffCalculateUseCaseTest {

    @Test
    void whenCalculate_thenReturnPrice() {

        var currency = new Currency("RUB");

        WeightPriceProvider weightProvider = new WeightPriceProvider() {
            @Override
            public ru.fastdelivery.domain.common.price.Price costPerKg() {
                return new ru.fastdelivery.domain.common.price.Price(
                        BigDecimal.valueOf(400),
                        currency
                );
            }

            @Override
            public ru.fastdelivery.domain.common.price.Price minimalPrice() {
                return new ru.fastdelivery.domain.common.price.Price(
                        BigDecimal.valueOf(350),
                        currency
                );
            }
        };

        VolumePriceProvider volumeProvider = () ->
                new ru.fastdelivery.domain.common.price.Price(
                        BigDecimal.valueOf(2000),
                        currency
                );

        var useCase = new TariffCalculateUseCase(weightProvider, volumeProvider);

        var pack = new Pack(
                new Weight(BigInteger.valueOf(1000)),
                100,
                100,
                100
        );

        var shipment = new Shipment(
                List.of(pack),
                currency,
                55,
                60,
                56,
                61
        );

        var price = useCase.calc(shipment);

        assertThat(price.amount()).isGreaterThan(BigDecimal.ZERO);
    }
}