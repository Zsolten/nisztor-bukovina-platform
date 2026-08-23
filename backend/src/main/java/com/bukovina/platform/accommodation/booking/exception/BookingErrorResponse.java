package com.bukovina.platform.accommodation.booking.exception;

import com.bukovina.platform.accommodation.booking.dto.BookingQuoteResponse;
import java.util.List;

public record BookingErrorResponse(
    String code, List<BookingFieldErrorResponse> errors, BookingQuoteResponse currentQuote) {}
