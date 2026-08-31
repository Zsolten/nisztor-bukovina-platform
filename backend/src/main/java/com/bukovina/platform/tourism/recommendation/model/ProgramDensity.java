package com.bukovina.platform.tourism.recommendation.model;

public enum ProgramDensity {
  RELAXED(3, 20),
  BALANCED(4, 12),
  INTENSIVE(5, 5);

  private final int maximumStops;
  private final int breakMinutesPerStop;

  ProgramDensity(int maximumStops, int breakMinutesPerStop) {
    this.maximumStops = maximumStops;
    this.breakMinutesPerStop = breakMinutesPerStop;
  }

  public int maximumStops() {
    return maximumStops;
  }

  public int breakMinutes(int stopCount) {
    return Math.max(0, stopCount - 1) * breakMinutesPerStop;
  }
}
