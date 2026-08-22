package com.bukovina.platform.tourism.routing.dao;

import com.bukovina.platform.tourism.routing.model.AttractionPoint;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class DrivingDistanceMatrixDao {
  private final JdbcClient jdbc;

  public DrivingDistanceMatrixDao(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public List<AttractionPoint> findAttractionPoints() {
    return jdbc.sql("SELECT id, latitude, longitude FROM attraction ORDER BY id")
        .query(
            (rs, row) ->
                new AttractionPoint(
                    rs.getObject("id", UUID.class),
                    rs.getBigDecimal("latitude"),
                    rs.getBigDecimal("longitude")))
        .list();
  }

  public void deleteForAttraction(UUID attractionId) {
    jdbc.sql(
            "DELETE FROM attraction_driving_distance "
                + "WHERE attraction_a_id = :id OR attraction_b_id = :id")
        .param("id", attractionId)
        .update();
  }

  public void insertPending(UUID firstId, UUID secondId, String source) {
    jdbc.sql(
            "INSERT INTO attraction_driving_distance "
                + "(attraction_a_id, attraction_b_id, calculation_status, source) "
                + "VALUES (:first, :second, 'PENDING', :source)")
        .param("first", firstId)
        .param("second", secondId)
        .param("source", source)
        .update();
  }

  public void markSuccess(
      UUID firstId,
      UUID secondId,
      int distanceMeters,
      int durationSeconds,
      String source,
      OffsetDateTime calculatedAt) {
    jdbc.sql(
            "UPDATE attraction_driving_distance SET distance_meters = :distance, duration_seconds = :duration, "
                + "calculation_status = 'SUCCESS', source = :source, calculated_at = :calculatedAt, "
                + "failure_reason = NULL WHERE attraction_a_id = :first AND attraction_b_id = :second")
        .param("distance", distanceMeters)
        .param("duration", durationSeconds)
        .param("source", source)
        .param("calculatedAt", calculatedAt)
        .param("first", firstId)
        .param("second", secondId)
        .update();
  }

  public void markFailed(
      UUID firstId, UUID secondId, String reason, String source, OffsetDateTime calculatedAt) {
    jdbc.sql(
            "UPDATE attraction_driving_distance SET calculation_status = 'FAILED', source = :source, "
                + "calculated_at = :calculatedAt, failure_reason = :reason "
                + "WHERE attraction_a_id = :first AND attraction_b_id = :second")
        .param("source", source)
        .param("calculatedAt", calculatedAt)
        .param("reason", reason)
        .param("first", firstId)
        .param("second", secondId)
        .update();
  }
}
