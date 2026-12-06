package lt.fuelpricing.pricing;

import lt.fuelpricing.model.FuelOrder;
import lt.fuelpricing.model.PriceResult;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class PriceCalculator {

    public PriceResult calculate(FuelOrder order, Rates rates) {
        BigDecimal discountFactor = BigDecimal.ONE.subtract(rates.discountRate(order.volume()));

        BigDecimal net = round(order.volume().multiply(order.basePrice()).multiply(discountFactor));

        BigDecimal logistics = round(order.distance().multiply(rates.deliveryPerKm()))
                .add(rates.smallLoadFee(order.volume()));

        BigDecimal excise = round(order.volume().multiply(rates.excisePerLitre(order.type())));

        BigDecimal vatRate = rates.vatRate(order.client(), order.date());
        BigDecimal vat = round(net.add(logistics).add(excise).multiply(vatRate));

        BigDecimal totalTax = excise.add(vat);
        BigDecimal grandTotal = net.add(logistics).add(totalTax);

        return new PriceResult(net, logistics, excise, vat, totalTax, grandTotal);
    }

    private static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
