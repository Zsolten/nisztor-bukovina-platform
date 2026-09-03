import ModalManager from '@restart/ui/ModalManager'
import { Clock3, ExternalLink, Footprints, MapPin, RotateCcw, Sparkles } from 'lucide-react'
import { useEffect, useState, type FormEvent } from 'react'
import { Modal } from 'react-bootstrap'
import { useTranslation } from 'react-i18next'
import type { Language } from '@/i18n/languages'
import { createProgramRecommendation } from '../api/tourism'
import type {
  ProgramDensity,
  ProgramInterest,
  ProgramPhysicalLoad,
  ProgramRecommendationResponse,
} from '../model/tourism'

interface ProgramRecommendationModalProps {
  show: boolean
  language: Language
  immersiveMap: boolean
  onHide: () => void
}

const immersiveMapModalManager = new ModalManager({ handleContainerOverflow: false })
const INTERESTS: ProgramInterest[] = ['HISTORY', 'NATURE', 'CULTURE', 'FAMILY', 'ACTIVE']
const DENSITIES: ProgramDensity[] = ['RELAXED', 'BALANCED', 'INTENSIVE']
const LOADS: ProgramPhysicalLoad[] = ['EASY', 'MODERATE', 'HARD']

function formatMinutes(minutes: number) {
  const hours = Math.floor(minutes / 60)
  const remaining = minutes % 60
  if (hours === 0) return `${remaining} min`
  return remaining === 0 ? `${hours} h` : `${hours} h ${remaining} min`
}

export default function ProgramRecommendationModal({
  show,
  language,
  immersiveMap,
  onHide,
}: ProgramRecommendationModalProps) {
  const { t } = useTranslation()
  const [availableMinutes, setAvailableMinutes] = useState(480)
  const [density, setDensity] = useState<ProgramDensity>('BALANCED')
  const [physicalLoad, setPhysicalLoad] = useState<ProgramPhysicalLoad>('MODERATE')
  const [interests, setInterests] = useState<ProgramInterest[]>(['HISTORY', 'CULTURE'])
  const [guestPrompt, setGuestPrompt] = useState('')
  const [result, setResult] = useState<ProgramRecommendationResponse | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(false)

  useEffect(() => {
    setResult(null)
    setError(false)
  }, [language])

  function toggleInterest(interest: ProgramInterest) {
    setInterests((current) =>
      current.includes(interest)
        ? current.filter((value) => value !== interest)
        : [...current, interest],
    )
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (interests.length === 0) return
    setLoading(true)
    setError(false)
    try {
      const response = await createProgramRecommendation({
        availableMinutes,
        density,
        interests,
        physicalLoad,
        guestPrompt: guestPrompt.trim() || undefined,
        language,
      })
      setResult(response)
    } catch {
      setError(true)
    } finally {
      setLoading(false)
    }
  }

  return (
    <Modal
      centered
      className="program-recommendation-modal"
      manager={immersiveMap ? immersiveMapModalManager : undefined}
      onHide={onHide}
      restoreFocus={false}
      scrollable
      show={show}
      size="lg"
    >
      <Modal.Header closeButton closeLabel={t('tourism.recommender.close')}>
        <div className="program-recommendation-heading">
          <span aria-hidden="true">
            <Sparkles size={19} />
          </span>
          <div>
            <p>{t('tourism.recommender.eyebrow')}</p>
            <Modal.Title>{t('tourism.recommender.title')}</Modal.Title>
          </div>
        </div>
      </Modal.Header>
      <Modal.Body>
        {!result ? (
          <form className="program-recommendation-form" onSubmit={submit}>
            <p className="program-recommendation-lead">{t('tourism.recommender.introduction')}</p>
            <section>
              <div className="program-recommendation-label-row">
                <label htmlFor="program-time">{t('tourism.recommender.availableTime')}</label>
                <strong>{formatMinutes(availableMinutes)}</strong>
              </div>
              <input
                id="program-time"
                type="range"
                min="120"
                max="720"
                step="30"
                value={availableMinutes}
                onChange={(event) => setAvailableMinutes(Number(event.target.value))}
              />
            </section>
            <fieldset>
              <legend>{t('tourism.recommender.interests')}</legend>
              <div className="program-recommendation-options interests">
                {INTERESTS.map((interest) => (
                  <label key={interest} className={interests.includes(interest) ? 'selected' : ''}>
                    <input
                      type="checkbox"
                      checked={interests.includes(interest)}
                      onChange={() => toggleInterest(interest)}
                    />
                    {t(`tourism.recommender.interest.${interest}`)}
                  </label>
                ))}
              </div>
              {interests.length === 0 && (
                <p className="program-recommendation-validation">
                  {t('tourism.recommender.interestRequired')}
                </p>
              )}
            </fieldset>
            <section className="program-recommendation-prompt">
              <label htmlFor="program-prompt">{t('tourism.recommender.guestPromptLabel')}</label>
              <p>{t('tourism.recommender.guestPromptHelp')}</p>
              <p>{t('tourism.recommender.guestPromptPrivacy')}</p>
              <textarea
                id="program-prompt"
                maxLength={500}
                value={guestPrompt}
                onChange={(event) => setGuestPrompt(event.target.value)}
              />
            </section>
            <div className="program-recommendation-form-grid">
              <fieldset>
                <legend>{t('tourism.recommender.densityLabel')}</legend>
                <div className="program-recommendation-options stacked">
                  {DENSITIES.map((value) => (
                    <label key={value} className={density === value ? 'selected' : ''}>
                      <input
                        type="radio"
                        name="program-density"
                        checked={density === value}
                        onChange={() => setDensity(value)}
                      />
                      {t(`tourism.recommender.density.${value}`)}
                    </label>
                  ))}
                </div>
              </fieldset>
              <fieldset>
                <legend>{t('tourism.recommender.physicalLoadLabel')}</legend>
                <div className="program-recommendation-options stacked">
                  {LOADS.map((value) => (
                    <label key={value} className={physicalLoad === value ? 'selected' : ''}>
                      <input
                        type="radio"
                        name="program-load"
                        checked={physicalLoad === value}
                        onChange={() => setPhysicalLoad(value)}
                      />
                      {t(`tourism.recommender.physicalLoad.${value}`)}
                    </label>
                  ))}
                </div>
              </fieldset>
            </div>
            <p className="program-recommendation-base">
              <MapPin aria-hidden="true" size={17} />
              {t('tourism.recommender.baseNotice')}
            </p>
            {error && (
              <p className="program-recommendation-error">{t('tourism.recommender.error')}</p>
            )}
            <button
              className="program-recommendation-submit"
              type="submit"
              disabled={loading || interests.length === 0}
            >
              <Sparkles aria-hidden="true" size={18} />
              {loading ? t('tourism.recommender.loading') : t('tourism.recommender.submit')}
            </button>
          </form>
        ) : (
          <div className="program-recommendation-results">
            <div className="program-recommendation-results-header">
              <div>
                <p>{result.routeBase.name}</p>
                <h2>{t('tourism.recommender.resultsTitle')}</h2>
              </div>
              <button type="button" onClick={() => setResult(null)}>
                <RotateCcw aria-hidden="true" size={16} />
                {t('tourism.recommender.changeAnswers')}
              </button>
            </div>
            {result.alternatives.length === 0 ? (
              <p className="program-recommendation-empty">{t('tourism.recommender.noResults')}</p>
            ) : (
              <div className="program-recommendation-alternatives">
                {result.alternatives.map((alternative, alternativeIndex) => (
                  <article key={alternative.id}>
                    <div className="program-recommendation-card-heading">
                      <span>{alternativeIndex + 1}</span>
                      <div>
                        <h3>{alternative.title}</h3>
                        <p>{alternative.summary}</p>
                      </div>
                    </div>
                    <dl>
                      <div>
                        <dt>{t('tourism.distance')}</dt>
                        <dd>{Math.round(alternative.travelDistanceMeters / 1000)} km</dd>
                      </div>
                      <div>
                        <dt>{t('tourism.travelDuration')}</dt>
                        <dd>{formatMinutes(alternative.travelDurationMinutes)}</dd>
                      </div>
                      <div>
                        <dt>{t('tourism.duration')}</dt>
                        <dd>{formatMinutes(alternative.totalDurationMinutes)}</dd>
                      </div>
                    </dl>
                    <ol>
                      {alternative.stops.map((stop, index) => (
                        <li key={stop.slug}>
                          <span>{index + 1}</span>
                          <div>
                            <strong>{stop.name}</strong>
                            <small>
                              <Clock3 aria-hidden="true" size={13} />
                              {formatMinutes(stop.visitDurationMinutes)}
                            </small>
                            <small>
                              <Footprints aria-hidden="true" size={13} />
                              {t(`tourism.recommender.physicalLoad.${stop.physicalLoad}`)}
                            </small>
                            {stop.aiPreferenceScore !== null && (
                              <small>
                                <Sparkles aria-hidden="true" size={13} />
                                {t('tourism.recommender.aiScore', {
                                  score: stop.aiPreferenceScore,
                                })}
                              </small>
                            )}
                            <p>{stop.shortDescription}</p>
                            {stop.aiPreferenceReason && (
                              <p className="program-recommendation-ai-reason">
                                {stop.aiPreferenceReason}
                              </p>
                            )}
                            <a href={stop.googleMapsUrl} target="_blank" rel="noreferrer">
                              {t('tourism.openOnMap')}
                              <ExternalLink aria-hidden="true" size={13} />
                            </a>
                          </div>
                        </li>
                      ))}
                    </ol>
                    {!alternative.exactRoute && (
                      <p className="program-recommendation-estimate">
                        {t('tourism.recommender.estimatedRoute')}
                      </p>
                    )}
                  </article>
                ))}
              </div>
            )}
            <p className="program-recommendation-ai-note">
              {result.aiEnhanced
                ? t('tourism.recommender.aiEnhanced')
                : t('tourism.recommender.deterministic')}
            </p>
          </div>
        )}
      </Modal.Body>
    </Modal>
  )
}
