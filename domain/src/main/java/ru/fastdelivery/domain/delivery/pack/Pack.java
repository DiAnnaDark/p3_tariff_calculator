package ru.fastdelivery.domain.delivery.pack;

import ru.fastdelivery.domain.common.weight.Weight;

import java.math.BigInteger;

/**
 * Упаковка груза
 *
 * @param weight вес товаров в упаковке
 * @param length длина упаковки (мм)
 * @param width ширина упаковки (мм)
 * @param height высота упаковки (мм)
 */
public record Pack(
        Weight weight,
        int length,
        int width,
        int height
) {

    private static final Weight MAX_WEIGHT = new Weight(BigInteger.valueOf(150_000));
    private static final int MAX_DIMENSION = 1500;

    public Pack {

        if (weight == null) {
            throw new IllegalArgumentException("Weight cannot be null");
        }

        if (weight.greaterThan(MAX_WEIGHT)) {
            throw new IllegalArgumentException("Package can't be more than " + MAX_WEIGHT);
        }

        if (length < 0 || width < 0 || height < 0) {
            throw new IllegalArgumentException("Package dimensions cannot be negative");
        }

        if (length > MAX_DIMENSION || width > MAX_DIMENSION || height > MAX_DIMENSION) {
            throw new IllegalArgumentException("Package dimensions cannot be greater than 1500 mm");
        }
    }
}