package com.bukovina.platform.tourism.routing.port;

import com.bukovina.platform.tourism.routing.model.AttractionPoint;
import com.bukovina.platform.tourism.routing.model.MatrixElement;
import java.util.List;

/** Outbound port for calculating driving distances between attraction pairs. */
public interface DrivingDistanceProvider {
  List<MatrixElement> calculate(List<AttractionPoint> origins, List<AttractionPoint> destinations);
}
