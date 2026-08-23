package com.bukovina.platform.accommodation.guesthouse.dao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class RoomTypeQueryDao {

  private final JdbcClient jdbcClient;

  public RoomTypeQueryDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  public List<RoomTypeRow> findPublished(UUID guesthouseId, String language) {
    return jdbcClient
        .sql(
            """
            SELECT room.id, room.code,
                   COALESCE(requested.name, fallback.name) AS name,
                   COALESCE(requested.short_description, fallback.short_description) AS short_description,
                   room.quantity, room.standard_occupancy
            FROM room_type room
            LEFT JOIN room_type_translation requested
              ON requested.room_type_id = room.id
             AND requested.language_code = :language
            JOIN room_type_translation fallback
              ON fallback.room_type_id = room.id
             AND fallback.language_code = 'hu'
            WHERE room.guesthouse_id = :guesthouseId
              AND room.active = TRUE
            ORDER BY room.display_order
            """)
        .param("guesthouseId", guesthouseId)
        .param("language", language)
        .query(
            (resultSet, rowNumber) ->
                new RoomTypeRow(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getString("name"),
                    resultSet.getString("short_description"),
                    resultSet.getInt("quantity"),
                    resultSet.getInt("standard_occupancy"),
                    findFeatures(resultSet.getObject("id", UUID.class))))
        .list();
  }

  public Optional<BookableRoomTypeRow> findById(UUID roomTypeId) {
    return jdbcClient
        .sql(
            """
            SELECT id, guesthouse_id, quantity, standard_occupancy, active
            FROM room_type
            WHERE id = :roomTypeId
            """)
        .param("roomTypeId", roomTypeId)
        .query(
            (resultSet, rowNumber) ->
                new BookableRoomTypeRow(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getObject("guesthouse_id", UUID.class),
                    resultSet.getInt("quantity"),
                    resultSet.getInt("standard_occupancy"),
                    resultSet.getBoolean("active")))
        .optional();
  }

  private List<String> findFeatures(UUID roomTypeId) {
    return jdbcClient
        .sql(
            """
            SELECT amenity.code
            FROM room_type_feature feature
            JOIN amenity ON amenity.id = feature.amenity_id
            WHERE feature.room_type_id = :roomTypeId
            ORDER BY feature.display_order
            """)
        .param("roomTypeId", roomTypeId)
        .query(String.class)
        .list();
  }

  public record RoomTypeRow(
      UUID id,
      String name,
      String shortDescription,
      int quantity,
      int standardOccupancy,
      List<String> features) {}

  public record BookableRoomTypeRow(
      UUID id, UUID guesthouseId, int quantity, int standardOccupancy, boolean active) {}
}
