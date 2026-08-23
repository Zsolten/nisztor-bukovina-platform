package com.bukovina.platform.accommodation.booking.service;

import com.bukovina.platform.accommodation.booking.dao.AdminBookingQueryDao.AdminBookingDetailRow;
import com.bukovina.platform.accommodation.booking.dao.AdminBookingQueryDao.AdminBookingSummaryRow;
import com.bukovina.platform.accommodation.booking.dao.BookingManagementQueryDao.BookingManagementRow;
import com.bukovina.platform.accommodation.booking.dto.AdminBookingDetailResponse;
import com.bukovina.platform.accommodation.booking.dto.AdminBookingSummaryResponse;
import com.bukovina.platform.accommodation.booking.dto.BookingManagementResponse;
import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import java.time.temporal.ChronoUnit;

final class BookingQueryResponseMapper {

  private BookingQueryResponseMapper() {}

  static AdminBookingSummaryResponse toAdminSummary(AdminBookingSummaryRow booking) {
    return new AdminBookingSummaryResponse(
        booking.id(),
        booking.publicReference(),
        booking.guesthouseId(),
        booking.guesthouseName(),
        booking.status(),
        booking.checkInDate(),
        booking.checkOutDate(),
        ChronoUnit.DAYS.between(booking.checkInDate(), booking.checkOutDate()),
        booking.adults() + booking.childrenAge3to10() + booking.childrenAge0to3(),
        booking.contactName(),
        booking.totalPayable(),
        booking.currency(),
        booking.createdAt());
  }

  static AdminBookingDetailResponse toAdminDetail(AdminBookingDetailRow booking) {
    return new AdminBookingDetailResponse(
        booking.id(),
        booking.publicReference(),
        new AdminBookingDetailResponse.Guesthouse(booking.guesthouseId(), booking.guesthouseName()),
        new AdminBookingDetailResponse.Stay(
            booking.checkInDate(),
            booking.checkOutDate(),
            ChronoUnit.DAYS.between(booking.checkInDate(), booking.checkOutDate()),
            booking.adults(),
            booking.childrenAge3to10(),
            booking.childrenAge0to3()),
        new AdminBookingDetailResponse.Contact(
            booking.contactName(),
            booking.contactEmail(),
            booking.contactPhone(),
            booking.preferredLanguage()),
        new AdminBookingDetailResponse.Services(
            booking.breakfastParticipants(), booking.dinnerParticipants()),
        booking.rooms().stream()
            .map(
                room ->
                    new AdminBookingDetailResponse.RoomSelection(
                        room.roomTypeId(), room.roomTypeName(), room.quantity()))
            .toList(),
        new AdminBookingDetailResponse.PriceSnapshot(
            booking.accommodationTotal(),
            booking.adultAccommodationTotal(),
            booking.childAccommodationTotal(),
            booking.singleRoomSurcharge(),
            booking.breakfastTotal(),
            booking.dinnerTotal(),
            booking.totalPayable(),
            booking.currency()),
        booking.status(),
        booking.statusHistory().stream()
            .map(
                history ->
                    new AdminBookingDetailResponse.StatusHistory(
                        history.status(), history.changedAt(), history.changedBy()))
            .toList(),
        booking.guestNote(),
        booking.internalNote(),
        booking.createdAt(),
        booking.updatedAt());
  }

  static BookingManagementResponse toManagement(
      BookingManagementRow booking, BookingStatus status) {
    return new BookingManagementResponse(
        booking.publicReference(),
        status,
        new BookingManagementResponse.Guesthouse(
            booking.guesthouseName(),
            booking.contacts().stream()
                .map(
                    contact ->
                        new BookingManagementResponse.Contact(
                            contact.type(), contact.value(), contact.label(), contact.preferred()))
                .toList()),
        new BookingManagementResponse.Stay(
            booking.checkInDate(),
            booking.checkOutDate(),
            ChronoUnit.DAYS.between(booking.checkInDate(), booking.checkOutDate())),
        new BookingManagementResponse.Guests(
            booking.adults(), booking.childrenAge3to10(), booking.childrenAge0to3()),
        new BookingManagementResponse.Services(
            booking.breakfastParticipants(), booking.dinnerParticipants()),
        booking.rooms().stream()
            .map(room -> new BookingManagementResponse.Room(room.name(), room.quantity()))
            .toList(),
        new BookingManagementResponse.Price(
            booking.accommodationTotal(),
            booking.breakfastTotal(),
            booking.dinnerTotal(),
            booking.totalPayable(),
            booking.currency()),
        status == BookingStatus.RECEIVED || status == BookingStatus.UNDER_REVIEW);
  }
}
