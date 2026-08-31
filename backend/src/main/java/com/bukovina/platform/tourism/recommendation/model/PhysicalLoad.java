package com.bukovina.platform.tourism.recommendation.model;

public enum PhysicalLoad {
  EASY,
  MODERATE,
  HARD;

  public boolean allows(PhysicalLoad candidate) {
    return candidate.ordinal() <= ordinal();
  }
}
