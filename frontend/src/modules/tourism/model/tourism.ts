export type StarTourRouteStatus = 'READY' | 'MISSING' | 'STALE' | 'CALCULATING' | 'FAILED'

export interface TourismImage {
  imageUrl: string
  altText: string
}

export interface StarTourStop {
  slug: string
  name: string
  latitude: number
  longitude: number
  googleMapsUrl: string
  optional: boolean
  visitDurationMinutes: number
}

export interface StarTourTotals {
  travelDistanceMeters: number | null
  travelDurationSeconds: number | null
  visitDurationMinutes: number
  totalDurationSeconds: number | null
  routeDataComplete: boolean
}

export interface PublicStarTour {
  slug: string
  name: string
  shortDescription: string
  detailedDescription: string
  mapColor: string
  tags: string[]
  images: TourismImage[]
  stops: StarTourStop[]
  totals: StarTourTotals
  routeStatus: StarTourRouteStatus
}

export interface PublicAttraction {
  slug: string
  name: string
  shortDescription: string
  detailedDescription: string
  admissionInformation: string | null
  practicalInformation: string | null
  latitude: number
  longitude: number
  googleMapsUrl: string
  recommendedVisitDurationMinutes: number
  collectionSlugs: string[]
}

export interface StarTourRouteLeg {
  order: number
  fromStopIndex: number
  toStopIndex: number
  distanceMeters: number
  durationSeconds: number
  encodedPolyline: string
}

export interface PublicStarTourRoute {
  tourSlug: string
  routeStatus: StarTourRouteStatus
  cached: boolean
  base: { latitude: number; longitude: number }
  stops: Array<{
    waypointIndex: number
    slug: string
    latitude: number
    longitude: number
    optional: boolean
  }>
  legs: StarTourRouteLeg[]
  totalDistanceMeters: number
  totalDurationSeconds: number
  failureReason: string | null
  retryAfter: string | null
}

export type ProgramInterest = 'HISTORY' | 'NATURE' | 'CULTURE' | 'FAMILY' | 'ACTIVE'
export type ProgramDensity = 'RELAXED' | 'BALANCED' | 'INTENSIVE'
export type ProgramPhysicalLoad = 'EASY' | 'MODERATE' | 'HARD'

export interface ProgramRecommendationRequest {
  availableMinutes: number
  density: ProgramDensity
  interests: ProgramInterest[]
  physicalLoad: ProgramPhysicalLoad
  guestPrompt?: string
  language: 'hu' | 'ro' | 'en'
}

export interface ProgramRecommendationStop {
  slug: string
  name: string
  shortDescription: string
  googleMapsUrl: string
  visitDurationMinutes: number
  physicalLoad: ProgramPhysicalLoad
  aiPreferenceScore: number | null
  aiPreferenceReason: string | null
}

export interface ProgramRecommendationAlternative {
  id: string
  title: string
  summary: string
  stops: ProgramRecommendationStop[]
  travelDistanceMeters: number
  travelDurationMinutes: number
  visitDurationMinutes: number
  breakDurationMinutes: number
  totalDurationMinutes: number
  exactRoute: boolean
}

export interface ProgramRecommendationResponse {
  routeBase: {
    slug: string
    name: string
    latitude: number
    longitude: number
  }
  alternatives: ProgramRecommendationAlternative[]
  aiEnhanced: boolean
}
