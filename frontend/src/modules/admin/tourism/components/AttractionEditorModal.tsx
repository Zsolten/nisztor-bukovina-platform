import { Button, Col, Form, Modal, Row } from 'react-bootstrap'
import type { AttractionTranslation, AttractionUpdate } from '../../api/adminTourism'
import { huAttraction } from '../model/adminTourismPresentation'

interface AttractionEditorModalProps {
  draft: AttractionUpdate | null
  editing: boolean
  saving: boolean
  onChange: (draft: AttractionUpdate) => void
  onClose: () => void
  onSubmit: () => void
}

export default function AttractionEditorModal({
  draft,
  editing,
  saving,
  onChange,
  onClose,
  onSubmit,
}: AttractionEditorModalProps) {
  const translation = draft ? huAttraction(draft) : null

  function updateTranslation(patch: Partial<AttractionTranslation>) {
    if (!draft) return
    onChange({ ...draft, translations: [{ ...huAttraction(draft), ...patch }] })
  }

  return (
    <Modal show={Boolean(draft)} onHide={onClose} size="lg">
      <Form
        onSubmit={(event) => {
          event.preventDefault()
          onSubmit()
        }}
      >
        <Modal.Header closeButton>
          <Modal.Title>{editing ? 'Látnivaló szerkesztése' : 'Új látnivaló'}</Modal.Title>
        </Modal.Header>
        {draft && translation && (
          <Modal.Body className="admin-tourism-form">
            <Row className="g-3">
              <Col md={8}>
                <Form.Group>
                  <Form.Label>Cím</Form.Label>
                  <Form.Control
                    required
                    value={translation.name}
                    onChange={(event) => updateTranslation({ name: event.target.value })}
                  />
                </Form.Group>
              </Col>
              <Col md={4}>
                <Form.Group>
                  <Form.Label>Slug</Form.Label>
                  <Form.Control
                    required
                    pattern="[a-z0-9]+(?:-[a-z0-9]+)*"
                    value={draft.slug}
                    onChange={(event) => onChange({ ...draft, slug: event.target.value })}
                  />
                </Form.Group>
              </Col>
            </Row>
            <Form.Group>
              <Form.Label>Rövid leírás</Form.Label>
              <Form.Control
                required
                as="textarea"
                rows={2}
                value={translation.shortDescription}
                onChange={(event) => updateTranslation({ shortDescription: event.target.value })}
              />
            </Form.Group>
            <Form.Group>
              <Form.Label>Hosszú leírás</Form.Label>
              <Form.Control
                required
                as="textarea"
                rows={7}
                value={translation.detailedDescription}
                onChange={(event) => updateTranslation({ detailedDescription: event.target.value })}
              />
            </Form.Group>
            <Row className="g-3">
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Belépőinformáció</Form.Label>
                  <Form.Control
                    as="textarea"
                    rows={2}
                    value={translation.admissionInformation ?? ''}
                    onChange={(event) =>
                      updateTranslation({ admissionInformation: event.target.value })
                    }
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Gyakorlati információ</Form.Label>
                  <Form.Control
                    as="textarea"
                    rows={2}
                    value={translation.practicalInformation ?? ''}
                    onChange={(event) =>
                      updateTranslation({ practicalInformation: event.target.value })
                    }
                  />
                </Form.Group>
              </Col>
            </Row>
            <Row className="g-3">
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Ajánlott látogatási idő (perc)</Form.Label>
                  <Form.Control
                    required
                    type="number"
                    min={5}
                    max={720}
                    step={5}
                    value={draft.recommendedVisitDurationMinutes}
                    onChange={(event) =>
                      onChange({
                        ...draft,
                        recommendedVisitDurationMinutes: Number(event.target.value),
                      })
                    }
                  />
                  <Form.Text>A csillagtúrák ezt használják alapértelmezettként.</Form.Text>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Szélesség</Form.Label>
                  <Form.Control
                    required
                    type="number"
                    step="any"
                    min={-90}
                    max={90}
                    value={draft.latitude}
                    onChange={(event) =>
                      onChange({ ...draft, latitude: Number(event.target.value) })
                    }
                  />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Hosszúság</Form.Label>
                  <Form.Control
                    required
                    type="number"
                    step="any"
                    min={-180}
                    max={180}
                    value={draft.longitude}
                    onChange={(event) =>
                      onChange({ ...draft, longitude: Number(event.target.value) })
                    }
                  />
                </Form.Group>
              </Col>
            </Row>
            <Form.Group>
              <Form.Label>Google Maps link</Form.Label>
              <Form.Control
                required
                type="url"
                value={draft.googleMapsUrl}
                onChange={(event) => onChange({ ...draft, googleMapsUrl: event.target.value })}
              />
            </Form.Group>
            <Form.Group>
              <Form.Label>Gyűjteménykulcsok</Form.Label>
              <Form.Control
                value={draft.collectionSlugs.join(', ')}
                onChange={(event) =>
                  onChange({
                    ...draft,
                    collectionSlugs: event.target.value
                      .split(',')
                      .map((value) => value.trim())
                      .filter(Boolean),
                  })
                }
              />
              <Form.Text>Vesszővel elválasztva, például: maros-mente, arany-nyomaban</Form.Text>
            </Form.Group>
            <Form.Check
              checked={draft.active}
              onChange={(event) => onChange({ ...draft, active: event.target.checked })}
              label="Aktív, megjelenhet a publikus API-ban"
            />
          </Modal.Body>
        )}
        <Modal.Footer>
          <Button variant="outline-secondary" onClick={onClose}>
            Mégse
          </Button>
          <Button type="submit" disabled={saving}>
            {saving ? 'Mentés…' : 'Mentés'}
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  )
}
