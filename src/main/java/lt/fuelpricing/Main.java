package lt.fuelpricing;

import com.fasterxml.jackson.databind.JsonNode;
import lt.fuelpricing.io.ConsoleInput;
import lt.fuelpricing.io.CsvWriter;
import lt.fuelpricing.io.ShipmentReader;
import lt.fuelpricing.model.DateRangeSummary;
import lt.fuelpricing.model.FuelOrder;
import lt.fuelpricing.model.PricedOrder;
import lt.fuelpricing.validation.ValidationResult;
import lt.fuelpricing.pricing.DateRangeReport;
import lt.fuelpricing.pricing.PriceCalculator;
import lt.fuelpricing.pricing.Rates;
import lt.fuelpricing.validation.Validator;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final Path SHIPMENTS_FILE = Path.of("shipments.json");
    private static final Path OUTPUT_DIR = Path.of("output");
    private static final Path TASK1_FILE = OUTPUT_DIR.resolve("task1.csv");
    private static final Path TASK2_FILE = OUTPUT_DIR.resolve("task2.csv");
    private static final Path BONUS1_FILE = OUTPUT_DIR.resolve("bonus1.csv");
    private static final Path ERRORS_FILE = OUTPUT_DIR.resolve("errors.csv");

    public static void main(String[] args) {
        try {
            processShipments();
        } catch (NoSuchFileException e) {
            System.err.println("Error: Input file not found: " + e.getFile());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void processShipments() throws IOException {
        deleteOldOutputs();

        ShipmentReader reader = new ShipmentReader();
        Validator validator = new Validator();
        PriceCalculator calculator = new PriceCalculator();
        CsvWriter writer = new CsvWriter();
        ConsoleInput input = new ConsoleInput(System.in);

        List<JsonNode> records = reader.read(SHIPMENTS_FILE);

        List<FuelOrder> orders = new ArrayList<>();
        List<ValidationResult> errors = new ArrayList<>();

        for (JsonNode node : records) {
            ValidationResult result = validator.validate(node);
            if (result.isValid()) {
                orders.add(result.order());
            } else {
                errors.add(result);
            }
        }

        List<PricedOrder> task1 = price(orders, calculator, Rates.standard());

        writer.writePrices(TASK1_FILE, task1);
        writer.writeErrors(ERRORS_FILE, errors);

        List<PricedOrder> task2 = runWhatIfPricing(orders, calculator, writer, input);
        if (task2 != null) {
            runDateRangeReport(task2, writer, input);
        }
    }

    private static void deleteOldOutputs() throws IOException {
        for (Path file : List.of(TASK1_FILE, TASK2_FILE, BONUS1_FILE, ERRORS_FILE)) {
            Files.deleteIfExists(file);
        }
    }

    private static List<PricedOrder> runWhatIfPricing(List<FuelOrder> orders, PriceCalculator calculator,
                                                      CsvWriter writer, ConsoleInput input) throws IOException {
        BigDecimal vat = input.readNonNegativeNumber("Enter custom VAT rate for Private clients (%): ");
        if (vat == null) {
            return null;
        }

        BigDecimal excise = input.readNonNegativeNumber("Enter custom Excise rate for Gasoline: ");
        if (excise == null) {
            return null;
        }

        List<PricedOrder> task2 = price(orders, calculator, Rates.custom(vat, excise));
        writer.writePrices(TASK2_FILE, task2);
        return task2;
    }

    private static void runDateRangeReport(List<PricedOrder> task2, CsvWriter writer,
                                           ConsoleInput input) throws IOException {
        LocalDate start = input.readDate("Enter Start Date: ", null);
        if (start == null) {
            return;
        }

        LocalDate end = input.readDate("Enter End Date: ", start);
        if (end == null) {
            return;
        }

        DateRangeSummary summary = DateRangeReport.calculate(task2, start, end);
        writer.writeDateRangeSummary(BONUS1_FILE, summary);
    }

    private static List<PricedOrder> price(List<FuelOrder> orders, PriceCalculator calculator, Rates rates) {
        List<PricedOrder> result = new ArrayList<>();
        for (FuelOrder order : orders) {
            result.add(new PricedOrder(order.id(), order.date(), calculator.calculate(order, rates)));
        }
        return result;
    }
}
