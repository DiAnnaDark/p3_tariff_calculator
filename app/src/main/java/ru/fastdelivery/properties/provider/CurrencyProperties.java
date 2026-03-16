package ru.fastdelivery.properties.provider;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import ru.fastdelivery.domain.common.currency.CurrencyPropertiesProvider;

import java.util.List;

/**
 * Настройки валют из конфига
 */
@Configuration
@ConfigurationProperties("currency")
public class CurrencyProperties implements CurrencyPropertiesProvider {

    private List<String> available;

    public void setAvailable(List<String> available) {
        this.available = available;
    }

    @Override
    public boolean isAvailable(String code) {
        return available != null && available.contains(code);
    }
}