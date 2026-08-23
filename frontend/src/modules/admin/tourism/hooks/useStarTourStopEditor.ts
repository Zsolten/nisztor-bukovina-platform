import { useMemo, useState } from 'react'
import {
  fetchStarTourStopPlan,
  saveStarTourStopPlan,
  type AdminAttraction,
  type AdminStarTour,
  type AdminStarTourStop,
  type AdminStarTourStopPlan,
} from '../../api/adminTourism'
import type { AuthorizedFetch } from '../../auth/adminAuthContext'
import { huAttraction } from '../model/adminTourismPresentation'

interface UseStarTourStopEditorOptions {
  authorizedFetch: AuthorizedFetch
  attractions: AdminAttraction[]
  onError: (message: string) => void
  onPlanSaved: (plan: AdminStarTourStopPlan) => void
}

export function useStarTourStopEditor({
  authorizedFetch,
  attractions,
  onError,
  onPlanSaved,
}: UseStarTourStopEditorOptions) {
  const [plan, setPlan] = useState<AdminStarTourStopPlan | null>(null)
  const [tour, setTour] = useState<AdminStarTour | null>(null)
  const [attractionToAdd, setAttractionToAdd] = useState('')
  const [saving, setSaving] = useState(false)

  const availableAttractions = useMemo(
    () =>
      plan
        ? attractions.filter((attraction) => !plan.assignedAttractionIds.includes(attraction.id))
        : [],
    [attractions, plan],
  )

  function close() {
    setPlan(null)
    setTour(null)
    setAttractionToAdd('')
  }

  function reportDuplicateStop() {
    close()
    onError('A kiválasztott látnivaló már szerepel ebben a túrában.')
  }

  async function open(item: AdminStarTour) {
    onError('')
    try {
      const nextPlan = await fetchStarTourStopPlan(authorizedFetch, item.id)
      setPlan(nextPlan)
      setTour(item)
      setAttractionToAdd('')
    } catch (reason) {
      onError(reason instanceof Error ? reason.message : 'A megállók betöltése nem sikerült')
    }
  }

  async function saveStops(stops: AdminStarTourStop[], clearAttractionSelection = false) {
    if (!plan || !tour) return
    setSaving(true)
    onError('')
    try {
      const saved = await saveStarTourStopPlan(
        authorizedFetch,
        plan.tourId,
        stops.map(({ attractionId, plannedVisitDurationMinutes }) => ({
          attractionId,
          plannedVisitDurationMinutes,
        })),
      )
      setPlan(saved)
      setTour((current) =>
        current ? { ...current, published: saved.published, totals: saved.totals } : current,
      )
      onPlanSaved(saved)
      if (clearAttractionSelection) setAttractionToAdd('')
    } catch (reason) {
      const message = reason instanceof Error ? reason.message : 'A megállók mentése nem sikerült'
      if (
        message === 'INVALID_STAR_TOUR_STOPS' ||
        message === 'ATTRACTION_ALREADY_ASSIGNED_AS_OPTIONAL_STOP'
      ) {
        reportDuplicateStop()
      } else {
        onError(message)
      }
    } finally {
      setSaving(false)
    }
  }

  function moveStop(index: number, direction: -1 | 1) {
    if (!plan) return
    const targetIndex = index + direction
    if (targetIndex < 0 || targetIndex >= plan.stops.length) return
    const next = [...plan.stops]
    ;[next[index], next[targetIndex]] = [next[targetIndex], next[index]]
    void saveStops(next)
  }

  function removeStop(index: number) {
    if (!plan) return
    void saveStops(plan.stops.filter((_, candidateIndex) => candidateIndex !== index))
  }

  function addStop() {
    if (!plan || !attractionToAdd) return
    if (plan.assignedAttractionIds.includes(attractionToAdd)) {
      reportDuplicateStop()
      return
    }
    const attraction = attractions.find((item) => item.id === attractionToAdd)
    if (!attraction) return
    void saveStops(
      [
        ...plan.stops,
        {
          attractionId: attraction.id,
          slug: attraction.slug,
          name: huAttraction(attraction).name,
          recommendedVisitDurationMinutes: attraction.recommendedVisitDurationMinutes,
          plannedVisitDurationMinutes: null,
          effectiveVisitDurationMinutes: attraction.recommendedVisitDurationMinutes,
        },
      ],
      true,
    )
  }

  function updateStopDuration(index: number, value: string) {
    if (!plan) return
    const next = plan.stops.map((stop, candidateIndex) =>
      candidateIndex === index
        ? { ...stop, plannedVisitDurationMinutes: value ? Number(value) : null }
        : stop,
    )
    void saveStops(next)
  }

  return {
    addStop,
    attractionToAdd,
    availableAttractions,
    close,
    moveStop,
    open,
    plan,
    removeStop,
    saving,
    setAttractionToAdd,
    tour,
    updateStopDuration,
  }
}
