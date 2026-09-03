package com.bukovina.platform.tourism.recommendation.dto;

import com.bukovina.platform.tourism.recommendation.model.InterestType;
import com.bukovina.platform.tourism.recommendation.model.PhysicalLoad;
import com.bukovina.platform.tourism.recommendation.model.ProgramDensity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record ProgramRecommendationRequest(
    @NotNull @Min(120) @Max(720) Integer availableMinutes,
    @NotNull ProgramDensity density,
    @NotEmpty @Size(max = 5) Set<InterestType> interests,
    @NotNull PhysicalLoad physicalLoad,
    @Size(max = 500) String guestPrompt,
    @NotNull @Pattern(regexp = "hu|ro|en") String language) {}
