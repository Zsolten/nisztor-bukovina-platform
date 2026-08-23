package com.bukovina.platform.accommodation.booking.dto;

import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AdminBookingSummaryResponse(
    UUID id,
    String publicReference,
    UUID guesthouseId,
    String guesthouseName,
    BookingStatus status,
    LocalDate checkInDate,
    LocalDate checkOutDate,
    long nights,
    int totalGuests,
    String contactName,
    BigDecimal totalPayable,
    String currency,
    Instant createdAt) {}
