package com.bukovina.platform.accommodation.booking.dao;

import com.bukovina.platform.accommodation.booking.model.BookingStatus;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdminBookingQueryDao {

  private static final String FILTERED_BOOKINGS =
      """
      FROM booking_request booking
      JOIN guesthouse ON guesthouse.id = booking.guesthouse_id
      LEFT JOIN guesthouse_translation guesthouse_name
        ON guesthouse_name.guesthouse_id = guesthouse.id
       AND guesthouse_name.language_code = 'hu'
      WHERE 1 = 1
      """;

  private final JdbcClient jdbcClient;

  public AdminBookingQueryDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  public List<AdminBookingSummaryRow> findPage(
      UUID guesthouseId,
      BookingStatus status,
      String search,
      LocalDate createdFrom,
      LocalDate createdTo,
      int page,
      int size,
      String sortBy,
      String sortDirection) {
    Filter filter = filter(guesthouseId, status, search, createdFrom, createdTo);
    String sql =
        """
        SELECT booking.id, booking.public_reference, booking.guesthouse_id,
               COALESCE(guesthouse_name.name, guesthouse.slug) AS guesthouse_name,
               booking.status,
               booking.check_in_date, booking.check_out_date,
               booking.adults, booking.children_age_3_to_10, booking.children_age_0_to_3,
               booking.contact_name, booking.total_payable, booking.currency, booking.created_at
        """
            + FILTERED_BOOKINGS
            + filter.where()
            + " ORDER BY "
            + orderBy(sortBy, sortDirection)
            + ", booking.id DESC LIMIT :limit OFFSET :offset";
    Map<String, Object> parameters = new HashMap<>(filter.parameters());
    parameters.put("limit", size);
    parameters.put("offset", (long) page * size);

    return bind(jdbcClient.sql(sql), parameters)
        .query(
            (resultSet, rowNumber) ->
                new AdminBookingSummaryRow(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getString("public_reference"),
                    resultSet.getObject("guesthouse_id", UUID.class),
                    resultSet.getString("guesthouse_name"),
                    BookingStatus.valueOf(resultSet.getString("status")),
                    resultSet.getObject("check_in_date", LocalDate.class),
                    resultSet.getObject("check_out_date", LocalDate.class),
                    resultSet.getInt("adults"),
                    resultSet.getInt("children_age_3_to_10"),
                    resultSet.getInt("children_age_0_to_3"),
                    resultSet.getString("contact_name"),
                    resultSet.getBigDecimal("total_payable"),
                    resultSet.getString("currency"),
                    resultSet.getTimestamp("created_at").toInstant()))
        .list();
  }

  public static boolean supportsSort(String sortBy, String sortDirection) {
    return ("checkInDate".equals(sortBy)
            || "totalPayable".equals(sortBy)
            || "createdAt".equals(sortBy))
        && ("asc".equals(sortDirection) || "desc".equals(sortDirection));
  }

  private String orderBy(String sortBy, String sortDirection) {
    String column =
        switch (sortBy) {
          case "checkInDate" -> "booking.check_in_date";
          case "totalPayable" -> "booking.total_payable";
          case "createdAt" -> "booking.created_at";
          default -> throw new IllegalArgumentException("Unsupported booking sort");
        };
    return column + ("desc".equals(sortDirection) ? " DESC" : " ASC");
  }

  public long count(
      UUID guesthouseId,
      BookingStatus status,
      String search,
      LocalDate createdFrom,
      LocalDate createdTo) {
    Filter filter = filter(guesthouseId, status, search, createdFrom, createdTo);
    String sql = "SELECT COUNT(*) " + FILTERED_BOOKINGS + filter.where();
    return bind(jdbcClient.sql(sql), filter.parameters()).query(Long.class).single();
  }

  public Optional<AdminBookingDetailRow> findDetail(UUID bookingId) {
    Optional<AdminBookingDetailRow> detail =
        jdbcClient
            .sql(
                """
                SELECT booking.id, booking.public_reference, booking.guesthouse_id,
                       COALESCE(guesthouse_name.name, guesthouse.slug) AS guesthouse_name,
                       booking.check_in_date, booking.check_out_date,
                       booking.adults, booking.children_age_3_to_10,
                       booking.children_age_0_to_3, booking.breakfast_participants,
                       booking.dinner_participants, booking.contact_name,
                       booking.contact_email, booking.contact_phone,
                       booking.preferred_language, booking.note, booking.internal_note,
                       booking.status, booking.accommodation_total,
                       booking.adult_accommodation_total, booking.child_accommodation_total,
                       booking.single_room_surcharge, booking.breakfast_total,
                       booking.dinner_total, booking.total_payable, booking.currency,
                       booking.created_at, booking.updated_at
                FROM booking_request booking
                JOIN guesthouse ON guesthouse.id = booking.guesthouse_id
                LEFT JOIN guesthouse_translation guesthouse_name
                  ON guesthouse_name.guesthouse_id = guesthouse.id
                 AND guesthouse_name.language_code = 'hu'
                WHERE booking.id = :bookingId
                """)
            .param("bookingId", bookingId)
            .query(
                (resultSet, rowNumber) ->
                    new AdminBookingDetailRow(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("public_reference"),
                        resultSet.getObject("guesthouse_id", UUID.class),
                        resultSet.getString("guesthouse_name"),
                        resultSet.getObject("check_in_date", LocalDate.class),
                        resultSet.getObject("check_out_date", LocalDate.class),
                        resultSet.getInt("adults"),
                        resultSet.getInt("children_age_3_to_10"),
                        resultSet.getInt("children_age_0_to_3"),
                        resultSet.getInt("breakfast_participants"),
                        resultSet.getInt("dinner_participants"),
                        resultSet.getString("contact_name"),
                        resultSet.getString("contact_email"),
                        resultSet.getString("contact_phone"),
                        resultSet.getString("preferred_language"),
                        resultSet.getString("note"),
                        resultSet.getString("internal_note"),
                        BookingStatus.valueOf(resultSet.getString("status")),
                        resultSet.getBigDecimal("accommodation_total"),
                        resultSet.getBigDecimal("adult_accommodation_total"),
                        resultSet.getBigDecimal("child_accommodation_total"),
                        resultSet.getBigDecimal("single_room_surcharge"),
                        resultSet.getBigDecimal("breakfast_total"),
                        resultSet.getBigDecimal("dinner_total"),
                        resultSet.getBigDecimal("total_payable"),
                        resultSet.getString("currency"),
                        resultSet.getTimestamp("created_at").toInstant(),
                        resultSet.getTimestamp("updated_at").toInstant(),
                        List.of(),
                        List.of()))
            .optional();

    return detail.map(
        booking ->
            new AdminBookingDetailRow(
                booking.id(),
                booking.publicReference(),
                booking.guesthouseId(),
                booking.guesthouseName(),
                booking.checkInDate(),
                booking.checkOutDate(),
                booking.adults(),
                booking.childrenAge3to10(),
                booking.childrenAge0to3(),
                booking.breakfastParticipants(),
                booking.dinnerParticipants(),
                booking.contactName(),
                booking.contactEmail(),
                booking.contactPhone(),
                booking.preferredLanguage(),
                booking.guestNote(),
                booking.internalNote(),
                booking.status(),
                booking.accommodationTotal(),
                booking.adultAccommodationTotal(),
                booking.childAccommodationTotal(),
                booking.singleRoomSurcharge(),
                booking.breakfastTotal(),
                booking.dinnerTotal(),
                booking.totalPayable(),
                booking.currency(),
                booking.createdAt(),
                booking.updatedAt(),
                findRooms(booking.id()),
                findStatusHistory(booking.id())));
  }

  private List<AdminBookingRoomRow> findRooms(UUID bookingId) {
    return jdbcClient
        .sql(
            """
            SELECT selection.room_type_id,
                   COALESCE(room_name.name, room.code) AS room_type_name,
                   selection.quantity
            FROM booking_room_selection selection
            JOIN room_type room ON room.id = selection.room_type_id
            LEFT JOIN room_type_translation room_name
              ON room_name.room_type_id = room.id
             AND room_name.language_code = 'hu'
            WHERE selection.booking_request_id = :bookingId
            ORDER BY room_type_name, selection.room_type_id
            """)
        .param("bookingId", bookingId)
        .query(
            (resultSet, rowNumber) ->
                new AdminBookingRoomRow(
                    resultSet.getObject("room_type_id", UUID.class),
                    resultSet.getString("room_type_name"),
                    resultSet.getInt("quantity")))
        .list();
  }

  private List<AdminBookingStatusHistoryRow> findStatusHistory(UUID bookingId) {
    return jdbcClient
        .sql(
            """
            SELECT status, changed_at, changed_by
            FROM booking_status_history
            WHERE booking_request_id = :bookingId
            ORDER BY changed_at ASC, id ASC
            """)
        .param("bookingId", bookingId)
        .query(
            (resultSet, rowNumber) ->
                new AdminBookingStatusHistoryRow(
                    BookingStatus.valueOf(resultSet.getString("status")),
                    resultSet.getTimestamp("changed_at").toInstant(),
                    resultSet.getString("changed_by")))
        .list();
  }

  private Filter filter(
      UUID guesthouseId,
      BookingStatus status,
      String search,
      LocalDate createdFrom,
      LocalDate createdTo) {
    List<String> clauses = new ArrayList<>();
    Map<String, Object> parameters = new HashMap<>();
    if (guesthouseId != null) {
      clauses.add("booking.guesthouse_id = :guesthouseId");
      parameters.put("guesthouseId", guesthouseId);
    }
    if (status != null) {
      clauses.add("booking.status = :status");
      parameters.put("status", status.name());
    }
    if (search != null && !search.isBlank()) {
      clauses.add(
          "(booking.public_reference ILIKE :search ESCAPE '\\' OR booking.contact_name ILIKE :search ESCAPE '\\')");
      parameters.put("search", "%" + escapeLike(search.trim()) + "%");
    }
    if (createdFrom != null) {
      clauses.add("booking.created_at >= :createdFrom");
      parameters.put(
          "createdFrom",
          Timestamp.from(createdFrom.atStartOfDay(java.time.ZoneOffset.UTC).toInstant()));
    }
    if (createdTo != null) {
      clauses.add("booking.created_at < :createdBefore");
      parameters.put(
          "createdBefore",
          Timestamp.from(createdTo.plusDays(1).atStartOfDay(java.time.ZoneOffset.UTC).toInstant()));
    }
    String where = clauses.isEmpty() ? "" : " AND " + String.join(" AND ", clauses);
    return new Filter(where, parameters);
  }

  private String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }

  private JdbcClient.StatementSpec bind(
      JdbcClient.StatementSpec statement, Map<String, Object> parameters) {
    JdbcClient.StatementSpec bound = statement;
    for (Map.Entry<String, Object> parameter : parameters.entrySet()) {
      bound = bound.param(parameter.getKey(), parameter.getValue());
    }
    return bound;
  }

  private record Filter(String where, Map<String, Object> parameters) {}

  public record AdminBookingSummaryRow(
      UUID id,
      String publicReference,
      UUID guesthouseId,
      String guesthouseName,
      BookingStatus status,
      LocalDate checkInDate,
      LocalDate checkOutDate,
      int adults,
      int childrenAge3to10,
      int childrenAge0to3,
      String contactName,
      BigDecimal totalPayable,
      String currency,
      Instant createdAt) {}

  public record AdminBookingDetailRow(
      UUID id,
      String publicReference,
      UUID guesthouseId,
      String guesthouseName,
      LocalDate checkInDate,
      LocalDate checkOutDate,
      int adults,
      int childrenAge3to10,
      int childrenAge0to3,
      int breakfastParticipants,
      int dinnerParticipants,
      String contactName,
      String contactEmail,
      String contactPhone,
      String preferredLanguage,
      String guestNote,
      String internalNote,
      BookingStatus status,
      BigDecimal accommodationTotal,
      BigDecimal adultAccommodationTotal,
      BigDecimal childAccommodationTotal,
      BigDecimal singleRoomSurcharge,
      BigDecimal breakfastTotal,
      BigDecimal dinnerTotal,
      BigDecimal totalPayable,
      String currency,
      Instant createdAt,
      Instant updatedAt,
      List<AdminBookingRoomRow> rooms,
      List<AdminBookingStatusHistoryRow> statusHistory) {}

  public record AdminBookingRoomRow(UUID roomTypeId, String roomTypeName, int quantity) {}

  public record AdminBookingStatusHistoryRow(
      BookingStatus status, Instant changedAt, String changedBy) {}
}
