package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import org.example.io.ConsoleInput;
import org.example.io.CsvWriter;
import org.example.io.FileHandler;
import org.example.model.FuelOrder;
import org.example.model.PricedOrder;
import org.example.pricing.PriceCalculator;
import org.example.pricing.Rates;
import org.example.validation.ValidationResult;
import org.example.validation.Validator;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        try {
            run();
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run() throws IOException {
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

        runTask2(orders, calculator, writer, input);
    }

    private static void runTask2(List<FuelOrder> orders, PriceCalculator calculator,
                                 CsvWriter writer, ConsoleInput input) throws IOException {
        BigDecimal vat = input.readNonNegativeNumber(
                "Enter custom VAT rate for Private clients (%): ");
        if (vat == null) {
            return;
        }

        BigDecimal excise = input.readNonNegativeNumber(
                "Enter custom Excise rate for Gasoline: ");
        if (excise == null) {
            return;
        }

        List<PricedOrder> task2 = price(orders, calculator, Rates.custom(vat, excise));
        writer.writePrices(Path.of("output", "task2.csv"), task2);
    }

    private static List<PricedOrder> price(List<FuelOrder> orders,
                                           PriceCalculator calculator, Rates rates) {
        List<PricedOrder> result = new ArrayList<>();
        for (FuelOrder order : orders) {
            result.add(new PricedOrder(order.id(), calculator.calculate(order, rates)));
        }
        return result;
    }
}
