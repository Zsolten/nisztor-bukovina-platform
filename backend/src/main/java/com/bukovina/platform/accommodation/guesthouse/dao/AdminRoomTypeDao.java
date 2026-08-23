package com.bukovina.platform.accommodation.guesthouse.dao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdminRoomTypeDao {

  private final JdbcClient jdbcClient;

  public AdminRoomTypeDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  public List<UUID> findIds(UUID guesthouseId) {
    return jdbcClient
        .sql(
            "SELECT id FROM room_type WHERE guesthouse_id = :guesthouseId "
                + "ORDER BY display_order, id")
        .param("guesthouseId", guesthouseId)
        .query(UUID.class)
        .list();
  }

  public Optional<RoomTypeRow> findById(UUID roomTypeId) {
    return jdbcClient
        .sql(
            "SELECT id, guesthouse_id, code, quantity, standard_occupancy, active, display_order "
                + "FROM room_type WHERE id = :id")
        .param("id", roomTypeId)
        .query(
            (resultSet, rowNumber) ->
                new RoomTypeRow(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getObject("guesthouse_id", UUID.class),
                    resultSet.getString("code"),
                    resultSet.getInt("quantity"),
                    resultSet.getInt("standard_occupancy"),
                    resultSet.getBoolean("active"),
                    resultSet.getInt("display_order")))
        .optional();
  }

  public List<TranslationRow> findTranslations(UUID roomTypeId) {
    return jdbcClient
        .sql(
            "SELECT language_code, name, short_description "
                + "FROM room_type_translation WHERE room_type_id = :roomTypeId")
        .param("roomTypeId", roomTypeId)
        .query(
            (resultSet, rowNumber) ->
                new TranslationRow(
                    resultSet.getString("language_code"),
                    resultSet.getString("name"),
                    resultSet.getString("short_description")))
        .list();
  }

  public boolean codeExists(UUID guesthouseId, String code, UUID excludedRoomTypeId) {
    if (excludedRoomTypeId == null) {
      return jdbcClient
              .sql(
                  "SELECT COUNT(*) FROM room_type "
                      + "WHERE guesthouse_id = :guesthouseId AND code = :code")
              .param("guesthouseId", guesthouseId)
              .param("code", code)
              .query(Integer.class)
              .single()
          > 0;
    }
    return jdbcClient
            .sql(
                "SELECT COUNT(*) FROM room_type WHERE guesthouse_id = :guesthouseId "
                    + "AND code = :code AND id <> :roomTypeId")
            .param("guesthouseId", guesthouseId)
            .param("code", code)
            .param("roomTypeId", excludedRoomTypeId)
            .query(Integer.class)
            .single()
        > 0;
  }

  public int nextDisplayOrder(UUID guesthouseId) {
    return jdbcClient
        .sql("SELECT COUNT(*) FROM room_type WHERE guesthouse_id = :guesthouseId")
        .param("guesthouseId", guesthouseId)
        .query(Integer.class)
        .single();
  }

  public void insert(
      UUID roomTypeId,
      UUID guesthouseId,
      String code,
      int quantity,
      int standardOccupancy,
      boolean active,
      int displayOrder) {
    jdbcClient
        .sql(
            "INSERT INTO room_type (id, guesthouse_id, code, quantity, standard_occupancy, "
                + "rooms_with_extra_bed, extra_beds_per_eligible_room, active, display_order) "
                + "VALUES (:id, :guesthouseId, :code, :quantity, :standardOccupancy, "
                + "0, 0, :active, :displayOrder)")
        .param("id", roomTypeId)
        .param("guesthouseId", guesthouseId)
        .param("code", code)
        .param("quantity", quantity)
        .param("standardOccupancy", standardOccupancy)
        .param("active", active)
        .param("displayOrder", displayOrder)
        .update();
  }

  public void update(UUID roomTypeId, int quantity, int standardOccupancy, boolean active) {
    jdbcClient
        .sql(
            "UPDATE room_type SET quantity = :quantity, standard_occupancy = :standardOccupancy, "
                + "active = :active WHERE id = :id")
        .param("id", roomTypeId)
        .param("quantity", quantity)
        .param("standardOccupancy", standardOccupancy)
        .param("active", active)
        .update();
  }

  public void updateDisplayOrder(UUID roomTypeId, int displayOrder) {
    jdbcClient
        .sql("UPDATE room_type SET display_order = :displayOrder WHERE id = :id")
        .param("displayOrder", displayOrder)
        .param("id", roomTypeId)
        .update();
  }

  public void deleteTranslations(UUID roomTypeId) {
    jdbcClient
        .sql("DELETE FROM room_type_translation WHERE room_type_id = :roomTypeId")
        .param("roomTypeId", roomTypeId)
        .update();
  }

  public void insertTranslation(
      UUID roomTypeId, String language, String name, String shortDescription) {
    jdbcClient
        .sql(
            "INSERT INTO room_type_translation "
                + "(room_type_id, language_code, name, short_description) "
                + "VALUES (:roomTypeId, :language, :name, :shortDescription)")
        .param("roomTypeId", roomTypeId)
        .param("language", language)
        .param("name", name)
        .param("shortDescription", shortDescription)
        .update();
  }

  public record RoomTypeRow(
      UUID id,
      UUID guesthouseId,
      String code,
      int quantity,
      int standardOccupancy,
      boolean active,
      int displayOrder) {}

  public record TranslationRow(String language, String name, String shortDescription) {}
}
