package ru.fastdelivery.domain.delivery.volume;

import ru.fastdelivery.domain.delivery.pack.PackDimensions;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class VolumeCalculator {

    public static BigDecimal calculate(PackDimensions dimensions) {

        int length = round50(dimensions.length());
        int width = round50(dimensions.width());
        int height = round50(dimensions.height());

        return BigDecimal.valueOf(length)
                .multiply(BigDecimal.valueOf(width))
                .multiply(BigDecimal.valueOf(height))
                .divide(BigDecimal.valueOf(1_000_000_000L), 4, RoundingMode.HALF_UP);
    }

    private static int round50(int value) {
        return ((value + 49) / 50) * 50;
    }
}