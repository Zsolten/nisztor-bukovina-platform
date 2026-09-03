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
import com.bukovina.platform.tourism.recommendation.service.ProgramCandidateScorer;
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
    ProgramCandidateScorer candidateScorer = mock(ProgramCandidateScorer.class);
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
    when(candidateScorer.score(any(), any())).thenReturn(Map.of());
    ProgramRecommendationService service =
        new ProgramRecommendationService(dao, routeProvider, rateLimiter, candidateScorer);

    ProgramRecommendationResponse result =
        service.recommend(
            new ProgramRecommendationRequest(
                480,
                ProgramDensity.BALANCED,
                Set.of(InterestType.HISTORY),
                PhysicalLoad.MODERATE,
                null,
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

  @Test
  void usesAiScoresOnlyToRankAlreadyEligibleCandidates() {
    ProgramRecommendationDao dao = mock(ProgramRecommendationDao.class);
    DrivingRouteProvider routeProvider = mock(DrivingRouteProvider.class);
    StarTourRouteRateLimiter rateLimiter = mock(StarTourRouteRateLimiter.class);
    ProgramCandidateScorer candidateScorer = mock(ProgramCandidateScorer.class);
    RecommendationRouteBase base =
        new RecommendationRouteBase(
            "nisztor-bukovina-panziok",
            "Nisztor–Bukovina Panziók",
            decimal("45.823610"),
            decimal("22.938690"));
    RecommendationCandidate lowScore =
        candidate("tajhaz", "Tájház", "45.825720", "22.943124", 30, PhysicalLoad.EASY);
    RecommendationCandidate highScore =
        candidate("kastely", "Kastély", "45.748900", "22.901700", 90, PhysicalLoad.MODERATE);
    when(dao.findActiveBase("hu")).thenReturn(base);
    when(dao.findCandidates("hu")).thenReturn(List.of(lowScore, highScore));
    when(candidateScorer.score(any(), any()))
        .thenReturn(
            Map.of(
                "tajhaz", new ProgramCandidateScorer.CandidateScore(20, "Rövid helyi kitérő."),
                "kastely",
                    new ProgramCandidateScorer.CandidateScore(92, "Kiemelten illik a kéréshez.")));
    when(routeProvider.calculate(any(), any(), any()))
        .thenThrow(new IllegalStateException("GOOGLE_ROUTES_API_KEY_NOT_CONFIGURED"));
    doNothing().when(rateLimiter).consumeCalculation("127.0.0.1");
    ProgramRecommendationService service =
        new ProgramRecommendationService(dao, routeProvider, rateLimiter, candidateScorer);

    ProgramRecommendationResponse result =
        service.recommend(
            new ProgramRecommendationRequest(
                480,
                ProgramDensity.BALANCED,
                Set.of(InterestType.HISTORY),
                PhysicalLoad.MODERATE,
                "Kastélyokat szeretnénk nézni.",
                "hu"),
            "127.0.0.1");

    assertTrue(result.aiEnhanced());
    assertEquals("kastely", result.alternatives().getFirst().stops().getFirst().slug());
    assertEquals(92, result.alternatives().getFirst().stops().getFirst().aiPreferenceScore());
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
