package lt.fuelpricing.model;

import java.math.BigDecimal;

public record PriceResult(
        BigDecimal netFuelPrice,
        BigDecimal logisticsCost,
        BigDecimal excise,
        BigDecimal vat,
        BigDecimal totalTax,
        BigDecimal grandTotal) {
}
