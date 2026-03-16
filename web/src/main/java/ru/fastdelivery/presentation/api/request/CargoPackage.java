package ru.fastdelivery.presentation.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.math.BigInteger;

public record CargoPackage(

        @Schema(description = "Вес упаковки, граммы", example = "4564")
        @NotNull
        BigInteger weight,

        @Schema(description = "Длина упаковки, мм", example = "345")
        @NotNull
        Integer length,

        @Schema(description = "Ширина упаковки, мм", example = "589")
        @NotNull
        Integer width,

        @Schema(description = "Высота упаковки, мм", example = "234")
        @NotNull
        Integer height

) {
}