import { Button, Col, Form, Modal, Row } from 'react-bootstrap'
import type { StarTourTranslation, StarTourUpdate } from '../../api/adminTourism'
import { huTour } from '../model/adminTourismPresentation'

interface StarTourEditorModalProps {
  draft: StarTourUpdate | null
  editing: boolean
  saving: boolean
  onChange: (draft: StarTourUpdate) => void
  onClose: () => void
  onSubmit: () => void
}

export default function StarTourEditorModal({
  draft,
  editing,
  saving,
  onChange,
  onClose,
  onSubmit,
}: StarTourEditorModalProps) {
  const translation = draft ? huTour(draft) : null

  function updateTranslation(patch: Partial<StarTourTranslation>) {
    if (!draft) return
    onChange({ ...draft, translations: [{ ...huTour(draft), ...patch }] })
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
          <Modal.Title>{editing ? 'Csillagtúra szerkesztése' : 'Új csillagtúra'}</Modal.Title>
        </Modal.Header>
        {draft && translation && (
          <Modal.Body className="admin-tourism-form">
            <Row className="g-3">
              <Col md={8}>
                <Form.Group>
                  <Form.Label>Név</Form.Label>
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
              <Col md={4}>
                <Form.Group>
                  <Form.Label>Térképszín</Form.Label>
                  <Form.Control
                    type="color"
                    value={draft.mapColor}
                    onChange={(event) => onChange({ ...draft, mapColor: event.target.value })}
                  />
                </Form.Group>
              </Col>
              <Col md={8}>
                <Form.Group>
                  <Form.Label>Címkék</Form.Label>
                  <Form.Control
                    value={draft.tags.join(', ')}
                    onChange={(event) =>
                      onChange({
                        ...draft,
                        tags: event.target.value
                          .split(',')
                          .map((value) => value.trim())
                          .filter(Boolean),
                      })
                    }
                  />
                </Form.Group>
              </Col>
            </Row>
            <Form.Group>
              <Form.Label>Képek</Form.Label>
              <Form.Control
                as="textarea"
                rows={3}
                value={draft.images
                  .map((image) => `${image.imageUrl} | ${image.altText}`)
                  .join('\n')}
                onChange={(event) =>
                  onChange({
                    ...draft,
                    images: event.target.value
                      .split('\n')
                      .filter(Boolean)
                      .map((line) => {
                        const [imageUrl, altText = ''] = line.split('|')
                        return { imageUrl: imageUrl.trim(), altText: altText.trim() }
                      }),
                  })
                }
              />
              <Form.Text>Soronként: kép URL | magyar alternatív szöveg</Form.Text>
            </Form.Group>
            <div className="d-flex gap-4">
              <Form.Check
                checked={draft.published}
                onChange={(event) => onChange({ ...draft, published: event.target.checked })}
                label="Publikált"
              />
              <Form.Check
                checked={draft.active}
                onChange={(event) => onChange({ ...draft, active: event.target.checked })}
                label="Aktív"
              />
            </div>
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
