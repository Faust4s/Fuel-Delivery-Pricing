package org.example.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

public class ConsoleInput {

    private final BufferedReader reader;

    public  ConsoleInput(InputStream in){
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
}
