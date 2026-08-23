package com.bukovina.platform.accommodation.guesthouse.service;

import java.util.UUID;

public interface PricingQuery {

  PricingSnapshot findPublished(UUID guesthouseId, String language);
}
