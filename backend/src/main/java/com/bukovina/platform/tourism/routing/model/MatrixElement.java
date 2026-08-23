package com.bukovina.platform.tourism.routing.model;

public record MatrixElement(
    int originIndex,
    int destinationIndex,
    Integer distanceMeters,
    Integer durationSeconds,
    String failureReason) {}
