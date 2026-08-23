package com.bukovina.platform.support.notification.service;

import com.bukovina.platform.support.notification.config.NotificationProperties;
import com.bukovina.platform.support.notification.dao.NotificationOutboxDao;
import com.bukovina.platform.support.notification.dao.NotificationReadDao;
import com.bukovina.platform.support.notification.dao.NotificationReadDao.BookingView;
import com.bukovina.platform.support.notification.model.NotificationOutbox;
import com.bukovina.platform.support.notification.model.NotificationOutbox.EncryptedToken;
import com.bukovina.platform.support.notification.model.NotificationStatus;
import com.bukovina.platform.support.notification.port.EmailGateway;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailDeliveryException;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailMessage;
import com.bukovina.platform.support.notification.security.ManagementTokenCipher;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationDeliveryService {

  private static final String MAIL_SEND_FAILED = "MAIL_SEND_FAILED";
  private static final String NOTIFICATION_DATA_ERROR = "NOTIFICATION_DATA_ERROR";
  private static final String TOKEN_DECRYPTION_FAILED = "TOKEN_DECRYPTION_FAILED";

  private final NotificationOutboxDao outboxDao;
  private final NotificationReadDao readDao;
  private final ManagementTokenCipher tokenCipher;
  private final BookingNotificationEmailFactory emailFactory;
  private final EmailGateway emailGateway;
  private final NotificationProperties properties;

  public NotificationDeliveryService(
      NotificationOutboxDao outboxDao,
      NotificationReadDao readDao,
      ManagementTokenCipher tokenCipher,
      BookingNotificationEmailFactory emailFactory,
      EmailGateway emailGateway,
      NotificationProperties properties) {
    this.outboxDao = outboxDao;
    this.readDao = readDao;
    this.tokenCipher = tokenCipher;
    this.emailFactory = emailFactory;
    this.emailGateway = emailGateway;
    this.properties = properties;
  }

  @Transactional
  public void deliver(UUID jobId) {
    NotificationOutbox job = outboxDao.findById(jobId).orElse(null);
    if (job == null || job.getStatus() != NotificationStatus.PROCESSING) {
      return;
    }

    try {
      BookingView booking =
          readDao
              .findBooking(job.getBookingRequestId(), job.getLanguageCode())
              .orElseThrow(NotificationDataException::new);
      EmailMessage content = content(job, booking);
      emailGateway.send(job.getRecipient(), job.getReplyTo(), content);
      job.markDelivered(Instant.now());
    } catch (TokenDecryptionException exception) {
      markFailed(job, TOKEN_DECRYPTION_FAILED);
    } catch (EmailDeliveryException exception) {
      markFailed(job, MAIL_SEND_FAILED);
    } catch (RuntimeException exception) {
      markFailed(job, NOTIFICATION_DATA_ERROR);
    }
    outboxDao.flush();
  }

  private EmailMessage content(NotificationOutbox job, BookingView booking) {
    return switch (job.getNotificationType()) {
      case BOOKING_RECEIVED_ADMIN -> emailFactory.admin(booking);
      case BOOKING_CONFIRMED_GUEST, BOOKING_REJECTED_GUEST ->
          emailFactory.decision(
              booking,
              job.getNotificationType(),
              job.getLanguageCode(),
              job.getGuestMessage(),
              job.getReplyTo());
      case BOOKING_RECEIVED_GUEST -> receivedGuestContent(job, booking);
    };
  }

  private EmailMessage receivedGuestContent(NotificationOutbox job, BookingView booking) {
    EncryptedToken encryptedToken = job.getEncryptedManagementToken();
    if (encryptedToken == null) {
      throw new TokenDecryptionException();
    }
    try {
      String rawToken = tokenCipher.decrypt(encryptedToken, job.getBookingRequestId().toString());
      return emailFactory.guest(booking, job.getLanguageCode(), rawToken, job.getReplyTo());
    } catch (IllegalStateException exception) {
      throw new TokenDecryptionException();
    }
  }

  private void markFailed(NotificationOutbox job, String errorCode) {
    job.markFailed(
        Instant.now(), properties.maxAttempts(), properties.retryInitialDelaySeconds(), errorCode);
  }

  private static final class NotificationDataException extends RuntimeException {}

  private static final class TokenDecryptionException extends RuntimeException {}
}
