package com.bukovina.platform.tourism.routing.service;

import com.bukovina.platform.tourism.routing.dao.StarTourRouteCacheDao;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class StarTourRouteCacheInvalidator {
  private final StarTourRouteCacheDao dao;

  public StarTourRouteCacheInvalidator(StarTourRouteCacheDao dao) {
    this.dao = dao;
  }

  /** Removes cached complete routes that contain an attraction whose coordinates changed. */
  public void invalidateForAttraction(UUID attractionId) {
    dao.deleteForAttraction(attractionId);
  }
}
