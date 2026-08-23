package com.bukovina.platform.accommodation.booking.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bukovina.platform.accommodation.booking.dto.BookingQuoteResponse;
import com.bukovina.platform.accommodation.guesthouse.service.PricingQuery;
import com.bukovina.platform.accommodation.guesthouse.service.PricingSnapshot;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookingPriceCalculatorTests {

  private static final UUID GUESTHOUSE_ID = UUID.randomUUID();
  private final BookingPriceCalculator calculator = new BookingPriceCalculator(pricing());

  @Test
  void calculatesTotalFromAccommodationAndSelectedMealsOnly() {
    BookingQuoteResponse quote = calculator.calculate(booking(7, 0, 7, 7), "hu");

    assertEquals(new BigDecimal("2730.00"), quote.priceBreakdown().accommodationTotal());
    assertEquals(new BigDecimal("945.00"), quote.priceBreakdown().breakfastTotal());
    assertEquals(new BigDecimal("1575.00"), quote.priceBreakdown().dinnerTotal());
    assertEquals(new BigDecimal("5250.00"), quote.priceBreakdown().totalPayable());
  }

  @Test
  void chargesSingleRoomsAsRoomsRatherThanAsASurcharge() {
    BookingQuoteResponse quote = calculator.calculate(booking(5, 1, 0, 0), "hu");

    assertEquals(new BigDecimal("2160.00"), quote.priceBreakdown().accommodationTotal());
    assertEquals(new BigDecimal("0.00"), quote.priceBreakdown().singleRoomSurcharge());
    assertEquals(new BigDecimal("2160.00"), quote.priceBreakdown().totalPayable());
    assertEquals("single_room", quote.lines().get(1).code());
    assertEquals(new BigDecimal("200.00"), quote.lines().get(1).unitAmount());
  }

  @Test
  void chargesMealsOnlyForTheSelectedParticipantCount() {
    BookingQuoteResponse quote = calculator.calculate(booking(5, 0, 2, 3), "hu");

    assertEquals(new BigDecimal("270.00"), quote.priceBreakdown().breakfastTotal());
    assertEquals(new BigDecimal("675.00"), quote.priceBreakdown().dinnerTotal());
  }

  @Test
  void appliesTheConfiguredDiscountForChildrenAndMakesUnderThreesFreeForAccommodation() {
    BookingQuoteResponse quote = calculator.calculate(booking(2, 1, 1, 0, 0, 0), "hu");

    assertEquals(new BigDecimal("1072.50"), quote.priceBreakdown().accommodationTotal());
    assertEquals(new BigDecimal("780.00"), quote.priceBreakdown().adultAccommodationTotal());
    assertEquals(new BigDecimal("292.50"), quote.priceBreakdown().childAccommodationTotal());
    assertEquals(new BigDecimal("1072.50"), quote.priceBreakdown().totalPayable());
    assertEquals("children_under_10_accommodation", quote.lines().get(1).code());
    assertEquals(new BigDecimal("97.50"), quote.lines().get(1).unitAmount());
    assertEquals("children_under_3_accommodation", quote.lines().get(2).code());
    assertEquals(new BigDecimal("0.00"), quote.lines().get(2).lineTotal());
  }

  private ValidatedBooking booking(
      int guests, int singleRooms, int breakfastParticipants, int dinnerParticipants) {
    return booking(guests, 0, 0, singleRooms, breakfastParticipants, dinnerParticipants);
  }

  private ValidatedBooking booking(
      int adults,
      int childrenAge3to10,
      int childrenAge0to3,
      int singleRooms,
      int breakfastParticipants,
      int dinnerParticipants) {
    int guests = adults + childrenAge3to10 + childrenAge0to3;
    return new ValidatedBooking(
        GUESTHOUSE_ID,
        LocalDate.of(2030, 1, 10),
        LocalDate.of(2030, 1, 13),
        3,
        adults,
        childrenAge3to10,
        childrenAge0to3,
        guests,
        breakfastParticipants,
        dinnerParticipants,
        3,
        guests,
        singleRooms,
        List.of());
  }

  private PricingQuery pricing() {
    return (guesthouseId, language) ->
        new PricingSnapshot(
            "RON",
            List.of(
                new PricingSnapshot.Item(
                    "accommodation", "Accommodation", new BigDecimal("130"), "person_night"),
                new PricingSnapshot.Item(
                    "single_room", "Single", new BigDecimal("200"), "room_night"),
                new PricingSnapshot.Item("breakfast", "Breakfast", new BigDecimal("45"), "person"),
                new PricingSnapshot.Item("dinner", "Dinner", new BigDecimal("75"), "person")),
            List.of(new PricingSnapshot.Adjustment("city_tax", "City tax", new BigDecimal("99"))),
            List.of(),
            List.of(
                new PricingSnapshot.Adjustment(
                    "children_under_10", "Children under ten", new BigDecimal("25"))),
            "Payment on arrival");
  }
}
