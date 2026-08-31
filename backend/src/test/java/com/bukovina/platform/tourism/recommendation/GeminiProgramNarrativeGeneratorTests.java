package com.bukovina.platform.tourism.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bukovina.platform.tourism.recommendation.adapter.gemini.GeminiProgramNarrativeGenerator;
import com.bukovina.platform.tourism.recommendation.config.GeminiRecommendationProperties;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.dto.RecommendationAlternativeResponse;
import com.bukovina.platform.tourism.recommendation.model.InterestType;
import com.bukovina.platform.tourism.recommendation.model.PhysicalLoad;
import com.bukovina.platform.tourism.recommendation.model.ProgramDensity;
import com.bukovina.platform.tourism.recommendation.service.ProgramNarrativeGenerator.Narrative;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class GeminiProgramNarrativeGeneratorTests {

  @Test
  void requestsStructuredOutputAndAcceptsOnlyKnownAlternativeIds() throws Exception {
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
                {"type":"text","text":"{\\"alternatives\\":[{\\"id\\":\\"program-1\\",\\"title\\":\\"Kulturális körút\\",\\"summary\\":\\"Ellenőrzött helyszínekből összeállított program.\\"}]}"}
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
      GeminiProgramNarrativeGenerator generator =
          new GeminiProgramNarrativeGenerator(
              new GeminiRecommendationProperties(
                  true,
                  "test-key",
                  "gemini-3.7-flash",
                  "http://127.0.0.1:" + server.getAddress().getPort()));

      Map<String, Narrative> result =
          generator.generate(
              new ProgramRecommendationRequest(
                  480,
                  ProgramDensity.BALANCED,
                  Set.of(InterestType.CULTURE),
                  PhysicalLoad.MODERATE,
                  "hu"),
              List.of(alternative()));

      assertEquals("Kulturális körút", result.get("program-1").title());
      assertTrue(requestBody.get().contains("\"model\":\"gemini-3.7-flash\""));
      assertTrue(requestBody.get().contains("\"mime_type\":\"application/json\""));
      assertTrue(requestBody.get().contains("\"enum\":[\"program-1\"]"));
    } finally {
      server.stop(0);
    }
  }

  private static RecommendationAlternativeResponse alternative() {
    return new RecommendationAlternativeResponse(
        "program-1", "Program", "Leírás", List.of(), 1000, 10, 60, 0, 70, true);
  }
}
