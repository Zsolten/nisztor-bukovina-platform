package com.bukovina.platform.accommodation.guesthouse.service;

import java.math.BigDecimal;
import java.util.List;

/** Published pricing data exposed by the guesthouse module to booking consumers. */
public record PricingSnapshot(
    String currency,
    List<Item> items,
    List<Adjustment> taxes,
    List<Adjustment> surcharges,
    List<Adjustment> discounts,
    String paymentNote) {

  public record Item(String id, String label, BigDecimal amount, String unit) {}

  public record Adjustment(String id, String label, BigDecimal percentage) {}
}
