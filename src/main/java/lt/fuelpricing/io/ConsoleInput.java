package lt.fuelpricing.io;

import lt.fuelpricing.validation.DateParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;

public class ConsoleInput {

    private final BufferedReader reader;

    public ConsoleInput(InputStream in) {
        this.reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    public BigDecimal readNonNegativeNumber(String prompt) throws IOException {
        while (true) {
            System.out.print(prompt);
            System.out.flush();

            String line = reader.readLine();
            if (line == null) {
                return null;
            }

            try {
                BigDecimal value = new BigDecimal(line.trim());
                if (value.compareTo(BigDecimal.ZERO) >= 0) {
                    return value;
                }
                System.out.println("Error: value must not be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Error: please enter a number.");
            }
        }
    }

    public LocalDate readDate(String prompt, LocalDate notBefore) throws IOException {
        while (true) {
            System.out.print(prompt);
            System.out.flush();

            String line = reader.readLine();
            if (line == null) {
                return null;
            }

            Optional<LocalDate> date = DateParser.parse(line);
            if (date.isEmpty()) {
                System.out.println("Error: invalid date. Use YYYY-MM-DD or DD/MM/YYYY.");
            } else if (notBefore != null && date.get().isBefore(notBefore)) {
                System.out.println("Error: end date must not be before start date.");
            } else {
                return date.get();
            }
        }
    }
}
