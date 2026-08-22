package com.bukovina.platform.support.notification;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bukovina.platform.support.notification.config.NotificationProperties;
import com.bukovina.platform.support.notification.dao.NotificationReadDao.BookingView;
import com.bukovina.platform.support.notification.dao.NotificationReadDao.RoomView;
import com.bukovina.platform.support.notification.model.NotificationType;
import com.bukovina.platform.support.notification.port.EmailGateway.EmailMessage;
import com.bukovina.platform.support.notification.service.BookingNotificationEmailFactory;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class BookingNotificationEmailFactoryTests {

  private final BookingNotificationEmailFactory factory =
      new BookingNotificationEmailFactory(properties());

  @Test
  void createsResponsiveGuestTemplateAndOmitsZeroValueRows() {
    EmailMessage content = factory.guest(booking(), "hu", "raw-token", "nisztorpanzio@gmail.com");

    assertTrue(content.plainTextBody().contains("Foglalás kezelése"));
    assertTrue(content.htmlBody().contains("class=\"action-button\""));
    assertTrue(
        content
            .htmlBody()
            .contains("href=\"https://example.com/hu/booking-management/raw-token\""));
    assertTrue(content.htmlBody().contains("nisztorpanzio@gmail.com"));
    assertTrue(content.plainTextBody().contains("Kedves Teszt Vendég!"));
    assertTrue(content.htmlBody().contains("@media only screen and (max-width:620px)"));
    assertTrue(
        content
            .htmlBody()
            .contains(
                ".summary-cell { box-sizing: border-box !important; display: table-cell !important;"));
    assertTrue(content.htmlBody().contains(".summary-label { width: 42% !important;"));
    assertTrue(content.htmlBody().contains(".summary-value { width: 58% !important;"));
    assertTrue(content.htmlBody().contains("700 RON"));
    assertTrue(content.plainTextBody().contains("Időszak: 2026.09.01 – 2026.09.03"));
    assertFalse(content.plainTextBody().contains("szeptember"));
    assertTrue(
        content
            .plainTextBody()
            .contains("Szobák: 1 × <script>szoba</script>\n2 × Háromágyas szoba"));
    assertTrue(content.htmlBody().contains("&lt;script&gt;szoba&lt;/script&gt;"));
    assertTrue(content.htmlBody().contains("<br>"));
    assertFalse(content.htmlBody().contains("Gyermekek (3–10 év)"));
    assertFalse(content.htmlBody().contains("Gyermekek (0–3 év)"));
    assertFalse(content.htmlBody().contains("Vacsora résztvevők"));
    assertFalse(content.htmlBody().contains("Egyágyas felár"));
    assertFalse(content.htmlBody().contains("Vacsora</td>"));
    assertFalse(content.htmlBody().contains("<script>"));
    assertTrue(content.htmlBody().contains("&lt;script&gt;szoba&lt;/script&gt;"));
  }

  @Test
  void createsMatchingAdminTemplateWithProtectedDetailButton() {
    EmailMessage content = factory.admin(booking());

    assertTrue(content.plainTextBody().contains("Foglalás kezelése"));
    assertTrue(content.htmlBody().contains("class=\"action-button\""));
    assertTrue(
        content
            .htmlBody()
            .contains("href=\"https://example.com/admin/bookings/" + booking().id() + "\""));
    assertFalse(content.plainTextBody().contains("Egyágyas felár:"));
    assertFalse(content.plainTextBody().contains("Vacsora:"));
  }

  @Test
  void createsLocalizedDecisionTemplatesWithTheOptionalGuestMessage() {
    EmailMessage confirmed =
        factory.decision(
            booking(),
            NotificationType.BOOKING_CONFIRMED_GUEST,
            "hu",
            "A szobát előkészítjük.",
            "nisztorpanzio@gmail.com");
    EmailMessage rejected =
        factory.decision(
            booking(),
            NotificationType.BOOKING_REJECTED_GUEST,
            "en",
            null,
            "nisztorpanzio@gmail.com");
    EmailMessage romanianConfirmed =
        factory.decision(
            booking(),
            NotificationType.BOOKING_CONFIRMED_GUEST,
            "ro",
            null,
            "nisztorpanzio@gmail.com");

    assertTrue(confirmed.plainTextBody().contains("Foglalási kérelmét visszaigazoltuk"));
    assertTrue(confirmed.plainTextBody().contains("Szeretettel várjuk!"));
    assertTrue(confirmed.plainTextBody().contains("A panzió üzenete: „A szobát előkészítjük.”"));
    assertTrue(confirmed.plainTextBody().contains("Azonosító: NB-1234567890ABCDEF"));
    assertTrue(confirmed.plainTextBody().contains("Időszak:"));
    assertFalse(confirmed.plainTextBody().contains("Panzió:"));
    assertFalse(confirmed.plainTextBody().contains("Szobák:"));
    assertFalse(confirmed.plainTextBody().contains("Végösszeg:"));
    assertTrue(confirmed.htmlBody().contains("href=\"mailto:nisztorpanzio@gmail.com\""));
    assertTrue(rejected.plainTextBody().contains("could not be confirmed"));
    assertFalse(rejected.plainTextBody().contains("Message from the guesthouse:"));
    assertTrue(romanianConfirmed.plainTextBody().contains("Vă așteptăm cu drag!"));
    assertFalse(romanianConfirmed.plainTextBody().contains("Total:"));
  }

  @Test
  void usesTheSameLocalizedTemplateForRomanianAndEnglishGuests() {
    EmailMessage romanian = factory.guest(booking(), "ro", "raw-token", "nisztorpanzio@gmail.com");
    EmailMessage english = factory.guest(booking(), "en", "raw-token", "nisztorpanzio@gmail.com");

    assertTrue(romanian.htmlBody().contains("<html lang=\"ro\">"));
    assertTrue(romanian.plainTextBody().contains("Sumarul rezervării"));
    assertTrue(romanian.plainTextBody().contains("Bună, Teszt Vendég!"));
    assertTrue(romanian.plainTextBody().contains("Gestionați rezervarea"));
    assertTrue(english.htmlBody().contains("<html lang=\"en\">"));
    assertTrue(english.plainTextBody().contains("Booking summary"));
    assertTrue(english.plainTextBody().contains("Dear Teszt Vendég,"));
    assertTrue(english.plainTextBody().contains("Manage booking"));
    assertTrue(romanian.htmlBody().contains("class=\"summary-cell summary-label"));
    assertTrue(english.htmlBody().contains("class=\"summary-cell summary-label"));
    assertFalse(romanian.plainTextBody().contains("Foglalási összefoglaló"));
    assertFalse(english.plainTextBody().contains("Foglalási összefoglaló"));
  }

  private BookingView booking() {
    return new BookingView(
        UUID.fromString("27a9a011-e917-44b9-bf75-9e9a476273f7"),
        "NB-1234567890ABCDEF",
        "Nisztor Panzió",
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
        List.of(new RoomView("<script>szoba</script>", 1), new RoomView("Háromágyas szoba", 2)));
  }

  private NotificationProperties properties() {
    return new NotificationProperties(
        true,
        5,
        60,
        Duration.ofSeconds(10),
        "MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "https://example.com",
        "https://example.com",
        "no-reply@example.com",
        "Nisztor-Bukovina");
  }
}
