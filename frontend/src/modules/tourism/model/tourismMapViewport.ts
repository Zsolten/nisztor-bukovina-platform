import type { PublicAttraction, PublicStarTourRoute } from '@/modules/tourism/model/tourism'

const DEFAULT_MINIMUM_LATITUDE_SPAN = 0.04
const DESKTOP_ROUTE_MINIMUM_LATITUDE_SPAN = 0.5

export function getMinimumMapLatitudeSpan(
  compactViewport: boolean,
  selectedRoute: PublicStarTourRoute | null,
) {
  return selectedRoute && !compactViewport
    ? DESKTOP_ROUTE_MINIMUM_LATITUDE_SPAN
    : DEFAULT_MINIMUM_LATITUDE_SPAN
}

export function getMapFitPadding(compactViewport: boolean): number | google.maps.Padding {
  if (compactViewport) return 72

  return {
    top: 144,
    right: 80,
    bottom: 80,
    left: 80,
  }
}

export function getMapViewportLocations(
  selectedRoute: PublicStarTourRoute | null,
  attractions: PublicAttraction[],
) {
  if (selectedRoute) {
    return [
      { lat: selectedRoute.base.latitude, lng: selectedRoute.base.longitude },
      ...selectedRoute.stops.map((stop) => ({ lat: stop.latitude, lng: stop.longitude })),
    ]
  }

  return attractions.map((attraction) => ({ lat: attraction.latitude, lng: attraction.longitude }))
}
