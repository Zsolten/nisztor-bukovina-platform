package com.bukovina.platform.accommodation.guesthouse.dao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class AdminAmenityDao {

  private final JdbcClient jdbcClient;

  public AdminAmenityDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  public List<UUID> findAllIds() {
    return jdbcClient.sql("SELECT id FROM amenity ORDER BY code").query(UUID.class).list();
  }

  public Optional<AmenityRow> findById(UUID amenityId) {
    return jdbcClient
        .sql("SELECT id, code, category, pricing_type FROM amenity WHERE id = :id")
        .param("id", amenityId)
        .query(
            (resultSet, rowNumber) ->
                new AmenityRow(
                    resultSet.getObject("id", UUID.class),
                    resultSet.getString("code"),
                    resultSet.getString("category"),
                    resultSet.getString("pricing_type")))
        .optional();
  }

  public List<TranslationRow> findTranslations(UUID amenityId) {
    return jdbcClient
        .sql(
            "SELECT language_code, name, description, detailed_description "
                + "FROM amenity_translation WHERE amenity_id = :amenityId")
        .param("amenityId", amenityId)
        .query(
            (resultSet, rowNumber) ->
                new TranslationRow(
                    resultSet.getString("language_code"),
                    resultSet.getString("name"),
                    resultSet.getString("description"),
                    resultSet.getString("detailed_description")))
        .list();
  }

  public List<AssignmentRow> findAssignments(UUID amenityId) {
    return jdbcClient
        .sql(
            "SELECT guesthouse_id, active, display_order FROM guesthouse_amenity "
                + "WHERE amenity_id = :amenityId ORDER BY guesthouse_id")
        .param("amenityId", amenityId)
        .query(
            (resultSet, rowNumber) ->
                new AssignmentRow(
                    resultSet.getObject("guesthouse_id", UUID.class),
                    resultSet.getBoolean("active"),
                    resultSet.getInt("display_order")))
        .list();
  }

  public List<UUID> findAssignedIds(UUID guesthouseId) {
    return jdbcClient
        .sql(
            "SELECT amenity_id FROM guesthouse_amenity "
                + "WHERE guesthouse_id = :guesthouseId ORDER BY display_order")
        .param("guesthouseId", guesthouseId)
        .query(UUID.class)
        .list();
  }

  public boolean exists(UUID amenityId) {
    return jdbcClient
        .sql("SELECT EXISTS(SELECT 1 FROM amenity WHERE id = :id)")
        .param("id", amenityId)
        .query(Boolean.class)
        .single();
  }

  public boolean codeExists(String code, UUID excludedAmenityId) {
    if (excludedAmenityId == null) {
      return jdbcClient
              .sql("SELECT COUNT(*) FROM amenity WHERE code = :code")
              .param("code", code)
              .query(Integer.class)
              .single()
          > 0;
    }
    return jdbcClient
            .sql("SELECT COUNT(*) FROM amenity WHERE code = :code AND id <> :amenityId")
            .param("code", code)
            .param("amenityId", excludedAmenityId)
            .query(Integer.class)
            .single()
        > 0;
  }

  public boolean displayOrderExists(UUID guesthouseId, int displayOrder, UUID excludedAmenityId) {
    if (excludedAmenityId == null) {
      return jdbcClient
              .sql(
                  "SELECT COUNT(*) FROM guesthouse_amenity "
                      + "WHERE guesthouse_id = :guesthouseId AND display_order = :displayOrder")
              .param("guesthouseId", guesthouseId)
              .param("displayOrder", displayOrder)
              .query(Integer.class)
              .single()
          > 0;
    }
    return jdbcClient
            .sql(
                "SELECT COUNT(*) FROM guesthouse_amenity "
                    + "WHERE guesthouse_id = :guesthouseId AND display_order = :displayOrder "
                    + "AND amenity_id <> :amenityId")
            .param("guesthouseId", guesthouseId)
            .param("displayOrder", displayOrder)
            .param("amenityId", excludedAmenityId)
            .query(Integer.class)
            .single()
        > 0;
  }

  public void insert(UUID amenityId, String code, String category, String pricingType) {
    jdbcClient
        .sql(
            "INSERT INTO amenity (id, code, category, pricing_type) "
                + "VALUES (:id, :code, :category, :pricingType)")
        .param("id", amenityId)
        .param("code", code)
        .param("category", category)
        .param("pricingType", pricingType)
        .update();
  }

  public void update(UUID amenityId, String code, String category, String pricingType) {
    jdbcClient
        .sql(
            "UPDATE amenity SET code = :code, category = :category, "
                + "pricing_type = :pricingType WHERE id = :id")
        .param("id", amenityId)
        .param("code", code)
        .param("category", category)
        .param("pricingType", pricingType)
        .update();
  }

  public void deleteTranslations(UUID amenityId) {
    jdbcClient
        .sql("DELETE FROM amenity_translation WHERE amenity_id = :amenityId")
        .param("amenityId", amenityId)
        .update();
  }

  public void insertTranslation(
      UUID amenityId,
      String language,
      String name,
      String description,
      String detailedDescription) {
    jdbcClient
        .sql(
            "INSERT INTO amenity_translation "
                + "(amenity_id, language_code, name, description, detailed_description) "
                + "VALUES (:amenityId, :language, :name, :description, :detailedDescription)")
        .param("amenityId", amenityId)
        .param("language", language)
        .param("name", name)
        .param("description", description)
        .param("detailedDescription", detailedDescription)
        .update();
  }

  public void deleteAssignments(UUID amenityId) {
    jdbcClient
        .sql("DELETE FROM guesthouse_amenity WHERE amenity_id = :amenityId")
        .param("amenityId", amenityId)
        .update();
  }

  public void insertAssignment(
      UUID amenityId, UUID guesthouseId, boolean active, int displayOrder) {
    jdbcClient
        .sql(
            "INSERT INTO guesthouse_amenity "
                + "(guesthouse_id, amenity_id, active, display_order) "
                + "VALUES (:guesthouseId, :amenityId, :active, :displayOrder)")
        .param("guesthouseId", guesthouseId)
        .param("amenityId", amenityId)
        .param("active", active)
        .param("displayOrder", displayOrder)
        .update();
  }

  public void updateDisplayOrder(UUID guesthouseId, UUID amenityId, int displayOrder) {
    jdbcClient
        .sql(
            "UPDATE guesthouse_amenity SET display_order = :displayOrder "
                + "WHERE guesthouse_id = :guesthouseId AND amenity_id = :amenityId")
        .param("guesthouseId", guesthouseId)
        .param("amenityId", amenityId)
        .param("displayOrder", displayOrder)
        .update();
  }

  public record AmenityRow(UUID id, String code, String category, String pricingType) {}

  public record TranslationRow(
      String language, String name, String description, String detailedDescription) {}

  public record AssignmentRow(UUID guesthouseId, boolean active, int displayOrder) {}
}
