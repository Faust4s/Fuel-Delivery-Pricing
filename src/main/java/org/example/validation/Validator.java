package org.example.validation;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.model.ClientType;
import org.example.model.FuelOrder;
import org.example.model.FuelType;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.math.BigDecimal;

public class Validator {
    private static final List<String> FIELDS =
            List.of("id", "type", "client", "date", "volume", "distance", "basePrice");

    private static final DateTimeFormatter ISO = DateTimeFormatter
            .ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

    private static final DateTimeFormatter DMY = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final Set<String> seenIds = new HashSet<>();

    public ValidationResult validate(JsonNode node) {

        String id = hasValue(node, "id") ? node.get("id").asText() : null;
        boolean duplicate = id != null && !seenIds.add(id);

        for (String field : FIELDS) {
            if (!hasValue(node, field))
                return error(id, ErrorCode.MISSING_FIELD);
        }

        FuelType type = FuelType.from(node.get("type").asText()).orElse(null);
        if (type == null)
            return error(id, ErrorCode.UNKNOWN_TYPE);

        ClientType client = ClientType.from(node.get("client").asText()).orElse(null);
        if (client == null)
            return error(id, ErrorCode.UNKNOWN_CLIENT);

        LocalDate date = parseDate(node.get("date").asText()).orElse(null);
        if (date == null)
            return error(id, ErrorCode.INVALID_DATE);

        BigDecimal volume = number(node.get("volume"));
        BigDecimal distance = number(node.get("distance"));
        BigDecimal basePrice = number(node.get("basePrice"));

        if (volume == null || volume.compareTo(BigDecimal.ZERO) <= 0
                || distance == null || distance.compareTo(BigDecimal.ZERO) < 0
                || basePrice == null || basePrice.compareTo(BigDecimal.ZERO) < 0) {
            return error(id, ErrorCode.INVALID_VALUE);
        }

        if (duplicate)
            return error(id, ErrorCode.DUPLICATE_ID);

        return new ValidationResult(id,
                new FuelOrder(id, type, client, date, volume, distance, basePrice), null);
    }

    private static boolean hasValue(JsonNode node, String field) {
        return node.has(field) && !node.get(field).isNull();
    }

    private static BigDecimal number(JsonNode n) {
        return n.isNumber() ? n.decimalValue() : null;
    }

    private static ValidationResult error(String id, ErrorCode code) {
        return new ValidationResult(id, null, code);
    }

    public static Optional<LocalDate> parseDate(String text) {
        for (DateTimeFormatter f : List.of(ISO, DMY)) {
            try {
                return Optional.of(LocalDate.parse(text.trim(), f));
            } catch (DateTimeParseException ignored) { }
        }
        return Optional.empty();
    }
}
