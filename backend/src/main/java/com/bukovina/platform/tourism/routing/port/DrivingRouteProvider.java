package com.bukovina.platform.tourism.routing.port;

import com.bukovina.platform.tourism.routing.model.RouteLeg;
import com.bukovina.platform.tourism.routing.model.RoutePoint;
import java.util.List;

/** Outbound port for retrieving the driving geometry of an ordered round trip. */
public interface DrivingRouteProvider {
  List<RouteLeg> calculate(
      RoutePoint origin, List<RoutePoint> intermediates, RoutePoint destination);
}
