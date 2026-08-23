import { useEffect, useState } from 'react'
import { Alert, Spinner, Tab, Tabs } from 'react-bootstrap'
import {
  fetchAttractions,
  fetchStarTours,
  recalculateStarTourRoute,
  saveAttraction,
  saveStarTour,
  type AdminAttraction,
  type AdminStarTour,
  type AttractionUpdate,
  type StarTourUpdate,
} from '../api/adminTourism'
import { useAdminAuth } from '../auth/adminAuthContext'
import AttractionCatalogue from './components/AttractionCatalogue'
import AttractionEditorModal from './components/AttractionEditorModal'
import StarTourCatalogue from './components/StarTourCatalogue'
import StarTourEditorModal from './components/StarTourEditorModal'
import StarTourStopEditorModal from './components/StarTourStopEditorModal'
import { useStarTourStopEditor } from './hooks/useStarTourStopEditor'
import { emptyAttraction, emptyTour, routeStatusMessage } from './model/adminTourismPresentation'

export default function AdminTourismPage() {
  const { authorizedFetch } = useAdminAuth()
  const [attractions, setAttractions] = useState<AdminAttraction[]>([])
  const [tours, setTours] = useState<AdminStarTour[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [attractionDraft, setAttractionDraft] = useState<AttractionUpdate | null>(null)
  const [attractionId, setAttractionId] = useState<string>()
  const [tourDraft, setTourDraft] = useState<StarTourUpdate | null>(null)
  const [tourId, setTourId] = useState<string>()
  const [saving, setSaving] = useState(false)
  const [recalculatingTourId, setRecalculatingTourId] = useState<string>()

  const stopEditor = useStarTourStopEditor({
    authorizedFetch,
    attractions,
    onError: setError,
    onPlanSaved: (plan) =>
      setTours((current) =>
        current.map((tour) =>
          tour.id === plan.tourId
            ? { ...tour, published: plan.published, totals: plan.totals }
            : tour,
        ),
      ),
  })

  useEffect(() => {
    const controller = new AbortController()
    Promise.all([
      fetchAttractions(authorizedFetch, controller.signal),
      fetchStarTours(authorizedFetch, controller.signal),
    ])
      .then(([nextAttractions, nextTours]) => {
        setAttractions(nextAttractions)
        setTours(nextTours)
      })
      .catch((reason: unknown) => {
        if (!controller.signal.aborted) {
          setError(reason instanceof Error ? reason.message : 'Betöltési hiba')
        }
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [authorizedFetch])

  function editAttraction(item?: AdminAttraction) {
    setAttractionId(item?.id)
    setAttractionDraft(item ? { ...item } : emptyAttraction())
    setError('')
    setSuccess('')
  }

  function editTour(item?: AdminStarTour) {
    setTourId(item?.id)
    setTourDraft(item ? { ...item } : emptyTour())
    setError('')
    setSuccess('')
  }

  async function submitAttraction() {
    if (!attractionDraft) return
    setSaving(true)
    setError('')
    setSuccess('')
    try {
      const saved = await saveAttraction(authorizedFetch, attractionDraft, attractionId)
      setAttractions((current) => [saved, ...current.filter((item) => item.id !== saved.id)])
      setAttractionDraft(null)
      if (saved.distanceCalculation) {
        const { total, successful, failed } = saved.distanceCalculation
        setSuccess(
          failed === 0
            ? `Látnivaló mentve, ${successful}/${total} távolságpár kiszámolva.`
            : `Látnivaló mentve. ${successful}/${total} távolságpár elkészült, ${failed} számítás sikertelen.`,
        )
      } else {
        setSuccess('Látnivaló mentve.')
      }
    } catch (reason) {
      const message = reason instanceof Error ? reason.message : 'Mentési hiba'
      if (message === 'ATTRACTION_SLUG_EXISTS') {
        setAttractionDraft(null)
        setAttractionId(undefined)
        setError('Már létezik látnivaló ezzel az azonosítóval.')
      } else {
        setError(message)
      }
    } finally {
      setSaving(false)
    }
  }

  async function submitTour() {
    if (!tourDraft) return
    setSaving(true)
    setError('')
    setSuccess('')
    try {
      const saved = await saveStarTour(authorizedFetch, tourDraft, tourId)
      setTours((current) => [saved, ...current.filter((item) => item.id !== saved.id)])
      setTourDraft(null)
      setSuccess(
        `Csillagtúra mentve. ${routeStatusMessage(saved.routeStatus, saved.routeFailureReason)}`,
      )
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Mentési hiba')
    } finally {
      setSaving(false)
    }
  }

  async function toggleAttraction(item: AdminAttraction) {
    const saved = await saveAttraction(authorizedFetch, { ...item, active: !item.active }, item.id)
    setAttractions((current) =>
      current.map((candidate) => (candidate.id === saved.id ? saved : candidate)),
    )
  }

  async function toggleTour(item: AdminStarTour) {
    const saved = await saveStarTour(authorizedFetch, { ...item, active: !item.active }, item.id)
    setTours((current) =>
      current.map((candidate) => (candidate.id === saved.id ? saved : candidate)),
    )
  }

  async function recalculateTour(item: AdminStarTour) {
    setRecalculatingTourId(item.id)
    setError('')
    setSuccess('')
    try {
      const saved = await recalculateStarTourRoute(authorizedFetch, item.id)
      setTours((current) =>
        current.map((candidate) => (candidate.id === saved.id ? saved : candidate)),
      )
      setSuccess(routeStatusMessage(saved.routeStatus, saved.routeFailureReason))
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'Útvonalszámítási hiba')
    } finally {
      setRecalculatingTourId(undefined)
    }
  }

  function editTourStops(item: AdminStarTour) {
    setSuccess('')
    void stopEditor.open(item)
  }

  return (
    <section className="admin-tourism-page">
      <header className="admin-tourism-header">
        <div>
          <p className="admin-eyebrow">Turisztikai katalógus</p>
          <h1>Csillagtúrák és látnivalók</h1>
          <p>
            A magyar tartalom most szerkeszthető; a háttér készen áll a román és angol fordításokra.
          </p>
        </div>
      </header>

      {error && <Alert variant="danger">{error}</Alert>}
      {success && <Alert variant="success">{success}</Alert>}
      {loading ? (
        <div className="admin-tourism-loading">
          <Spinner animation="border" /> Betöltés…
        </div>
      ) : (
        <Tabs defaultActiveKey="attractions" className="admin-tourism-tabs">
          <Tab eventKey="attractions" title={`Látnivalók (${attractions.length})`}>
            <AttractionCatalogue
              attractions={attractions}
              onAdd={() => editAttraction()}
              onEdit={editAttraction}
              onToggle={(item) => void toggleAttraction(item)}
            />
          </Tab>
          <Tab eventKey="tours" title={`Csillagtúrák (${tours.length})`}>
            <StarTourCatalogue
              tours={tours}
              recalculatingTourId={recalculatingTourId}
              onAdd={() => editTour()}
              onEdit={editTour}
              onEditStops={editTourStops}
              onRecalculate={(item) => void recalculateTour(item)}
              onToggle={(item) => void toggleTour(item)}
            />
          </Tab>
        </Tabs>
      )}

      <AttractionEditorModal
        draft={attractionDraft}
        editing={Boolean(attractionId)}
        saving={saving}
        onChange={setAttractionDraft}
        onClose={() => setAttractionDraft(null)}
        onSubmit={() => void submitAttraction()}
      />
      <StarTourEditorModal
        draft={tourDraft}
        editing={Boolean(tourId)}
        saving={saving}
        onChange={setTourDraft}
        onClose={() => setTourDraft(null)}
        onSubmit={() => void submitTour()}
      />
      <StarTourStopEditorModal
        plan={stopEditor.plan}
        tour={stopEditor.tour}
        availableAttractions={stopEditor.availableAttractions}
        attractionToAdd={stopEditor.attractionToAdd}
        saving={stopEditor.saving}
        onAdd={stopEditor.addStop}
        onAttractionChange={stopEditor.setAttractionToAdd}
        onClose={stopEditor.close}
        onDurationChange={stopEditor.updateStopDuration}
        onMove={stopEditor.moveStop}
        onRemove={stopEditor.removeStop}
      />
    </section>
  )
}
