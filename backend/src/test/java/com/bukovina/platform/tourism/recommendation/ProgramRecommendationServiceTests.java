package com.bukovina.platform.tourism.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bukovina.platform.tourism.recommendation.dao.ProgramRecommendationDao;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationResponse;
import com.bukovina.platform.tourism.recommendation.model.InterestType;
import com.bukovina.platform.tourism.recommendation.model.PhysicalLoad;
import com.bukovina.platform.tourism.recommendation.model.ProgramDensity;
import com.bukovina.platform.tourism.recommendation.model.RecommendationCandidate;
import com.bukovina.platform.tourism.recommendation.model.RecommendationRouteBase;
import com.bukovina.platform.tourism.recommendation.service.ProgramNarrativeGenerator;
import com.bukovina.platform.tourism.recommendation.service.ProgramRecommendationService;
import com.bukovina.platform.tourism.routing.port.DrivingRouteProvider;
import com.bukovina.platform.tourism.routing.ratelimit.StarTourRouteRateLimiter;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProgramRecommendationServiceTests {

  @Test
  void buildsFeasibleGuesthouseRoundTripsAndFallsBackWhenGoogleIsUnavailable() {
    ProgramRecommendationDao dao = mock(ProgramRecommendationDao.class);
    DrivingRouteProvider routeProvider = mock(DrivingRouteProvider.class);
    StarTourRouteRateLimiter rateLimiter = mock(StarTourRouteRateLimiter.class);
    ProgramNarrativeGenerator narrativeGenerator = mock(ProgramNarrativeGenerator.class);
    when(dao.findActiveBase("hu"))
        .thenReturn(
            new RecommendationRouteBase(
                "nisztor-bukovina-panziok",
                "Nisztor–Bukovina Panziók",
                decimal("45.823610"),
                decimal("22.938690")));
    when(dao.findCandidates("hu"))
        .thenReturn(
            List.of(
                candidate("tajhaz", "Tájház", "45.825720", "22.943124", 30, PhysicalLoad.EASY),
                candidate(
                    "kastely", "Kastély", "45.748900", "22.901700", 90, PhysicalLoad.MODERATE),
                candidate("var", "Vár", "45.876300", "22.900800", 120, PhysicalLoad.HARD)));
    when(routeProvider.calculate(any(), any(), any()))
        .thenThrow(new IllegalStateException("GOOGLE_ROUTES_API_KEY_NOT_CONFIGURED"));
    doNothing().when(rateLimiter).consumeCalculation("127.0.0.1");
    when(narrativeGenerator.generate(any(), any())).thenReturn(Map.of());
    ProgramRecommendationService service =
        new ProgramRecommendationService(dao, routeProvider, rateLimiter, narrativeGenerator);

    ProgramRecommendationResponse result =
        service.recommend(
            new ProgramRecommendationRequest(
                480,
                ProgramDensity.BALANCED,
                Set.of(InterestType.HISTORY),
                PhysicalLoad.MODERATE,
                "hu"),
            "127.0.0.1");

    assertEquals("nisztor-bukovina-panziok", result.routeBase().slug());
    assertFalse(result.alternatives().isEmpty());
    assertTrue(result.alternatives().size() <= 3);
    assertFalse(result.aiEnhanced());
    assertTrue(
        result.alternatives().stream()
            .allMatch(
                alternative ->
                    alternative.totalDurationMinutes() <= 480
                        && !alternative.exactRoute()
                        && alternative.stops().stream()
                            .noneMatch(stop -> "var".equals(stop.slug()))));
  }

  private static RecommendationCandidate candidate(
      String slug,
      String name,
      String latitude,
      String longitude,
      int visitMinutes,
      PhysicalLoad physicalLoad) {
    return new RecommendationCandidate(
        UUID.nameUUIDFromBytes(slug.getBytes(java.nio.charset.StandardCharsets.UTF_8)),
        slug,
        name,
        name + " rövid leírása.",
        decimal(latitude),
        decimal(longitude),
        "https://maps.example/" + slug,
        visitMinutes,
        physicalLoad,
        Set.of(InterestType.HISTORY));
  }

  private static BigDecimal decimal(String value) {
    return new BigDecimal(value);
  }
}
