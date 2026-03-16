package ru.fastdelivery.domain.common.currency;

/**
 * Валюта для стоимости
 */
public record Currency(String code) {

    public Currency {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Currency code cannot be null or blank");
        }
    }
}
