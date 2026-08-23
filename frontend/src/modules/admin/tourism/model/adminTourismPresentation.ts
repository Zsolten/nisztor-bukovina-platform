import type {
  AttractionTranslation,
  AttractionUpdate,
  StarTourRouteStatus,
  StarTourTranslation,
  StarTourUpdate,
} from '../../api/adminTourism'

export const emptyAttraction = (): AttractionUpdate => ({
  slug: '',
  latitude: 45.5,
  longitude: 23.2,
  googleMapsUrl: '',
  recommendedVisitDurationMinutes: 60,
  active: true,
  collectionSlugs: [],
  translations: [
    {
      language: 'hu',
      name: '',
      shortDescription: '',
      detailedDescription: '',
      admissionInformation: '',
      practicalInformation: '',
    },
  ],
})

export const emptyTour = (): StarTourUpdate => ({
  slug: '',
  mapColor: '#3A6B5C',
  published: false,
  active: true,
  tags: [],
  images: [],
  translations: [{ language: 'hu', name: '', shortDescription: '', detailedDescription: '' }],
})

export function huAttraction(item: AttractionUpdate): AttractionTranslation {
  return (
    item.translations.find((translation) => translation.language === 'hu') ??
    emptyAttraction().translations[0]
  )
}

export function huTour(item: StarTourUpdate): StarTourTranslation {
  return (
    item.translations.find((translation) => translation.language === 'hu') ??
    emptyTour().translations[0]
  )
}

export function formatDuration(minutes: number) {
  const roundedMinutes = Math.round(minutes)
  const hours = Math.floor(roundedMinutes / 60)
  const remainingMinutes = roundedMinutes % 60
  if (hours === 0) return `${remainingMinutes} perc`
  if (remainingMinutes === 0) return `${hours} óra`
  return `${hours} óra ${remainingMinutes} perc`
}

export function formatDistance(distanceMeters: number | null) {
  if (distanceMeters === null) return 'Nincs adat'
  return `${(distanceMeters / 1000).toLocaleString('hu-HU', { maximumFractionDigits: 1 })} km`
}

export function routeStatusLabel(status: StarTourRouteStatus) {
  return {
    READY: 'Útvonal kész',
    MISSING: 'Nincs útvonal',
    STALE: 'Újraszámítás szükséges',
    CALCULATING: 'Számítás folyamatban',
    FAILED: 'Útvonalhiba',
  }[status]
}

export function routeStatusVariant(status: StarTourRouteStatus) {
  return {
    READY: 'success',
    MISSING: 'secondary',
    STALE: 'warning',
    CALCULATING: 'info',
    FAILED: 'danger',
  }[status]
}

export function routeStatusMessage(status: StarTourRouteStatus, failureReason?: string | null) {
  if (status === 'READY') return 'Az útvonal kiszámolva és kirajzolható.'
  if (status === 'MISSING') return 'A túra mentve, de nincs elegendő aktív megálló az útvonalhoz.'
  if (status === 'CALCULATING') return 'Az útvonal számítása folyamatban van.'
  if (status === 'STALE') return 'A túra mentve, az útvonal újraszámítása szükséges.'
  return `A túra mentve, de az útvonal nem rajzolható ki${failureReason ? `: ${failureReason}` : '.'}`
}
