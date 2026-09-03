package com.bukovina.platform.tourism.recommendation.service;

import com.bukovina.platform.tourism.recommendation.dao.ProgramRecommendationDao;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationRequest;
import com.bukovina.platform.tourism.recommendation.dto.ProgramRecommendationResponse;
import com.bukovina.platform.tourism.recommendation.dto.RecommendationAlternativeResponse;
import com.bukovina.platform.tourism.recommendation.dto.RecommendationRouteBaseResponse;
import com.bukovina.platform.tourism.recommendation.dto.RecommendationStopResponse;
import com.bukovina.platform.tourism.recommendation.model.InterestType;
import com.bukovina.platform.tourism.recommendation.model.RecommendationCandidate;
import com.bukovina.platform.tourism.recommendation.model.RecommendationRouteBase;
import com.bukovina.platform.tourism.routing.model.RouteLeg;
import com.bukovina.platform.tourism.routing.model.RoutePoint;
import com.bukovina.platform.tourism.routing.port.DrivingRouteProvider;
import com.bukovina.platform.tourism.routing.ratelimit.StarTourRouteRateLimiter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class ProgramRecommendationService {
  private static final double EARTH_RADIUS_METERS = 6_371_000;
  private static final double ROAD_DISTANCE_FACTOR = 1.3;
  private static final double ESTIMATED_DRIVING_METERS_PER_MINUTE = 700;
  private static final int MAX_ROUTE_CALCULATIONS = 8;

  private final ProgramRecommendationDao dao;
  private final DrivingRouteProvider routeProvider;
  private final StarTourRouteRateLimiter rateLimiter;
  private final ProgramCandidateScorer candidateScorer;

  public ProgramRecommendationService(
      ProgramRecommendationDao dao,
      DrivingRouteProvider routeProvider,
      StarTourRouteRateLimiter rateLimiter,
      ProgramCandidateScorer candidateScorer) {
    this.dao = dao;
    this.routeProvider = routeProvider;
    this.rateLimiter = rateLimiter;
    this.candidateScorer = candidateScorer;
  }

  public ProgramRecommendationResponse recommend(
      ProgramRecommendationRequest request, String clientIp) {
    RecommendationRouteBase base = dao.findActiveBase(request.language());
    List<RecommendationCandidate> filteredCandidates =
        dao.findCandidates(request.language()).stream()
            .filter(candidate -> request.physicalLoad().allows(candidate.physicalLoad()))
            .filter(candidate -> intersects(candidate.interests(), request.interests()))
            .toList();

    if (filteredCandidates.isEmpty()) {
      return response(base, List.of(), false);
    }

    rateLimiter.consumeCalculation(clientIp);
    Map<String, ProgramCandidateScorer.CandidateScore> candidateScores =
        candidateScorer.score(request, filteredCandidates);
    List<RecommendationCandidate> candidates =
        filteredCandidates.stream().sorted(candidateOrder(request, candidateScores)).toList();
    List<List<RecommendationCandidate>> plans =
        buildPlans(base, candidates, request, candidateScores);
    List<RecommendationAlternativeResponse> alternatives = new ArrayList<>();
    int calculations = 0;
    for (List<RecommendationCandidate> plan : plans) {
      if (alternatives.size() == 3 || calculations == MAX_ROUTE_CALCULATIONS) {
        break;
      }
      calculations++;
      RouteTotals route = routeTotals(base, plan);
      int visitMinutes =
          plan.stream().mapToInt(RecommendationCandidate::visitDurationMinutes).sum();
      int breakMinutes = request.density().breakMinutes(plan.size());
      int totalMinutes = route.durationMinutes() + visitMinutes + breakMinutes;
      if (totalMinutes > request.availableMinutes()) {
        continue;
      }
      alternatives.add(
          alternative(
              "program-" + (alternatives.size() + 1),
              request.language(),
              plan,
              route,
              visitMinutes,
              breakMinutes,
              totalMinutes,
              candidateScores));
    }
    return response(base, alternatives, !candidateScores.isEmpty());
  }

  private List<List<RecommendationCandidate>> buildPlans(
      RecommendationRouteBase base,
      List<RecommendationCandidate> candidates,
      ProgramRecommendationRequest request,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    Map<String, List<RecommendationCandidate>> uniquePlans = new LinkedHashMap<>();
    for (RecommendationCandidate seed : candidates) {
      List<RecommendationCandidate> plan = new ArrayList<>();
      plan.add(seed);
      Set<String> used = new HashSet<>();
      used.add(seed.slug());
      while (plan.size() < request.density().maximumStops()) {
        RecommendationCandidate next =
            candidates.stream()
                .filter(candidate -> !used.contains(candidate.slug()))
                .filter(
                    candidate -> {
                      List<RecommendationCandidate> expanded = new ArrayList<>(plan);
                      expanded.add(candidate);
                      int visits =
                          expanded.stream()
                              .mapToInt(RecommendationCandidate::visitDurationMinutes)
                              .sum();
                      return estimate(base, expanded).durationMinutes()
                              + visits
                              + request.density().breakMinutes(expanded.size())
                          <= request.availableMinutes();
                    })
                .min(
                    Comparator.<RecommendationCandidate>comparingInt(
                            candidate -> candidateScore(candidate, candidateScores))
                        .reversed()
                        .thenComparingDouble(
                            candidate ->
                                distanceMeters(plan.getLast(), candidate)
                                    - interestMatchCount(candidate, request.interests()) * 15_000)
                        .thenComparing(RecommendationCandidate::slug))
                .orElse(null);
        if (next == null) {
          break;
        }
        plan.add(next);
        used.add(next.slug());
      }
      String key =
          plan.stream().map(RecommendationCandidate::slug).sorted().reduce("", String::concat);
      uniquePlans.putIfAbsent(key, List.copyOf(plan));
    }
    return uniquePlans.values().stream()
        .sorted(
            Comparator.<List<RecommendationCandidate>>comparingInt(
                    plan -> totalCandidateScore(plan, candidateScores))
                .reversed()
                .thenComparing(
                    Comparator.<List<RecommendationCandidate>>comparingInt(List::size).reversed())
                .thenComparing(
                    plan -> plan.stream().map(RecommendationCandidate::slug).toList().toString()))
        .toList();
  }

  private RouteTotals routeTotals(
      RecommendationRouteBase base, List<RecommendationCandidate> stops) {
    try {
      List<RouteLeg> legs =
          routeProvider.calculate(
              new RoutePoint(base.latitude(), base.longitude()),
              stops.stream()
                  .map(stop -> new RoutePoint(stop.latitude(), stop.longitude()))
                  .toList(),
              new RoutePoint(base.latitude(), base.longitude()));
      if (legs.size() != stops.size() + 1) {
        throw new IllegalStateException("PROGRAM_RECOMMENDATION_INVALID_ROUTE");
      }
      return new RouteTotals(
          legs.stream().mapToInt(RouteLeg::distanceMeters).sum(),
          secondsToMinutes(legs.stream().mapToInt(RouteLeg::durationSeconds).sum()),
          true);
    } catch (RuntimeException ignored) {
      return estimate(base, stops);
    }
  }

  private RouteTotals estimate(RecommendationRouteBase base, List<RecommendationCandidate> stops) {
    if (stops.isEmpty()) {
      return new RouteTotals(0, 0, false);
    }
    double distance =
        distanceMeters(
            base.latitude(),
            base.longitude(),
            stops.getFirst().latitude(),
            stops.getFirst().longitude());
    for (int index = 0; index < stops.size() - 1; index++) {
      distance += distanceMeters(stops.get(index), stops.get(index + 1));
    }
    RecommendationCandidate last = stops.getLast();
    distance +=
        distanceMeters(last.latitude(), last.longitude(), base.latitude(), base.longitude());
    int roadDistance = (int) Math.round(distance * ROAD_DISTANCE_FACTOR);
    return new RouteTotals(
        roadDistance,
        Math.max(1, (int) Math.ceil(roadDistance / ESTIMATED_DRIVING_METERS_PER_MINUTE)),
        false);
  }

  private static Comparator<RecommendationCandidate> candidateOrder(
      ProgramRecommendationRequest request,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    return Comparator.<RecommendationCandidate>comparingInt(
            candidate -> candidateScore(candidate, candidateScores))
        .reversed()
        .thenComparing(
            Comparator.<RecommendationCandidate>comparingInt(
                    candidate -> interestMatchCount(candidate, request.interests()))
                .reversed())
        .thenComparingInt(RecommendationCandidate::visitDurationMinutes)
        .thenComparing(RecommendationCandidate::slug);
  }

  private static RecommendationAlternativeResponse alternative(
      String id,
      String language,
      List<RecommendationCandidate> plan,
      RouteTotals route,
      int visitMinutes,
      int breakMinutes,
      int totalMinutes,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    return new RecommendationAlternativeResponse(
        id,
        defaultTitle(language, plan.size()),
        defaultSummary(language, plan, route.exact()),
        plan.stream()
            .map(
                stop ->
                    new RecommendationStopResponse(
                        stop.slug(),
                        stop.name(),
                        stop.shortDescription(),
                        stop.googleMapsUrl(),
                        stop.visitDurationMinutes(),
                        stop.physicalLoad(),
                        scoreValue(stop, candidateScores),
                        scoreReason(stop, candidateScores)))
            .toList(),
        route.distanceMeters(),
        route.durationMinutes(),
        visitMinutes,
        breakMinutes,
        totalMinutes,
        route.exact());
  }

  private static ProgramRecommendationResponse response(
      RecommendationRouteBase base,
      List<RecommendationAlternativeResponse> alternatives,
      boolean aiEnhanced) {
    return new ProgramRecommendationResponse(
        new RecommendationRouteBaseResponse(
            base.slug(), base.name(), base.latitude(), base.longitude()),
        alternatives,
        aiEnhanced);
  }

  private static int interestMatchCount(
      RecommendationCandidate candidate, Set<InterestType> requested) {
    return (int) candidate.interests().stream().filter(requested::contains).count();
  }

  private static int candidateScore(
      RecommendationCandidate candidate,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    ProgramCandidateScorer.CandidateScore score = candidateScores.get(candidate.slug());
    return score == null ? 0 : score.value();
  }

  private static Integer scoreValue(
      RecommendationCandidate candidate,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    ProgramCandidateScorer.CandidateScore score = candidateScores.get(candidate.slug());
    return score == null ? null : score.value();
  }

  private static String scoreReason(
      RecommendationCandidate candidate,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    ProgramCandidateScorer.CandidateScore score = candidateScores.get(candidate.slug());
    return score == null ? null : score.reason();
  }

  private static int totalCandidateScore(
      List<RecommendationCandidate> plan,
      Map<String, ProgramCandidateScorer.CandidateScore> candidateScores) {
    return plan.stream().mapToInt(candidate -> candidateScore(candidate, candidateScores)).sum();
  }

  private static boolean intersects(Set<InterestType> first, Set<InterestType> second) {
    return first.stream().anyMatch(second::contains);
  }

  private static double distanceMeters(
      RecommendationCandidate first, RecommendationCandidate second) {
    return distanceMeters(
        first.latitude(), first.longitude(), second.latitude(), second.longitude());
  }

  private static double distanceMeters(
      BigDecimal firstLatitude,
      BigDecimal firstLongitude,
      BigDecimal secondLatitude,
      BigDecimal secondLongitude) {
    double latitudeDelta =
        Math.toRadians(secondLatitude.doubleValue() - firstLatitude.doubleValue());
    double longitudeDelta =
        Math.toRadians(secondLongitude.doubleValue() - firstLongitude.doubleValue());
    double first = Math.toRadians(firstLatitude.doubleValue());
    double second = Math.toRadians(secondLatitude.doubleValue());
    double value =
        Math.sin(latitudeDelta / 2) * Math.sin(latitudeDelta / 2)
            + Math.cos(first)
                * Math.cos(second)
                * Math.sin(longitudeDelta / 2)
                * Math.sin(longitudeDelta / 2);
    return EARTH_RADIUS_METERS * 2 * Math.atan2(Math.sqrt(value), Math.sqrt(1 - value));
  }

  private static int secondsToMinutes(int seconds) {
    return Math.max(1, (seconds + 59) / 60);
  }

  private static String defaultTitle(String language, int stopCount) {
    return switch (language) {
      case "ro" -> "Program recomandat cu " + stopCount + " opriri";
      case "en" -> "Recommended program with " + stopCount + " stops";
      default -> stopCount + " megállós ajánlott program";
    };
  }

  private static String defaultSummary(
      String language, List<RecommendationCandidate> plan, boolean exact) {
    String names =
        plan.stream().map(RecommendationCandidate::name).reduce((a, b) -> a + ", " + b).orElse("");
    return switch (language) {
      case "ro" ->
          "Un circuit de la pensiune și înapoi, cu următoarele opriri: "
              + names
              + (exact
                  ? ". Durata traseului a fost calculată cu Google Routes."
                  : ". Durata traseului este estimată.");
      case "en" ->
          "A round trip from the guesthouse with these stops: "
              + names
              + (exact
                  ? ". Travel time was calculated with Google Routes."
                  : ". Travel time is estimated.");
      default ->
          "A panziótól induló és oda visszatérő körút ezekkel a megállókkal: "
              + names
              + (exact
                  ? ". A menetidőt a Google Routes számította ki."
                  : ". A menetidő becsült érték.");
    };
  }

  private record RouteTotals(int distanceMeters, int durationMinutes, boolean exact) {}
}
