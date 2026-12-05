# Fuel Delivery Pricing

## How to run
Requires Java 21. Put `shipments.json` in the project folder and run:

    ./mvnw -q compile exec:java

(Windows: `mvnw.cmd -q compile exec:java`)

Answers are read from standard input, one per line: Task 2 VAT, then Task 2 excise.

    printf "25\n0.52\n" | ./mvnw -q compile exec:java

## Parts done
Task 1, Task 2, Bonus 1

## Dates
Both formats (`YYYY-MM-DD`, `DD/MM/YYYY`) are parsed with a strict `DateTimeFormatter`, so impossible dates like 2023-02-30 give `INVALID_DATE`.

## AI usage
Claude: used to explain Java and BigDecimal concepts, review my code and help with Maven setup.