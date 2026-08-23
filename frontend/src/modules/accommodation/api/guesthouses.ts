import type { Language } from '@/i18n/languages'
import type { GuesthouseDetail, GuesthouseSummary } from '../model/guesthouse'

async function getJson<T>(path: string, signal?: AbortSignal): Promise<T> {
  const response = await fetch(path, {
    headers: { Accept: 'application/json' },
    signal,
  })

  if (!response.ok) {
    throw new Error(`Guesthouse API request failed with status ${response.status}`)
  }

  return (await response.json()) as T
}

export function fetchGuesthouses(language: Language, signal?: AbortSignal) {
  return getJson<GuesthouseSummary[]>(`/api/guesthouses?lang=${language}`, signal)
}

export function fetchGuesthouse(slug: string, language: Language, signal?: AbortSignal) {
  return getJson<GuesthouseDetail>(
    `/api/guesthouses/${encodeURIComponent(slug)}?lang=${language}`,
    signal,
  )
}
