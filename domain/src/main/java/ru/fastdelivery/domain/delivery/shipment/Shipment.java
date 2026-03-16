package ru.fastdelivery.domain.delivery.shipment;

import ru.fastdelivery.domain.common.currency.Currency;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * @param packages упаковки в грузе
 * @param currency валюта объявленная для груза
 * @param departureLatitude широта пункта отправления
 * @param departureLongitude долгота пункта отправления
 * @param destinationLatitude широта пункта назначения
 * @param destinationLongitude долгота пункта назначения
 */
public record Shipment(
        List<Pack> packages,
        Currency currency,
        double departureLatitude,
        double departureLongitude,
        double destinationLatitude,
        double destinationLongitude
) {

    private static final int EARTH_RADIUS = 6371;

    public Shipment {

        if (packages == null || packages.isEmpty()) {
            throw new IllegalArgumentException("Packages cannot be empty");
        }

        if (currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }
    }

    public Weight weightAllPackages() {
        return packages.stream()
                .map(Pack::weight)
                .reduce(Weight.zero(), Weight::add);
    }

    public BigDecimal volumeAllPackages() {

        BigDecimal total = BigDecimal.ZERO;

        for (Pack pack : packages) {

            int length = round50(pack.length());
            int width = round50(pack.width());
            int height = round50(pack.height());

            BigDecimal volume = BigDecimal.valueOf(length)
                    .multiply(BigDecimal.valueOf(width))
                    .multiply(BigDecimal.valueOf(height))
                    .divide(BigDecimal.valueOf(1_000_000_000L), 4, RoundingMode.HALF_UP);

            total = total.add(volume);
        }

        return total;
    }

    public BigDecimal distanceKm() {

        double latDistance = Math.toRadians(destinationLatitude - departureLatitude);
        double lonDistance = Math.toRadians(destinationLongitude - departureLongitude);

        double a =
                Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                        + Math.cos(Math.toRadians(departureLatitude))
                        * Math.cos(Math.toRadians(destinationLatitude))
                        * Math.sin(lonDistance / 2)
                        * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return BigDecimal.valueOf(EARTH_RADIUS * c);
    }

    private int round50(int value) {
        return ((value + 49) / 50) * 50;
    }
}