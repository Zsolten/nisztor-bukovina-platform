package com.bukovina.platform.accommodation.booking.dto;

import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AdminBookingDetailResponse(
    UUID id,
    String publicReference,
    Guesthouse guesthouse,
    Stay stay,
    Contact contact,
    Services services,
    List<RoomSelection> rooms,
    PriceSnapshot priceSnapshot,
    BookingStatus status,
    List<StatusHistory> statusHistory,
    String guestNote,
    String internalNote,
    Instant createdAt,
    Instant updatedAt) {

  public record Guesthouse(UUID id, String name) {}

  public record Stay(
      LocalDate checkInDate,
      LocalDate checkOutDate,
      long nights,
      int adults,
      int childrenAge3to10,
      int childrenAge0to3) {}

  public record Contact(String name, String email, String phone, String preferredLanguage) {}

  public record Services(int breakfastParticipants, int dinnerParticipants) {}

  public record RoomSelection(UUID roomTypeId, String roomTypeName, int quantity) {}

  public record PriceSnapshot(
      BigDecimal accommodationTotal,
      BigDecimal adultAccommodationTotal,
      BigDecimal childAccommodationTotal,
      BigDecimal singleRoomSurcharge,
      BigDecimal breakfastTotal,
      BigDecimal dinnerTotal,
      BigDecimal totalPayable,
      String currency) {}

  public record StatusHistory(BookingStatus status, Instant changedAt, String changedBy) {}
}
