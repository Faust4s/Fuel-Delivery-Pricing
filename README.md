# Fuel Delivery Pricing

## How to run
Requires JDK 21 and internet access on the first run (the Maven Wrapper downloads Maven and the dependencies).
Put `shipments.json` in the project folder and run from that folder:

    ./mvnw -q compile exec:java

On Windows: `mvnw.cmd -q compile exec:java`

Answers are read from standard input, one per line, in this order: Task 2 VAT, Task 2 excise, Bonus 1 start date, Bonus 1 end date. Invalid answers are rejected and asked again.

    printf "25\n0.52\n2024-01-01\n2024-01-31\n" | ./mvnw -q compile exec:java

Output files are written to `output/`.

## Parts done
Task 1, Task 2, Bonus 1.

## Dates
Both formats are accepted: `YYYY-MM-DD` and `DD/MM/YYYY`. The format is checked with a regex and the date itself with `DateTimeFormatter` in `ResolverStyle.STRICT` mode, so impossible dates such as `2023-02-30` are invalid. Leading and trailing spaces are ignored. The same rules apply to the Bonus 1 console input.

## AI usage
I used Claude (Anthropic) to:
- plan the task and the overall approach,
- read and parse the JSON file with Jackson,
- design the validation, including the date regex,
- work with `BigDecimal` and calculate a delivery correctly,
- write the output files,
- set up Maven and the Maven Wrapper,
- explain some Java concepts and review the solution against the task.