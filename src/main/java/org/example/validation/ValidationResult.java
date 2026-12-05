package org.example.validation;

import org.example.model.FuelOrder;

public record ValidationResult(String id, FuelOrder order, ErrorCode error) {
    public boolean isValid() { return error == null; }
}
