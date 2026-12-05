package org.example.io;

import org.example.model.DateRangeSummary;
import org.example.model.PricedOrder;
import org.example.model.PriceResult;
import org.example.validation.ValidationResult;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CsvWriter {

    private static final String NAME = "Faustas_Alekna";
    private static final String NEW_LINE = "\n";

    public void writePrices(Path file, List<PricedOrder> rows) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(NAME);
        lines.add("ShipmentID,NetFuelPrice,LogisticsCost,TotalTax,GrandTotal");

        for (PricedOrder row : rows) {
            PriceResult r = row.result();
            lines.add(String.join(",",
                    row.id(),
                    money(r.netFuelPrice()),
                    money(r.logisticsCost()),
                    money(r.totalTax()),
                    money(r.grandTotal())));
        }
        write(file, lines);
    }

    public void writeErrors(Path file, List<ValidationResult> errors) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(NAME);
        lines.add("ShipmentID,ErrorCode");

        for (ValidationResult e : errors) {
            String id = e.id() == null ? "" : e.id();
            lines.add(id + "," + e.error().name());
        }
        write(file, lines);
    }

    public void writeDateRangeSummary(Path file, DateRangeSummary result) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(NAME);
        lines.add("ShipmentCount,MostExpensiveID,TotalVAT");
        lines.add(result.count() + "," + result.mostExpensiveId() + ","
                + result.totalVat().toPlainString());
        write(file, lines);
    }

    private static void write(Path file, List<String> lines) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, String.join(NEW_LINE, lines) + NEW_LINE);
    }

    private static String money(BigDecimal value) {
        return value.toPlainString();
    }
}