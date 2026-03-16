package ru.fastdelivery.presentation.calc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import ru.fastdelivery.domain.common.currency.CurrencyFactory;
import ru.fastdelivery.domain.common.weight.Weight;
import ru.fastdelivery.domain.delivery.pack.Pack;
import ru.fastdelivery.domain.delivery.shipment.Shipment;
import ru.fastdelivery.presentation.api.request.CalculatePackagesRequest;
import ru.fastdelivery.presentation.api.request.CargoPackage;
import ru.fastdelivery.presentation.api.response.CalculatePackagesResponse;
import ru.fastdelivery.usecase.TariffCalculateUseCase;

@RestController
@RequestMapping("/api/v1/calculate/")
@Tag(name = "Расчеты стоимости доставки")
public class CalculateController {

    private final TariffCalculateUseCase tariffCalculateUseCase;
    private final CurrencyFactory currencyFactory;

    public CalculateController(
            TariffCalculateUseCase tariffCalculateUseCase,
            CurrencyFactory currencyFactory
    ) {
        this.tariffCalculateUseCase = tariffCalculateUseCase;
        this.currencyFactory = currencyFactory;
    }

    @PostMapping
    @Operation(summary = "Расчет стоимости по упаковкам груза")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful operation"),
            @ApiResponse(responseCode = "400", description = "Invalid input provided")
    })
    public CalculatePackagesResponse calculate(
            @Valid @RequestBody CalculatePackagesRequest request
    ) {

        var packs = request.packages()
                .stream()
                .map(this::toPack)
                .toList();

        var shipment = new Shipment(
                packs,
                currencyFactory.create(request.currencyCode()),
                request.departure().latitude().doubleValue(),
                request.departure().longitude().doubleValue(),
                request.destination().latitude().doubleValue(),
                request.destination().longitude().doubleValue()
        );

        var calculatedPrice = tariffCalculateUseCase.calc(shipment);
        var minimalPrice = tariffCalculateUseCase.minimalPrice();

        return new CalculatePackagesResponse(calculatedPrice, minimalPrice);
    }

    private Pack toPack(CargoPackage cargoPackage) {

        return new Pack(
                new Weight(cargoPackage.weight()),
                cargoPackage.length(),
                cargoPackage.width(),
                cargoPackage.height()
        );
    }
}