package lt.fuelpricing.validation;

import lt.fuelpricing.model.FuelOrder;

public record ValidationResult(String id, FuelOrder order, ErrorCode error) {

    public boolean isValid() {
        return error == null;
    }
}
