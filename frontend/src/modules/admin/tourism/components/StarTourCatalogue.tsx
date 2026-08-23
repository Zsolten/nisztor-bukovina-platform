import { Pencil, Route } from 'lucide-react'
import { Alert, Badge, Button, Card, Col, Row } from 'react-bootstrap'
import type { AdminStarTour } from '../../api/adminTourism'
import {
  formatDistance,
  formatDuration,
  huTour,
  routeStatusLabel,
  routeStatusVariant,
} from '../model/adminTourismPresentation'
import CatalogueHeader from './CatalogueHeader'

interface StarTourCatalogueProps {
  tours: AdminStarTour[]
  recalculatingTourId?: string
  onAdd: () => void
  onEdit: (tour: AdminStarTour) => void
  onEditStops: (tour: AdminStarTour) => void
  onRecalculate: (tour: AdminStarTour) => void
  onToggle: (tour: AdminStarTour) => void
}

export default function StarTourCatalogue({
  tours,
  recalculatingTourId,
  onAdd,
  onEdit,
  onEditStops,
  onRecalculate,
  onToggle,
}: StarTourCatalogueProps) {
  return (
    <>
      <CatalogueHeader title="Csillagtúrák" onAdd={onAdd} />
      {tours.length === 0 && (
        <Alert variant="light">
          Még nincs csillagtúra. Hozd létre az első útvonal alapadatait.
        </Alert>
      )}
      <Row className="g-3">
        {tours.map((item) => (
          <Col key={item.id} lg={6} xl={4}>
            <Card className="admin-tourism-card h-100" style={{ borderTopColor: item.mapColor }}>
              <Card.Body
                className="admin-tourism-card-trigger"
                role="button"
                tabIndex={0}
                onClick={() => onEdit(item)}
                onKeyDown={(event) => {
                  if (event.key === 'Enter' || event.key === ' ') {
                    event.preventDefault()
                    onEdit(item)
                  }
                }}
              >
                <div className="admin-tourism-card-heading">
                  <Route aria-hidden="true" style={{ color: item.mapColor }} />
                  <div>
                    <Card.Title>{huTour(item).name}</Card.Title>
                    <code>{item.slug}</code>
                  </div>
                  <Badge bg={item.published && item.active ? 'success' : 'secondary'}>
                    {item.published ? (item.active ? 'Publikus' : 'Inaktív') : 'Vázlat'}
                  </Badge>
                </div>
                <Card.Text>{huTour(item).shortDescription}</Card.Text>
                <small className="admin-tourism-total">
                  {item.totals.routeDataComplete
                    ? `${formatDistance(item.totals.travelDistanceMeters)} · ${formatDuration(item.totals.totalDurationSeconds ? item.totals.totalDurationSeconds / 60 : 0)}`
                    : 'A közzétételhez hiányzik útvonalszakasz-adat'}
                </small>
                <Badge bg={routeStatusVariant(item.routeStatus)}>
                  {routeStatusLabel(item.routeStatus)}
                </Badge>
              </Card.Body>
              <Card.Footer>
                <Button size="sm" variant="outline-primary" onClick={() => onEditStops(item)}>
                  <Route size={15} /> Megállók
                </Button>
                <Button
                  size="sm"
                  variant="outline-primary"
                  disabled={recalculatingTourId === item.id}
                  onClick={() => onRecalculate(item)}
                >
                  {recalculatingTourId === item.id ? 'Számítás…' : 'Útvonal újraszámítása'}
                </Button>
                <Button size="sm" variant="outline-secondary" onClick={() => onToggle(item)}>
                  {item.active ? 'Deaktiválás' : 'Aktiválás'}
                </Button>
                <Button size="sm" onClick={() => onEdit(item)}>
                  <Pencil size={15} /> Szerkesztés
                </Button>
              </Card.Footer>
            </Card>
          </Col>
        ))}
      </Row>
    </>
  )
}
