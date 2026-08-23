package com.bukovina.platform.support.notification.adapter.smtp;

import com.bukovina.platform.support.notification.config.NotificationProperties;
import com.bukovina.platform.support.notification.port.EmailGateway;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailDeliveryException;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailMessage;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

@Component
public class SmtpEmailGateway implements EmailGateway {

  private final JavaMailSender mailSender;
  private final NotificationProperties properties;

  public SmtpEmailGateway(JavaMailSender mailSender, NotificationProperties properties) {
    this.mailSender = mailSender;
    this.properties = properties;
  }

  @Override
  public void send(String recipient, String replyTo, EmailMessage content) {
    try {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper =
          new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
      helper.setFrom(
          required(properties.fromAddress(), "MAIL_FROM_ADDRESS"),
          required(properties.fromName(), "MAIL_FROM_NAME"));
      helper.setTo(recipient);
      if (replyTo != null) {
        helper.setReplyTo(replyTo);
      }
      helper.setSubject(content.subject());
      helper.setText(content.plainTextBody(), content.htmlBody());
      mailSender.send(message);
    } catch (MessagingException
        | UnsupportedEncodingException
        | org.springframework.mail.MailException exception) {
      throw new EmailDeliveryException("SMTP delivery failed", exception);
    }
  }

  private String required(String value, String name) {
    if (value == null || value.isBlank()) {
      throw new IllegalStateException(name + " is not configured");
    }
    return value.strip();
  }
}
