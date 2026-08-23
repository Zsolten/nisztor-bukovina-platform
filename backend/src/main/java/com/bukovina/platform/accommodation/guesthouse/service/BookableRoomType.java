package com.bukovina.platform.accommodation.guesthouse.service;

import java.util.UUID;

/** Room type data exposed by the guesthouse module to the booking workflow. */
public record BookableRoomType(
    UUID id, UUID guesthouseId, int quantity, int standardOccupancy, boolean active) {}
