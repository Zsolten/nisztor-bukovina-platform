package com.bukovina.platform.support.notification.adapter.booking;

import com.bukovina.platform.accommodation.booking.model.BookingRequest;
import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import com.bukovina.platform.accommodation.booking.service.BookingNotificationOutbox;
import com.bukovina.platform.support.notification.config.NotificationProperties;
import com.bukovina.platform.support.notification.dao.NotificationOutboxDao;
import com.bukovina.platform.support.notification.dao.NotificationReadDao;
import com.bukovina.platform.support.notification.model.NotificationOutbox;
import com.bukovina.platform.support.notification.model.NotificationOutbox.EncryptedToken;
import com.bukovina.platform.support.notification.model.NotificationType;
import com.bukovina.platform.support.notification.security.ManagementTokenCipher;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class DatabaseBookingNotificationOutbox implements BookingNotificationOutbox {

  private final NotificationProperties properties;
  private final ManagementTokenCipher tokenCipher;
  private final NotificationReadDao readDao;
  private final NotificationOutboxDao outboxDao;

  public DatabaseBookingNotificationOutbox(
      NotificationProperties properties,
      ManagementTokenCipher tokenCipher,
      NotificationReadDao readDao,
      NotificationOutboxDao outboxDao) {
    this.properties = properties;
    this.tokenCipher = tokenCipher;
    this.readDao = readDao;
    this.outboxDao = outboxDao;
  }

  @Override
  public void enqueueBookingReceived(BookingRequest booking, String rawManagementToken) {
    if (!properties.enabled()) {
      return;
    }
    Instant now = Instant.now();
    String context = booking.getId().toString();
    EncryptedToken encryptedToken = tokenCipher.encrypt(rawManagementToken, context);
    List<NotificationOutbox> jobs = new ArrayList<>();
    jobs.add(
        NotificationOutbox.guest(
            booking.getId(),
            normalizeEmail(booking.getContactEmail()),
            readDao.findPublicReplyTo(booking.getGuesthouseId()),
            booking.getPreferredLanguage(),
            encryptedToken,
            now));
    readDao
        .findActiveRecipients(booking.getGuesthouseId())
        .forEach(recipient -> jobs.add(NotificationOutbox.admin(booking.getId(), recipient, now)));
    outboxDao.saveAll(jobs);
    outboxDao.flush();
  }

  @Override
  public void enqueueBookingDecision(
      BookingRequest booking, BookingStatus decision, String guestMessage) {
    if (!properties.enabled()) {
      return;
    }
    NotificationType type =
        switch (decision) {
          case CONFIRMED -> NotificationType.BOOKING_CONFIRMED_GUEST;
          case REJECTED -> NotificationType.BOOKING_REJECTED_GUEST;
          default -> throw new IllegalArgumentException("Unsupported booking decision");
        };
    outboxDao.save(
        NotificationOutbox.guestDecision(
            booking.getId(),
            type,
            normalizeEmail(booking.getContactEmail()),
            readDao.findPublicReplyTo(booking.getGuesthouseId()),
            booking.getPreferredLanguage(),
            guestMessage,
            Instant.now()));
    outboxDao.flush();
  }

  private String normalizeEmail(String email) {
    return email.strip().toLowerCase(Locale.ROOT);
  }
}
