package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record LocationPoint(

        @Schema(description = "Широта", example = "55.446008")
        @NotNull
        BigDecimal latitude,

        @Schema(description = "Долгота", example = "65.339151")
        @NotNull
        BigDecimal longitude

) {

        private static final BigDecimal MIN_LAT = BigDecimal.valueOf(45);
        private static final BigDecimal MAX_LAT = BigDecimal.valueOf(65);

        private static final BigDecimal MIN_LON = BigDecimal.valueOf(30);
        private static final BigDecimal MAX_LON = BigDecimal.valueOf(96);

        public LocationPoint {

                if (latitude.compareTo(MIN_LAT) < 0 || latitude.compareTo(MAX_LAT) > 0) {
                        throw new IllegalArgumentException("Latitude must be between 45 and 65");
                }

                if (longitude.compareTo(MIN_LON) < 0 || longitude.compareTo(MAX_LON) > 0) {
                        throw new IllegalArgumentException("Longitude must be between 30 and 96");
                }
        }
}