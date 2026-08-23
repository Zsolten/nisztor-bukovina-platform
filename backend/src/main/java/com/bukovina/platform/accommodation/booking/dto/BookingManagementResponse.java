package com.bukovina.platform.accommodation.booking.dto;

import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record BookingManagementResponse(
    String reference,
    BookingStatus status,
    Guesthouse guesthouse,
    Stay stay,
    Guests guests,
    Services services,
    List<Room> rooms,
    Price price,
    boolean cancellationAllowed) {

  public record Guesthouse(String name, List<Contact> contacts) {}

  public record Contact(String type, String value, String label, boolean preferred) {}

  public record Stay(LocalDate checkInDate, LocalDate checkOutDate, long nights) {}

  public record Guests(int adults, int childrenAge3to10, int childrenAge0to3) {}

  public record Services(int breakfastParticipants, int dinnerParticipants) {}

  public record Room(String name, int quantity) {}

  public record Price(
      BigDecimal accommodationTotal,
      BigDecimal breakfastTotal,
      BigDecimal dinnerTotal,
      BigDecimal totalPayable,
      String currency) {}
}
