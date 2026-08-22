package com.bukovina.platform.support.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bukovina.platform.accommodation.booking.model.BookingRequest;
import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import com.bukovina.platform.support.notification.adapter.booking.DatabaseBookingNotificationOutbox;
import com.bukovina.platform.support.notification.config.NotificationProperties;
import com.bukovina.platform.support.notification.dao.NotificationOutboxDao;
import com.bukovina.platform.support.notification.dao.NotificationReadDao;
import com.bukovina.platform.support.notification.model.NotificationOutbox;
import com.bukovina.platform.support.notification.model.NotificationType;
import com.bukovina.platform.support.notification.security.ManagementTokenCipher;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class DatabaseBookingDecisionOutboxTests {

  @Test
  void snapshotsTheGuestRecipientLanguageReplyToAndMessage() {
    NotificationProperties properties = mock(NotificationProperties.class);
    ManagementTokenCipher cipher = mock(ManagementTokenCipher.class);
    NotificationReadDao readDao = mock(NotificationReadDao.class);
    NotificationOutboxDao outboxDao = mock(NotificationOutboxDao.class);
    BookingRequest booking = mock(BookingRequest.class);
    UUID bookingId = UUID.randomUUID();
    UUID guesthouseId = UUID.randomUUID();
    when(properties.enabled()).thenReturn(true);
    when(booking.getId()).thenReturn(bookingId);
    when(booking.getGuesthouseId()).thenReturn(guesthouseId);
    when(booking.getContactEmail()).thenReturn("GUEST@EXAMPLE.COM");
    when(booking.getPreferredLanguage()).thenReturn("ro");
    when(readDao.findPublicReplyTo(guesthouseId)).thenReturn("nisztorpanzio@gmail.com");
    DatabaseBookingNotificationOutbox outbox =
        new DatabaseBookingNotificationOutbox(properties, cipher, readDao, outboxDao);

    outbox.enqueueBookingDecision(booking, BookingStatus.REJECTED, "Nu mai avem camere.");

    ArgumentCaptor<NotificationOutbox> job = ArgumentCaptor.forClass(NotificationOutbox.class);
    verify(outboxDao).save(job.capture());
    verify(outboxDao).flush();
    assertEquals(bookingId, job.getValue().getBookingRequestId());
    assertEquals(NotificationType.BOOKING_REJECTED_GUEST, job.getValue().getNotificationType());
    assertEquals("guest@example.com", job.getValue().getRecipient());
    assertEquals("nisztorpanzio@gmail.com", job.getValue().getReplyTo());
    assertEquals("ro", job.getValue().getLanguageCode());
    assertEquals("Nu mai avem camere.", job.getValue().getGuestMessage());
  }
}
