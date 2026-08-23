package com.bukovina.platform.accommodation.catalog.service;

import com.bukovina.platform.accommodation.amenity.service.AmenityQuery;
import com.bukovina.platform.accommodation.amenity.service.AmenityView;
import com.bukovina.platform.accommodation.catalog.dto.AmenityResponse;
import com.bukovina.platform.accommodation.catalog.dto.GuesthouseDetailResponse;
import com.bukovina.platform.accommodation.catalog.dto.GuesthousePricingResponse;
import com.bukovina.platform.accommodation.catalog.dto.GuesthouseSummaryResponse;
import com.bukovina.platform.accommodation.catalog.dto.PriceItemResponse;
import com.bukovina.platform.accommodation.catalog.dto.PricingAdjustmentResponse;
import com.bukovina.platform.accommodation.catalog.dto.RoomTypeResponse;
import com.bukovina.platform.accommodation.guesthouse.service.PublishedGuesthouseQuery;
import com.bukovina.platform.accommodation.guesthouse.service.PublishedGuesthouseQuery.Detail;
import com.bukovina.platform.accommodation.pricing.service.PricingQuery;
import com.bukovina.platform.accommodation.pricing.service.PricingView;
import com.bukovina.platform.accommodation.roomtype.service.RoomTypeQuery;
import com.bukovina.platform.accommodation.roomtype.service.RoomTypeView;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AccommodationCatalogService {

  private final PublishedGuesthouseQuery guesthouseQuery;
  private final RoomTypeQuery roomTypeQuery;
  private final AmenityQuery amenityQuery;
  private final PricingQuery pricingQuery;

  public AccommodationCatalogService(
      PublishedGuesthouseQuery guesthouseQuery,
      RoomTypeQuery roomTypeQuery,
      AmenityQuery amenityQuery,
      PricingQuery pricingQuery) {
    this.guesthouseQuery = guesthouseQuery;
    this.roomTypeQuery = roomTypeQuery;
    this.amenityQuery = amenityQuery;
    this.pricingQuery = pricingQuery;
  }

  public List<GuesthouseSummaryResponse> listActive(String language) {
    return guesthouseQuery.listActive(language).stream()
        .map(
            guesthouse ->
                new GuesthouseSummaryResponse(
                    guesthouse.id(),
                    guesthouse.slug(),
                    guesthouse.name(),
                    guesthouse.shortDescription(),
                    guesthouse.roomCount(),
                    guesthouse.coverImage()))
        .toList();
  }

  public GuesthouseDetailResponse getActive(String slug, String language) {
    Detail guesthouse = guesthouseQuery.getActive(slug, language);
    return new GuesthouseDetailResponse(
        guesthouse.id(),
        guesthouse.slug(),
        guesthouse.name(),
        guesthouse.shortDescription(),
        guesthouse.roomCount(),
        guesthouse.coverImage(),
        guesthouse.description(),
        guesthouse.roomDescription(),
        guesthouse.pageText(),
        guesthouse.images(),
        guesthouse.history(),
        guesthouse.contacts(),
        guesthouse.address(),
        roomTypeQuery.findPublished(guesthouse.id(), language).stream()
            .map(this::toRoomType)
            .toList(),
        amenityQuery.findPublished(guesthouse.id(), language).stream()
            .map(this::toAmenity)
            .toList(),
        toPricing(pricingQuery.findPublished(guesthouse.id(), language)));
  }

  private RoomTypeResponse toRoomType(RoomTypeView roomType) {
    return new RoomTypeResponse(
        roomType.id(),
        roomType.name(),
        roomType.shortDescription(),
        roomType.quantity(),
        roomType.standardOccupancy(),
        roomType.features());
  }

  private AmenityResponse toAmenity(AmenityView amenity) {
    return new AmenityResponse(
        amenity.id(),
        amenity.name(),
        amenity.description(),
        amenity.detailedDescription(),
        amenity.category(),
        amenity.pricingType(),
        amenity.displayOrder());
  }

  private GuesthousePricingResponse toPricing(PricingView pricing) {
    return new GuesthousePricingResponse(
        pricing.currency(),
        pricing.items().stream()
            .map(item -> new PriceItemResponse(item.id(), item.label(), item.amount(), item.unit()))
            .toList(),
        pricing.taxes().stream().map(this::toAdjustment).toList(),
        pricing.surcharges().stream().map(this::toAdjustment).toList(),
        pricing.discounts().stream().map(this::toAdjustment).toList(),
        pricing.paymentNote());
  }

  private PricingAdjustmentResponse toAdjustment(PricingView.Adjustment adjustment) {
    return new PricingAdjustmentResponse(
        adjustment.id(), adjustment.label(), adjustment.percentage());
  }
}
