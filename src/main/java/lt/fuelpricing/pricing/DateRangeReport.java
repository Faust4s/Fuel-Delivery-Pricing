package lt.fuelpricing.pricing;

import lt.fuelpricing.model.DateRangeSummary;
import lt.fuelpricing.model.PricedOrder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DateRangeReport {

    public static DateRangeSummary calculate(List<PricedOrder> orders, LocalDate start, LocalDate end) {
        int count = 0;
        BigDecimal totalVat = BigDecimal.ZERO;
        PricedOrder mostExpensive = null;

        for (PricedOrder order : orders) {
            if (order.date().isBefore(start) || order.date().isAfter(end)) {
                continue;
            }
            count++;
            totalVat = totalVat.add(order.result().vat());

            if (mostExpensive == null
                    || order.result().grandTotal().compareTo(mostExpensive.result().grandTotal()) > 0) {
                mostExpensive = order;
            }
        }

        if (count == 0) {
            return new DateRangeSummary(0, "N/A", new BigDecimal("0.00"));
        }
        return new DateRangeSummary(count, mostExpensive.id(), totalVat);
    }
}
