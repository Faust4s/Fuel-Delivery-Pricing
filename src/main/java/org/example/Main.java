package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.model.DateRangeSummary;
import org.example.io.ConsoleInput;
import org.example.io.CsvWriter;
import org.example.io.FileHandler;
import org.example.pricing.DateRangeReport;
import org.example.model.FuelOrder;
import org.example.model.PricedOrder;
import org.example.pricing.PriceCalculator;
import org.example.pricing.Rates;
import org.example.validation.ValidationResult;
import org.example.validation.Validator;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            processShipments();
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void processShipments() throws IOException {
        FileHandler files = new FileHandler();
        Validator validator = new Validator();
        PriceCalculator calculator = new PriceCalculator();
        CsvWriter writer = new CsvWriter();
        ConsoleInput input = new ConsoleInput(System.in);

        String json = files.read(Path.of("shipments.json"));
        List<JsonNode> records = files.parse(json);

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

        writer.writePrices(Path.of("output", "task1.csv"), task1);
        writer.writeErrors(Path.of("output", "errors.csv"), errors);

        List<PricedOrder> task2 = runWhatIfPricing(orders, calculator, writer, input);
        if (task2 != null) {
            runDateRangeReport(task2, writer, input);
        }
    }

    private static List<PricedOrder> runWhatIfPricing(List<FuelOrder> orders, PriceCalculator calculator,
                                                      CsvWriter writer, ConsoleInput input) throws IOException {
        BigDecimal vat = input.readNonNegativeNumber(
                "Enter custom VAT rate for Private clients (%): ");
        if (vat == null) {
            return null;
        }

        BigDecimal excise = input.readNonNegativeNumber(
                "Enter custom Excise rate for Gasoline: ");
        if (excise == null) {
            return null;
        }

        List<PricedOrder> task2 = price(orders, calculator, Rates.custom(vat, excise));
        writer.writePrices(Path.of("output", "task2.csv"), task2);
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
        writer.writeDateRangeSummary(Path.of("output", "bonus1.csv"), summary);
    }

    private static List<PricedOrder> price(List<FuelOrder> orders,
                                           PriceCalculator calculator, Rates rates) {
        List<PricedOrder> result = new ArrayList<>();
        for (FuelOrder order : orders) {
            result.add(new PricedOrder(order.id(), order.date(), calculator.calculate(order, rates)));
        }
        return result;
    }
}
