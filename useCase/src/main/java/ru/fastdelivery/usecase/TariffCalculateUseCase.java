package ru.fastdelivery.usecase;

import ru.fastdelivery.domain.common.price.Price;
import ru.fastdelivery.domain.delivery.shipment.Shipment;

import javax.inject.Named;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Named
public class TariffCalculateUseCase {

    private static final BigDecimal MIN_DISTANCE_KM = BigDecimal.valueOf(450);

    private final WeightPriceProvider weightPriceProvider;
    private final VolumePriceProvider volumePriceProvider;

    public TariffCalculateUseCase(
            WeightPriceProvider weightPriceProvider,
            VolumePriceProvider volumePriceProvider
    ) {
        this.weightPriceProvider = weightPriceProvider;
        this.volumePriceProvider = volumePriceProvider;
    }

    public Price calc(Shipment shipment) {

        Price basePrice = calculateBasePrice(shipment);

        BigDecimal distance = shipment.distanceKm();

        if (distance.compareTo(MIN_DISTANCE_KM) < 0) {
            return basePrice;
        }

        BigDecimal multiplier = distance
                .divide(MIN_DISTANCE_KM, 10, RoundingMode.HALF_UP);

        BigDecimal total = basePrice.amount()
                .multiply(multiplier)
                .setScale(2, RoundingMode.CEILING);

        return new Price(total, basePrice.currency());
    }

    public Price minimalPrice() {
        return weightPriceProvider.minimalPrice();
    }

    private Price calculateBasePrice(Shipment shipment) {

        Price weightPrice = calculateWeightPrice(shipment);
        Price volumePrice = calculateVolumePrice(shipment);

        return weightPrice.max(volumePrice);
    }

    private Price calculateWeightPrice(Shipment shipment) {

        BigDecimal weightKg = shipment.weightAllPackages().kilograms();

        Price calculated = weightPriceProvider
                .costPerKg()
                .multiply(weightKg);

        return calculated.max(weightPriceProvider.minimalPrice());
    }

    private Price calculateVolumePrice(Shipment shipment) {

        BigDecimal volume = shipment.volumeAllPackages();

        return volumePriceProvider
                .costPerM3()
                .multiply(volume);
    }
}