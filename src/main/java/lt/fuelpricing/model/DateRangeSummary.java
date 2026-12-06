package lt.fuelpricing.model;

import java.math.BigDecimal;

public record DateRangeSummary(int count, String mostExpensiveId, BigDecimal totalVat) {
}
