package com.bukovina.platform.accommodation.guesthouse.dao;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdminPricingDao {

  private final JdbcClient jdbcClient;

  public AdminPricingDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  public Optional<PricingHeader> findActiveHeader(UUID guesthouseId) {
    return jdbcClient
        .sql(
            "SELECT id, currency FROM guesthouse_pricing "
                + "WHERE guesthouse_id = :guesthouseId AND active = TRUE")
        .param("guesthouseId", guesthouseId)
        .query(
            (resultSet, rowNumber) ->
                new PricingHeader(
                    resultSet.getObject("id", UUID.class), resultSet.getString("currency")))
        .optional();
  }

  public List<PriceItemRow> findItems(UUID pricingId) {
    return jdbcClient
        .sql(
            """
            SELECT item.code, translation.label, item.amount, item.unit
            FROM price_item item
            JOIN price_item_translation translation
              ON translation.price_item_id = item.id
             AND translation.language_code = 'hu'
            WHERE item.pricing_id = :pricingId AND item.active = TRUE
            ORDER BY item.display_order
            """)
        .param("pricingId", pricingId)
        .query(
            (resultSet, rowNumber) ->
                new PriceItemRow(
                    resultSet.getString("code"),
                    resultSet.getString("label"),
                    resultSet.getBigDecimal("amount"),
                    resultSet.getString("unit")))
        .list();
  }

  public List<PricingAdjustmentRow> findAdjustments(UUID pricingId, String kind) {
    return jdbcClient
        .sql(
            """
            SELECT adjustment.code, translation.label, adjustment.percentage
            FROM pricing_adjustment adjustment
            JOIN pricing_adjustment_translation translation
              ON translation.adjustment_id = adjustment.id
             AND translation.language_code = 'hu'
            WHERE adjustment.pricing_id = :pricingId
              AND adjustment.kind = :kind
              AND adjustment.active = TRUE
            ORDER BY adjustment.display_order
            """)
        .param("pricingId", pricingId)
        .param("kind", kind)
        .query(
            (resultSet, rowNumber) ->
                new PricingAdjustmentRow(
                    resultSet.getString("code"),
                    resultSet.getString("label"),
                    resultSet.getBigDecimal("percentage")))
        .list();
  }

  public void updateItemAmount(UUID pricingId, String code, BigDecimal amount) {
    jdbcClient
        .sql(
            "UPDATE price_item SET amount = :amount WHERE pricing_id = :pricingId AND code = :code")
        .param("pricingId", pricingId)
        .param("code", code)
        .param("amount", amount)
        .update();
  }

  public void updateAdjustmentPercentage(
      UUID pricingId, String kind, String code, BigDecimal percentage) {
    jdbcClient
        .sql(
            "UPDATE pricing_adjustment SET percentage = :percentage "
                + "WHERE pricing_id = :pricingId AND kind = :kind AND code = :code")
        .param("pricingId", pricingId)
        .param("kind", kind)
        .param("code", code)
        .param("percentage", percentage)
        .update();
  }

  public record PricingHeader(UUID id, String currency) {}

  public record PriceItemRow(String code, String label, BigDecimal amount, String unit) {}

  public record PricingAdjustmentRow(String code, String label, BigDecimal percentage) {}
}
