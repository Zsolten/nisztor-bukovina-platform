package com.bukovina.platform.support.notification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bukovina.platform.support.notification.config.NotificationProperties;
import com.bukovina.platform.support.notification.dao.NotificationOutboxDao;
import com.bukovina.platform.support.notification.dao.NotificationReadDao;
import com.bukovina.platform.support.notification.dao.NotificationReadDao.BookingView;
import com.bukovina.platform.support.notification.dao.NotificationReadDao.RoomView;
import com.bukovina.platform.support.notification.model.NotificationOutbox;
import com.bukovina.platform.support.notification.model.NotificationStatus;
import com.bukovina.platform.support.notification.port.EmailGateway;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailDeliveryException;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailMessage;
import com.bukovina.platform.support.notification.security.ManagementTokenCipher;
import com.bukovina.platform.support.notification.service.BookingNotificationEmailFactory;
import com.bukovina.platform.support.notification.service.NotificationDeliveryService;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class NotificationDeliveryServiceTests {

  private static final String KEY = "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=";

  @Test
  void decryptsTheGuestLinkOnlyForDeliveryAndClearsTheCiphertextAfterSuccess() throws Exception {
    NotificationProperties properties = properties(5);
    ManagementTokenCipher cipher = new ManagementTokenCipher(properties);
    UUID bookingId = UUID.randomUUID();
    NotificationOutbox job =
        NotificationOutbox.guest(
            bookingId,
            "guest@example.com",
            "guesthouse@example.com",
            "hu",
            cipher.encrypt("raw-management-token", bookingId.toString()),
            Instant.now());
    job.markProcessing(Instant.now());
    NotificationOutboxDao outboxDao = mock(NotificationOutboxDao.class);
    NotificationReadDao readDao = mock(NotificationReadDao.class);
    EmailGateway emailGateway = mock(EmailGateway.class);
    when(outboxDao.findById(job.getId())).thenReturn(Optional.of(job));
    when(readDao.findBooking(bookingId, "hu")).thenReturn(Optional.of(booking(bookingId)));
    NotificationDeliveryService service =
        new NotificationDeliveryService(
            outboxDao,
            readDao,
            cipher,
            new BookingNotificationEmailFactory(properties),
            emailGateway,
            properties);

    service.deliver(job.getId());

    ArgumentCaptor<EmailMessage> content = ArgumentCaptor.forClass(EmailMessage.class);
    verify(emailGateway)
        .send(eq("guest@example.com"), eq("guesthouse@example.com"), content.capture());
    assertTrue(
        content.getValue().htmlBody().contains("/hu/booking-management/raw-management-token"));
    assertEquals(NotificationStatus.DELIVERED, job.getStatus());
    assertNull(job.getEncryptedManagementToken());
  }

  @Test
  void schedulesABoundedRetryWhenSmtpDeliveryFails() throws Exception {
    NotificationProperties properties = properties(2);
    UUID bookingId = UUID.randomUUID();
    NotificationOutbox job =
        NotificationOutbox.admin(bookingId, "admin@example.com", Instant.now());
    job.markProcessing(Instant.now());
    NotificationOutboxDao outboxDao = mock(NotificationOutboxDao.class);
    NotificationReadDao readDao = mock(NotificationReadDao.class);
    EmailGateway emailGateway = mock(EmailGateway.class);
    when(outboxDao.findById(job.getId())).thenReturn(Optional.of(job));
    when(readDao.findBooking(bookingId, "hu")).thenReturn(Optional.of(booking(bookingId)));
    doThrow(new EmailDeliveryException("SMTP unavailable", new RuntimeException()))
        .when(emailGateway)
        .send(any(), any(), any());
    NotificationDeliveryService service =
        new NotificationDeliveryService(
            outboxDao,
            readDao,
            new ManagementTokenCipher(properties),
            new BookingNotificationEmailFactory(properties),
            emailGateway,
            properties);

    service.deliver(job.getId());

    assertEquals(NotificationStatus.RETRY, job.getStatus());
    assertEquals(1, job.getAttemptCount());
    assertEquals("MAIL_SEND_FAILED", job.getLastErrorCode());
    verify(outboxDao).flush();
  }

  private NotificationProperties properties(int maxAttempts) {
    return new NotificationProperties(
        true,
        maxAttempts,
        60,
        Duration.ofSeconds(10),
        KEY,
        "https://example.com",
        "https://example.com",
        "sender@example.com",
        "Sender");
  }

  private BookingView booking(UUID bookingId) {
    return new BookingView(
        bookingId,
        "NB-1234567890ABCDEF",
        "Bukovina Panzió",
        "Teszt Vendég",
        LocalDate.of(2026, 9, 1),
        LocalDate.of(2026, 9, 3),
        2,
        2,
        0,
        0,
        2,
        0,
        new BigDecimal("520.00"),
        BigDecimal.ZERO,
        new BigDecimal("180.00"),
        BigDecimal.ZERO,
        new BigDecimal("700.00"),
        "RON",
        List.of(new RoomView("Kétágyas szoba", 1)));
  }
}
