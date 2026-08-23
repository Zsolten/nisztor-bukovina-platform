package com.bukovina.platform.support.notification.port;

public interface EmailGateway {

  void send(String recipient, String replyTo, EmailMessage message);

  record EmailMessage(String subject, String plainTextBody, String htmlBody) {}

  final class EmailDeliveryException extends RuntimeException {

    public EmailDeliveryException(String message, Throwable cause) {
      super(message, cause);
    }
  }
}
