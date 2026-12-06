package lt.fuelpricing.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FuelOrder(
        String id,
        FuelType type,
        ClientType client,
        LocalDate date,
        BigDecimal volume,
        BigDecimal distance,
        BigDecimal basePrice) {
}
