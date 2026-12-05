package org.example.model;

import java.time.LocalDate;

public record PricedOrder(String id, LocalDate date, PriceResult result) {}
