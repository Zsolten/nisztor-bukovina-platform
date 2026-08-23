import { ChevronDown, ChevronUp, Clock3, Plus, Route, Trash2 } from 'lucide-react'
import { Alert, Button, Form, Modal } from 'react-bootstrap'
import type { AdminAttraction, AdminStarTour, AdminStarTourStopPlan } from '../../api/adminTourism'
import {
  formatDistance,
  formatDuration,
  huAttraction,
  huTour,
} from '../model/adminTourismPresentation'

interface StarTourStopEditorModalProps {
  plan: AdminStarTourStopPlan | null
  tour: AdminStarTour | null
  availableAttractions: AdminAttraction[]
  attractionToAdd: string
  saving: boolean
  onAdd: () => void
  onAttractionChange: (attractionId: string) => void
  onClose: () => void
  onDurationChange: (index: number, value: string) => void
  onMove: (index: number, direction: -1 | 1) => void
  onRemove: (index: number) => void
}

export default function StarTourStopEditorModal({
  plan,
  tour,
  availableAttractions,
  attractionToAdd,
  saving,
  onAdd,
  onAttractionChange,
  onClose,
  onDurationChange,
  onMove,
  onRemove,
}: StarTourStopEditorModalProps) {
  return (
    <Modal show={Boolean(plan && tour)} onHide={() => !saving && onClose()} size="xl">
      <Modal.Header closeButton>
        <Modal.Title>Megállók és időterv: {tour ? huTour(tour).name : ''}</Modal.Title>
      </Modal.Header>
      {plan && (
        <Modal.Body className="admin-tour-stop-editor">
          <section className="admin-tour-stop-list">
            <div className="admin-tour-stop-heading">
              <div>
                <p className="admin-eyebrow">Fő útvonal</p>
                <h3>Megállók sorrendje</h3>
              </div>
              <span>{plan.stops.length} megálló</span>
            </div>

            <div className="admin-tour-stop-add">
              <Form.Select
                aria-label="Látnivaló hozzáadása"
                value={attractionToAdd}
                disabled={saving || availableAttractions.length === 0}
                onChange={(event) => onAttractionChange(event.target.value)}
              >
                <option value="">Látnivaló hozzáadása...</option>
                {availableAttractions.map((attraction) => (
                  <option key={attraction.id} value={attraction.id}>
                    {huAttraction(attraction).name}
                  </option>
                ))}
              </Form.Select>
              <Button
                aria-label="Látnivaló hozzáadása"
                disabled={saving || !attractionToAdd}
                onClick={onAdd}
              >
                <Plus size={17} /> Hozzáadás
              </Button>
            </div>

            {plan.stops.length === 0 ? (
              <Alert variant="light" className="mb-0">
                Adj hozzá legalább egy fő megállót az útvonalhoz.
              </Alert>
            ) : (
              <ol className="admin-tour-stop-items">
                {plan.stops.map((stop, index) => (
                  <li key={stop.attractionId}>
                    <div className="admin-tour-stop-order">{index + 1}</div>
                    <div className="admin-tour-stop-name">
                      <strong>{stop.name}</strong>
                      <span>Ajánlott: {formatDuration(stop.recommendedVisitDurationMinutes)}</span>
                    </div>
                    <Form.Select
                      aria-label={`${stop.name} látogatási ideje`}
                      value={stop.plannedVisitDurationMinutes ?? ''}
                      disabled={saving}
                      onChange={(event) => onDurationChange(index, event.target.value)}
                    >
                      <option value="">Ajánlott idő</option>
                      {[30, 45, 60, 90, 120, 180, 240].map((minutes) => (
                        <option key={minutes} value={minutes}>
                          {formatDuration(minutes)}
                        </option>
                      ))}
                    </Form.Select>
                    <div className="admin-tour-stop-actions">
                      <Button
                        aria-label={`${stop.name} feljebb`}
                        disabled={saving || index === 0}
                        onClick={() => onMove(index, -1)}
                        size="sm"
                        variant="outline-secondary"
                      >
                        <ChevronUp size={16} />
                      </Button>
                      <Button
                        aria-label={`${stop.name} lejjebb`}
                        disabled={saving || index === plan.stops.length - 1}
                        onClick={() => onMove(index, 1)}
                        size="sm"
                        variant="outline-secondary"
                      >
                        <ChevronDown size={16} />
                      </Button>
                      <Button
                        aria-label={`${stop.name} eltávolítása`}
                        disabled={saving}
                        onClick={() => onRemove(index)}
                        size="sm"
                        variant="outline-danger"
                      >
                        <Trash2 size={16} />
                      </Button>
                    </div>
                  </li>
                ))}
              </ol>
            )}
          </section>

          <aside className="admin-tour-summary" aria-live="polite">
            <p className="admin-eyebrow">Automatikus összesítés</p>
            <h3>Tervezett nap</h3>
            <dl>
              <div>
                <dt>
                  <Route size={16} /> Megállók között
                </dt>
                <dd>
                  {plan.totals.routeDataComplete
                    ? `${formatDistance(plan.totals.travelDistanceMeters)} · ${formatDuration((plan.totals.travelDurationSeconds ?? 0) / 60)}`
                    : 'Nem számolható'}
                </dd>
              </div>
              <div>
                <dt>
                  <Clock3 size={16} /> Látogatások
                </dt>
                <dd>{formatDuration(plan.totals.visitDurationMinutes)}</dd>
              </div>
              <div className="admin-tour-summary-total">
                <dt>Fő útvonal ideje</dt>
                <dd>
                  {plan.totals.totalDurationSeconds === null
                    ? 'Nem számolható'
                    : formatDuration(plan.totals.totalDurationSeconds / 60)}
                </dd>
              </div>
            </dl>

            {!plan.totals.routeDataComplete && (
              <Alert variant="warning">
                A túra jelenleg nem tehető közzé, mert az alábbi fő szakaszokhoz nincs kész
                útvonaladat.
              </Alert>
            )}
            {plan.totals.routeLegs.some((leg) => leg.status !== 'SUCCESS') && (
              <ul className="admin-tour-leg-status">
                {plan.totals.routeLegs
                  .filter((leg) => leg.status !== 'SUCCESS')
                  .map((leg) => (
                    <li key={`${leg.fromSlug}-${leg.toSlug}`}>
                      {leg.fromSlug} → {leg.toSlug}:{' '}
                      {leg.status === 'MISSING' ? 'nincs adat' : 'sikertelen számítás'}
                    </li>
                  ))}
              </ul>
            )}
            {plan.published && plan.totals.routeDataComplete && (
              <Alert variant="success">A közzétett túra útvonaladata teljes.</Alert>
            )}
          </aside>
        </Modal.Body>
      )}
      <Modal.Footer>
        <Button variant="outline-secondary" disabled={saving} onClick={onClose}>
          Bezárás
        </Button>
      </Modal.Footer>
    </Modal>
  )
}
