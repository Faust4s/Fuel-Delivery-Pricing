package lt.fuelpricing.validation;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Optional;
import java.util.regex.Pattern;

public final class DateParser {

    private static final Pattern ISO_SHAPE = Pattern.compile("(?!0000)\\d{4}-\\d{2}-\\d{2}");
    private static final Pattern DMY_SHAPE = Pattern.compile("\\d{2}/\\d{2}/(?!0000)\\d{4}");

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private DateParser() {
    }

    public static Optional<LocalDate> parse(String text) {
        String value = text.trim();
        if (ISO_SHAPE.matcher(value).matches()) {
            return parse(value, ISO);
        }
        if (DMY_SHAPE.matcher(value).matches()) {
            return parse(value, DMY);
        }
        return Optional.empty();
    }

    private static Optional<LocalDate> parse(String value, DateTimeFormatter formatter) {
        try {
            return Optional.of(LocalDate.parse(value, formatter));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }
}
