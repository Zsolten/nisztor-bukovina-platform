package com.bukovina.platform.tourism.recommendation.dao;

import com.bukovina.platform.tourism.recommendation.model.InterestType;
import com.bukovina.platform.tourism.recommendation.model.PhysicalLoad;
import com.bukovina.platform.tourism.recommendation.model.RecommendationCandidate;
import com.bukovina.platform.tourism.recommendation.model.RecommendationRouteBase;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ProgramRecommendationDao {
  private final JdbcClient jdbc;

  public ProgramRecommendationDao(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public RecommendationRouteBase findActiveBase(String language) {
    return jdbc.sql(
            "SELECT base.slug, translation.name, base.latitude, base.longitude "
                + "FROM tourism_route_base base JOIN tourism_route_base_translation translation "
                + "ON translation.route_base_id = base.id AND translation.language_code = :language "
                + "WHERE base.active = TRUE ORDER BY base.slug LIMIT 1")
        .param("language", language)
        .query(
            (rs, row) ->
                new RecommendationRouteBase(
                    rs.getString("slug"),
                    rs.getString("name"),
                    rs.getBigDecimal("latitude"),
                    rs.getBigDecimal("longitude")))
        .optional()
        .orElseThrow(() -> new IllegalStateException("TOURISM_ROUTE_BASE_NOT_CONFIGURED"));
  }

  public List<RecommendationCandidate> findCandidates(String language) {
    List<CandidateRow> rows =
        jdbc.sql(
                "SELECT attraction.id, attraction.slug, translation.name, "
                    + "translation.short_description, attraction.latitude, attraction.longitude, "
                    + "attraction.google_maps_url, attraction.recommended_visit_duration_minutes, "
                    + "attraction.physical_load, interest.interest_type "
                    + "FROM attraction JOIN attraction_translation translation "
                    + "ON translation.attraction_id = attraction.id "
                    + "AND translation.language_code = :language "
                    + "JOIN attraction_interest interest ON interest.attraction_id = attraction.id "
                    + "WHERE attraction.active = TRUE AND attraction.recommendable = TRUE "
                    + "ORDER BY attraction.slug, interest.interest_type")
            .param("language", language)
            .query(
                (rs, row) ->
                    new CandidateRow(
                        rs.getObject("id", UUID.class),
                        rs.getString("slug"),
                        rs.getString("name"),
                        rs.getString("short_description"),
                        rs.getBigDecimal("latitude"),
                        rs.getBigDecimal("longitude"),
                        rs.getString("google_maps_url"),
                        rs.getInt("recommended_visit_duration_minutes"),
                        PhysicalLoad.valueOf(rs.getString("physical_load")),
                        InterestType.valueOf(rs.getString("interest_type"))))
            .list();

    Map<UUID, CandidateBuilder> candidates = new LinkedHashMap<>();
    for (CandidateRow row : rows) {
      candidates
          .computeIfAbsent(row.id(), ignored -> new CandidateBuilder(row))
          .interests()
          .add(row.interest());
    }
    return candidates.values().stream().map(CandidateBuilder::build).toList();
  }

  private record CandidateRow(
      UUID id,
      String slug,
      String name,
      String shortDescription,
      BigDecimal latitude,
      BigDecimal longitude,
      String googleMapsUrl,
      int visitDurationMinutes,
      PhysicalLoad physicalLoad,
      InterestType interest) {}

  private record CandidateBuilder(CandidateRow row, LinkedHashSet<InterestType> interests) {
    CandidateBuilder(CandidateRow row) {
      this(row, new LinkedHashSet<>());
    }

    RecommendationCandidate build() {
      return new RecommendationCandidate(
          row.id(),
          row.slug(),
          row.name(),
          row.shortDescription(),
          row.latitude(),
          row.longitude(),
          row.googleMapsUrl(),
          row.visitDurationMinutes(),
          row.physicalLoad(),
          interests);
    }
  }
}
