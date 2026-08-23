import { MapPinned, Pencil } from 'lucide-react'
import { Badge, Button, Card, Col, Row } from 'react-bootstrap'
import type { AdminAttraction } from '../../api/adminTourism'
import { formatDuration, huAttraction } from '../model/adminTourismPresentation'
import CatalogueHeader from './CatalogueHeader'

interface AttractionCatalogueProps {
  attractions: AdminAttraction[]
  onAdd: () => void
  onEdit: (attraction: AdminAttraction) => void
  onToggle: (attraction: AdminAttraction) => void
}

export default function AttractionCatalogue({
  attractions,
  onAdd,
  onEdit,
  onToggle,
}: AttractionCatalogueProps) {
  return (
    <>
      <CatalogueHeader title="Látnivalók" onAdd={onAdd} />
      <Row className="g-3">
        {attractions.map((item) => (
          <Col key={item.id} lg={6} xl={4}>
            <Card className="admin-tourism-card h-100">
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
                  <MapPinned aria-hidden="true" />
                  <div>
                    <Card.Title>{huAttraction(item).name}</Card.Title>
                    <code>{item.slug}</code>
                  </div>
                  <Badge bg={item.active ? 'success' : 'secondary'}>
                    {item.active ? 'Aktív' : 'Inaktív'}
                  </Badge>
                </div>
                <Card.Text>{huAttraction(item).shortDescription}</Card.Text>
                <small>
                  Ajánlott látogatási idő: {formatDuration(item.recommendedVisitDurationMinutes)}
                </small>
                <small>
                  {item.latitude}, {item.longitude}
                </small>
              </Card.Body>
              <Card.Footer>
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
