package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dao.AdminPricingDao;
import com.bukovina.platform.accommodation.guesthouse.dao.AdminPricingDao.PricingHeader;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminGuesthousePricingResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminGuesthousePricingUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminPriceItemResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminPriceItemUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminPricingAdjustmentResponse;
import com.bukovina.platform.accommodation.guesthouse.dto.AdminPricingAdjustmentUpdateRequest;
import com.bukovina.platform.accommodation.guesthouse.exception.AdminPricingException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminGuesthousePricingService {

  private final AdminPricingDao dao;
  private final GuesthouseExistenceQuery guesthouseExistenceQuery;

  public AdminGuesthousePricingService(
      AdminPricingDao dao, GuesthouseExistenceQuery guesthouseExistenceQuery) {
    this.dao = dao;
    this.guesthouseExistenceQuery = guesthouseExistenceQuery;
  }

  @Transactional(readOnly = true)
  public AdminGuesthousePricingResponse find(UUID guesthouseId) {
    ensureGuesthouseExists(guesthouseId);
    PricingHeader header = findHeader(guesthouseId);
    return response(guesthouseId, header);
  }

  @Transactional
  public AdminGuesthousePricingResponse update(
      UUID guesthouseId, AdminGuesthousePricingUpdateRequest request) {
    ensureGuesthouseExists(guesthouseId);
    PricingHeader header = findHeader(guesthouseId);
    validateRequest(header.id(), request);

    for (AdminPriceItemUpdateRequest item : request.items()) {
      dao.updateItemAmount(header.id(), item.code().trim(), item.amount());
    }
    updateAdjustments(header.id(), "SURCHARGE", request.surcharges());
    updateAdjustments(header.id(), "DISCOUNT", request.discounts());
    return response(guesthouseId, header);
  }

  private void updateAdjustments(
      UUID pricingId, String kind, List<AdminPricingAdjustmentUpdateRequest> adjustments) {
    for (AdminPricingAdjustmentUpdateRequest adjustment : adjustments) {
      dao.updateAdjustmentPercentage(
          pricingId, kind, adjustment.code().trim(), adjustment.percentage());
    }
  }

  private AdminGuesthousePricingResponse response(UUID guesthouseId, PricingHeader header) {
    return new AdminGuesthousePricingResponse(
        guesthouseId,
        header.currency(),
        findItems(header.id()),
        findAdjustments(header.id(), "SURCHARGE"),
        findAdjustments(header.id(), "DISCOUNT"));
  }

  private PricingHeader findHeader(UUID guesthouseId) {
    return dao.findActiveHeader(guesthouseId)
        .orElseThrow(() -> new AdminPricingException("ADMIN_PRICING_NOT_FOUND"));
  }

  private List<AdminPriceItemResponse> findItems(UUID pricingId) {
    return dao.findItems(pricingId).stream()
        .map(
            item ->
                new AdminPriceItemResponse(item.code(), item.label(), item.amount(), item.unit()))
        .toList();
  }

  private List<AdminPricingAdjustmentResponse> findAdjustments(UUID pricingId, String kind) {
    return dao.findAdjustments(pricingId, kind).stream()
        .map(
            adjustment ->
                new AdminPricingAdjustmentResponse(
                    adjustment.code(), adjustment.label(), adjustment.percentage()))
        .toList();
  }

  private void validateRequest(UUID pricingId, AdminGuesthousePricingUpdateRequest request) {
    validateCodes(
        request.items(),
        findItems(pricingId).stream().map(AdminPriceItemResponse::code).collect(Collectors.toSet()),
        AdminPriceItemUpdateRequest::code,
        "items");
    validateCodes(
        request.surcharges(),
        findAdjustments(pricingId, "SURCHARGE").stream()
            .map(AdminPricingAdjustmentResponse::code)
            .collect(Collectors.toSet()),
        AdminPricingAdjustmentUpdateRequest::code,
        "surcharges");
    validateCodes(
        request.discounts(),
        findAdjustments(pricingId, "DISCOUNT").stream()
            .map(AdminPricingAdjustmentResponse::code)
            .collect(Collectors.toSet()),
        AdminPricingAdjustmentUpdateRequest::code,
        "discounts");
  }

  private <T> void validateCodes(
      List<T> supplied, Set<String> expected, Function<T, String> code, String field) {
    Map<String, T> byCode =
        supplied.stream()
            .collect(
                Collectors.toMap(
                    item -> code.apply(item).trim(), Function.identity(), (a, b) -> a));
    if (byCode.size() != supplied.size() || !byCode.keySet().equals(expected)) {
      throw new AdminPricingException("ADMIN_PRICING_VALIDATION_FAILED", field, "INVALID_SET");
    }
  }

  private void ensureGuesthouseExists(UUID guesthouseId) {
    if (!guesthouseExistenceQuery.exists(guesthouseId)) {
      throw new AdminPricingException("ADMIN_PRICING_GUESTHOUSE_NOT_FOUND");
    }
  }
}
