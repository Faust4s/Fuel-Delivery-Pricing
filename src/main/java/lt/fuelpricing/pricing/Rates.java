package lt.fuelpricing.pricing;

import lt.fuelpricing.model.ClientType;
import lt.fuelpricing.model.FuelType;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Rates {

    private static final BigDecimal DELIVERY_PER_KM = new BigDecimal("1.80");
    private static final BigDecimal SMALL_LOAD_FEE = new BigDecimal("150.00");
    private static final BigDecimal SMALL_LOAD_LIMIT = new BigDecimal("1000");

    private static final BigDecimal BIG_DISCOUNT_LIMIT = new BigDecimal("20000");
    private static final BigDecimal BIG_DISCOUNT = new BigDecimal("0.10");
    private static final BigDecimal MEDIUM_DISCOUNT_LIMIT = new BigDecimal("5000");
    private static final BigDecimal MEDIUM_DISCOUNT = new BigDecimal("0.05");

    private static final LocalDate VAT_CHANGE_DATE = LocalDate.of(2024, 1, 1);
    private static final BigDecimal VAT_BEFORE = new BigDecimal("0.21");
    private static final BigDecimal VAT_AFTER = new BigDecimal("0.23");

    private static final BigDecimal DEFAULT_GASOLINE_EXCISE = new BigDecimal("0.47");
    private static final BigDecimal DIESEL_EXCISE = new BigDecimal("0.33");
    private static final BigDecimal LPG_EXCISE = new BigDecimal("0.18");

    private final BigDecimal customPrivateVat;
    private final BigDecimal gasolineExcise;

    private Rates(BigDecimal customPrivateVat, BigDecimal gasolineExcise) {
        this.customPrivateVat = customPrivateVat;
        this.gasolineExcise = gasolineExcise;
    }

    public static Rates standard() {
        return new Rates(null, DEFAULT_GASOLINE_EXCISE);
    }

    public static Rates custom(BigDecimal vatPercent, BigDecimal gasolineExcise) {
        return new Rates(vatPercent.movePointLeft(2), gasolineExcise);
    }

    public BigDecimal deliveryPerKm() {
        return DELIVERY_PER_KM;
    }

    public BigDecimal smallLoadFee(BigDecimal volume) {
        return volume.compareTo(SMALL_LOAD_LIMIT) < 0 ? SMALL_LOAD_FEE : BigDecimal.ZERO;
    }

    public BigDecimal discountRate(BigDecimal volume) {
        if (volume.compareTo(BIG_DISCOUNT_LIMIT) > 0) {
            return BIG_DISCOUNT;
        }
        if (volume.compareTo(MEDIUM_DISCOUNT_LIMIT) > 0) {
            return MEDIUM_DISCOUNT;
        }
        return BigDecimal.ZERO;
    }

    public BigDecimal excisePerLitre(FuelType type) {
        return switch (type) {
            case GASOLINE -> gasolineExcise;
            case DIESEL -> DIESEL_EXCISE;
            case LPG -> LPG_EXCISE;
        };
    }

    public BigDecimal vatRate(ClientType client, LocalDate date) {
        if (client == ClientType.EXEMPT) {
            return BigDecimal.ZERO;
        }
        if (customPrivateVat != null) {
            return customPrivateVat;
        }
        return date.isBefore(VAT_CHANGE_DATE) ? VAT_BEFORE : VAT_AFTER;
    }
}
