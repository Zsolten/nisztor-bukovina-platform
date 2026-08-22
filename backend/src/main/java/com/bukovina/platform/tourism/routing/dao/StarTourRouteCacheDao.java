package com.bukovina.platform.tourism.routing.dao;

import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class StarTourRouteCacheDao {
  private final JdbcClient jdbc;

  public StarTourRouteCacheDao(JdbcClient jdbc) {
    this.jdbc = jdbc;
  }

  public void deleteForAttraction(UUID attractionId) {
    jdbc.sql(
            "DELETE FROM star_tour_route_variant variant USING star_tour_attraction assignment "
                + "WHERE variant.star_tour_id = assignment.star_tour_id "
                + "AND assignment.attraction_id = :attractionId")
        .param("attractionId", attractionId)
        .update();
  }
}
