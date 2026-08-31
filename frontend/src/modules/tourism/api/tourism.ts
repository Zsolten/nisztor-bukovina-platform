import type { Language } from '@/i18n/languages'
import type {
  ProgramRecommendationRequest,
  ProgramRecommendationResponse,
  PublicAttraction,
  PublicStarTour,
  PublicStarTourRoute,
} from '../model/tourism'

async function request<T>(path: string, signal?: AbortSignal): Promise<T> {
  const response = await fetch(path, {
    headers: { Accept: 'application/json' },
    signal,
  })

  if (!response.ok) {
    throw new Error(`TOURISM_REQUEST_FAILED_${response.status}`)
  }

  return response.json() as Promise<T>
}

export function listPublicStarTours(language: Language, signal?: AbortSignal) {
  return request<PublicStarTour[]>(
    `/api/tourism/star-tours?lang=${encodeURIComponent(language)}`,
    signal,
  )
}

/** Loads only routes already cached by the server; this endpoint never calculates a Google route. */
export function listPublicCachedStarTourRoutes(signal?: AbortSignal) {
  return request<PublicStarTourRoute[]>('/api/tourism/star-tours/routes', signal)
}

export function getPublicStarTour(slug: string, language: Language, signal?: AbortSignal) {
  return request<PublicStarTour>(
    `/api/tourism/star-tours/${encodeURIComponent(slug)}?lang=${encodeURIComponent(language)}`,
    signal,
  )
}

export function listPublicAttractions(language: Language, signal?: AbortSignal) {
  return request<PublicAttraction[]>(
    `/api/tourism/attractions?lang=${encodeURIComponent(language)}`,
    signal,
  )
}

export function getPublicStarTourRoute(slug: string, signal?: AbortSignal) {
  return request<PublicStarTourRoute>(
    `/api/tourism/star-tours/${encodeURIComponent(slug)}/route`,
    signal,
  )
}

export async function createProgramRecommendation(
  recommendation: ProgramRecommendationRequest,
  signal?: AbortSignal,
) {
  const response = await fetch('/api/tourism/program-recommendations', {
    method: 'POST',
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(recommendation),
    signal,
  })
  if (!response.ok) {
    throw new Error(`PROGRAM_RECOMMENDATION_FAILED_${response.status}`)
  }
  return response.json() as Promise<ProgramRecommendationResponse>
}
