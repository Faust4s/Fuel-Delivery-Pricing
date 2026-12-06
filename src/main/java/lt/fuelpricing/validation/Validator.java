package lt.fuelpricing.validation;

import com.fasterxml.jackson.databind.JsonNode;
import lt.fuelpricing.model.ClientType;
import lt.fuelpricing.model.FuelOrder;
import lt.fuelpricing.model.FuelType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Validator {

    private static final List<String> FIELDS =
            List.of("id", "type", "client", "date", "volume", "distance", "basePrice");

    private final Set<String> seenIds = new HashSet<>();

    public ValidationResult validate(JsonNode node) {
        String id = hasValue(node, "id") ? node.get("id").asText() : null;

        if (id != null && !seenIds.add(id)) {
            return error(id, ErrorCode.DUPLICATE_ID);
        }

        for (String field : FIELDS) {
            if (!hasValue(node, field)) {
                return error(id, ErrorCode.MISSING_FIELD);
            }
        }

        FuelType type = FuelType.from(node.get("type").asText()).orElse(null);
        if (type == null) {
            return error(id, ErrorCode.UNKNOWN_TYPE);
        }

        ClientType client = ClientType.from(node.get("client").asText()).orElse(null);
        if (client == null) {
            return error(id, ErrorCode.UNKNOWN_CLIENT);
        }

        LocalDate date = DateParser.parse(node.get("date").asText()).orElse(null);
        if (date == null) {
            return error(id, ErrorCode.INVALID_DATE);
        }

        BigDecimal volume = number(node.get("volume"));
        BigDecimal distance = number(node.get("distance"));
        BigDecimal basePrice = number(node.get("basePrice"));

        if (volume == null || volume.compareTo(BigDecimal.ZERO) <= 0
                || distance == null || distance.compareTo(BigDecimal.ZERO) < 0
                || basePrice == null || basePrice.compareTo(BigDecimal.ZERO) < 0) {
            return error(id, ErrorCode.INVALID_VALUE);
        }

        return new ValidationResult(id, new FuelOrder(id, type, client, date, volume, distance, basePrice), null);
    }

    private static boolean hasValue(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull();
    }

    private static BigDecimal number(JsonNode node) {
        return node.isNumber() ? node.decimalValue() : null;
    }

    private static ValidationResult error(String id, ErrorCode code) {
        return new ValidationResult(id, null, code);
    }
}
