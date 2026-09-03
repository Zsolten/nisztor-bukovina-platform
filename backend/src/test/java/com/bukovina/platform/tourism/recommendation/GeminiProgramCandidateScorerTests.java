package com.bukovina.platform.tourism.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bukovina.platform.tourism.recommendation.adapter.gemini.GeminiProgramCandidateScorer;
import com.bukovina.platform.tourism.recommendation.config.GeminiRecommendationProperties;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.model.InterestType;
import com.bukovina.platform.tourism.recommendation.model.PhysicalLoad;
import com.bukovina.platform.tourism.recommendation.model.ProgramDensity;
import com.bukovina.platform.tourism.recommendation.model.RecommendationCandidate;
import com.bukovina.platform.tourism.recommendation.service.ProgramCandidateScorer.CandidateScore;
import com.sun.net.httpserver.HttpServer;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class GeminiProgramCandidateScorerTests {

  @Test
  void requestsStructuredScoresAndAcceptsOnlyKnownCandidateSlugs() throws Exception {
    AtomicReference<String> requestBody = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
    server.createContext(
        "/v1beta/interactions",
        exchange -> {
          requestBody.set(
              new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
          byte[] body =
              """
              {"status":"completed","steps":[{"type":"model_output","content":[
                {"type":"text","text":"{\\"candidates\\":[{\\"slug\\":\\"kastely\\",\\"score\\":92,\\"reason\\":\\"Kiemelten illik a családi kastélyos kéréshez.\\"}]}"}
              ]}]}
              """
                  .getBytes(StandardCharsets.UTF_8);
          exchange.getResponseHeaders().add("Content-Type", "application/json");
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    try {
      GeminiProgramCandidateScorer scorer =
          new GeminiProgramCandidateScorer(
              new GeminiRecommendationProperties(
                  true,
                  "test-key",
                  "gemini-3.7-flash",
                  "http://127.0.0.1:" + server.getAddress().getPort()));

      Map<String, CandidateScore> result =
          scorer.score(
              new ProgramRecommendationRequest(
                  480,
                  ProgramDensity.BALANCED,
                  Set.of(InterestType.CULTURE),
                  PhysicalLoad.MODERATE,
                  "Kastélyt keresünk a családdal.",
                  "hu"),
              List.of(candidate()));

      assertEquals(92, result.get("kastely").value());
      assertTrue(requestBody.get().contains("\"minimum\":0"));
      assertTrue(requestBody.get().contains("\"maximum\":100"));
      assertTrue(requestBody.get().contains("\"enum\":[\"kastely\"]"));
    } finally {
      server.stop(0);
    }
  }

  private static RecommendationCandidate candidate() {
    return new RecommendationCandidate(
        UUID.nameUUIDFromBytes("kastely".getBytes(StandardCharsets.UTF_8)),
        "kastely",
        "Kastély",
        "Ellenőrzött kastélyleírás.",
        new BigDecimal("45.748900"),
        new BigDecimal("22.901700"),
        "https://maps.example/kastely",
        90,
        PhysicalLoad.MODERATE,
        Set.of(InterestType.CULTURE));
  }
}
