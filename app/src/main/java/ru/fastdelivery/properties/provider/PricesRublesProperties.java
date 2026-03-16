package ru.fastdelivery.properties.provider;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.usecase.VolumePriceProvider;
import ru.fastdelivery.usecase.WeightPriceProvider;

import java.math.BigDecimal;

/**
 * Настройки базовых цен стоимости перевозки из конфига
 */
@Configuration
@ConfigurationProperties("cost.rub")
public class PricesRublesProperties implements WeightPriceProvider, VolumePriceProvider {

    private BigDecimal perKg;
    private BigDecimal minimal;
    private BigDecimal perM3;

    private final CurrencyFactory currencyFactory;

    public PricesRublesProperties(CurrencyFactory currencyFactory) {
        this.currencyFactory = currencyFactory;
    }

    public void setPerKg(BigDecimal perKg) {
        this.perKg = perKg;
    }

    public void setMinimal(BigDecimal minimal) {
        this.minimal = minimal;
    }

    public void setPerM3(BigDecimal perM3) {
        this.perM3 = perM3;
    }

    @Override
    public Price costPerKg() {
        return new Price(perKg, currencyFactory.create("RUB"));
    }

    @Override
    public Price minimalPrice() {
        return new Price(minimal, currencyFactory.create("RUB"));
    }

    @Override
    public Price costPerM3() {
        return new Price(perM3, currencyFactory.create("RUB"));
    }
}