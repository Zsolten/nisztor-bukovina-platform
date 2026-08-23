import { useEffect, useMemo, useRef, type ReactNode } from 'react'
import { Pencil } from 'lucide-react'
import { I18nextProvider } from 'react-i18next'
import GuesthouseDetailContent, {
  type GuesthouseContentSection,
} from '@/modules/accommodation/components/GuesthouseDetailContent'
import { useGuesthouse } from '@/modules/accommodation/hooks/useGuesthouseData'
import i18n from '@/i18n/config'
import type { GuesthouseAmenity, GuesthouseDetail } from '@/modules/accommodation/model/guesthouse'
import AsyncStatus from '@/shared/components/AsyncStatus'
import type { AdminGuesthouseTranslation, ContentLanguage } from '../api/adminGuesthouseContent'

const SECTION_LABELS: Record<GuesthouseContentSection, string> = {
  hero: 'Nyitókép és cím',
  story: 'Bemutatkozás',
  dining: 'Étkezés',
  amenities: 'Szolgáltatások',
  rooms: 'Szobák',
  pricing: 'Árak',
  history: 'Történet és örökség',
  gallery: 'Képgaléria',
}

interface AdminGuesthousePagePreviewProps {
  slug: string
  language: ContentLanguage
  draft: AdminGuesthouseTranslation
  selectedSection: GuesthouseContentSection
  onSelectSection: (section: GuesthouseContentSection) => void
  previewScrollRequest: number
  amenities?: GuesthouseAmenity[]
}

export default function AdminGuesthousePagePreview({
  slug,
  language,
  draft,
  selectedSection,
  onSelectSection,
  previewScrollRequest,
  amenities,
}: AdminGuesthousePagePreviewProps) {
  const { data, loading, error } = useGuesthouse(slug, language)
  const sectionRefs = useRef<Partial<Record<GuesthouseContentSection, HTMLDivElement>>>({})
  const previewI18n = useMemo(
    () => i18n.cloneInstance({ initAsync: false, lng: language }),
    [language],
  )

  useEffect(() => {
    if (!previewScrollRequest) return
    const frame = window.requestAnimationFrame(() => {
      scrollPreviewToSection(sectionRefs.current[selectedSection])
    })
    return () => window.cancelAnimationFrame(frame)
  }, [previewScrollRequest, selectedSection])

  if (loading) {
    return <AsyncStatus variant="loading" message="Oldalelőnézet betöltése…" />
  }

  if (error || !data) {
    return (
      <AsyncStatus
        variant="error"
        message="Az oldalelőnézet nem tölthető be. A szövegek továbbra is szerkeszthetők."
      />
    )
  }

  const previewData: GuesthouseDetail = {
    ...data,
    name: draft.name,
    shortDescription: draft.shortDescription,
    description: draft.description,
    roomDescription: draft.roomDescription,
    pageText: {
      storyEyebrow: draft.storyEyebrow,
      storyTitle: draft.storyTitle,
      diningEyebrow: draft.diningEyebrow,
      diningTitle: draft.diningTitle,
      diningDescription: draft.diningDescription,
      amenitiesTitle: draft.amenitiesTitle,
      roomTypesTitle: draft.roomTypesTitle,
      pricingTitle: draft.pricingTitle,
      historyEyebrow: draft.historyEyebrow,
      galleryTitle: draft.galleryTitle,
      galleryHint: draft.galleryHint,
    },
    history: {
      title: draft.historyTitle,
      text: draft.historyText,
    },
    amenities: amenities ?? data.amenities,
  }

  function wrapSection(section: GuesthouseContentSection, content: ReactNode) {
    const label = SECTION_LABELS[section]
    return (
      <div
        className={`admin-content-preview-region${selectedSection === section ? ' active' : ''}`}
        key={section}
        ref={(element) => {
          sectionRefs.current[section] = element ?? undefined
        }}
      >
        {content}
        <button
          aria-label={`${label} szerkesztése`}
          onClick={() => {
            onSelectSection(section)
          }}
          type="button"
        >
          <Pencil aria-hidden="true" size={14} />
          <span>{label}</span>
        </button>
      </div>
    )
  }

  return (
    <I18nextProvider i18n={previewI18n}>
      <div className="admin-content-preview-page guesthouse-detail">
        <GuesthouseDetailContent
          data={previewData}
          language={language}
          showBackRow={false}
          wrapSection={wrapSection}
        />
      </div>
    </I18nextProvider>
  )
}

function scrollPreviewToSection(section: HTMLDivElement | undefined) {
  const viewport = section?.closest<HTMLElement>('.admin-content-preview-viewport')
  if (!section || !viewport) return

  const top =
    section.getBoundingClientRect().top - viewport.getBoundingClientRect().top + viewport.scrollTop
  const options = { behavior: 'smooth' as const, top: Math.max(0, top - 8) }
  if (typeof viewport.scrollTo === 'function') viewport.scrollTo(options)
  else viewport.scrollTop = options.top
}
