package lt.fuelpricing.model;

import java.util.Locale;
import java.util.Optional;

public enum ClientType {
    PRIVATE, EXEMPT;

    public static Optional<ClientType> from(String raw) {
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        for (ClientType type : values()) {
            if (type.name().equals(normalized)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
