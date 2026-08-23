package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dao.PricingQueryDao;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PricingQueryService implements PricingQuery {

  private final PricingQueryDao queryDao;

  public PricingQueryService(PricingQueryDao queryDao) {
    this.queryDao = queryDao;
  }

  @Override
  public PricingSnapshot findPublished(UUID guesthouseId, String language) {
    var pricing = queryDao.findPublished(guesthouseId, language);
    return new PricingSnapshot(
        pricing.currency(),
        pricing.items().stream()
            .map(
                item ->
                    new PricingSnapshot.Item(item.id(), item.label(), item.amount(), item.unit()))
            .toList(),
        pricing.taxes().stream().map(this::toAdjustment).toList(),
        pricing.surcharges().stream().map(this::toAdjustment).toList(),
        pricing.discounts().stream().map(this::toAdjustment).toList(),
        pricing.paymentNote());
  }

  private PricingSnapshot.Adjustment toAdjustment(PricingQueryDao.PricingAdjustmentRow adjustment) {
    return new PricingSnapshot.Adjustment(
        adjustment.id(), adjustment.label(), adjustment.percentage());
  }
}
