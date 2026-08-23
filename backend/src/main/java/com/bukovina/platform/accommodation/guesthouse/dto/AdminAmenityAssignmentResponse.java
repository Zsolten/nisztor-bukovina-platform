package com.bukovina.platform.accommodation.guesthouse.dto;

import java.util.UUID;

public record AdminAmenityAssignmentResponse(UUID guesthouseId, boolean active, int displayOrder) {}
