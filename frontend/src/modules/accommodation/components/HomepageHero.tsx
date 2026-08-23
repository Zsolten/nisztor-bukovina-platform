import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'

const HERO_IMAGES = [
  '/images/guesthouses/bukovina/gallery-01.jpg',
  '/images/guesthouses/amenities/amenity-01.jpg',
  '/images/guesthouses/nisztor/gallery-01.jpg',
  '/images/destinations/deva-citadel.jpg',
]

const HERO_IMAGE_DURATION_MS = 4_500

export default function HomepageHero() {
  const { t } = useTranslation()
  const [activeImageIndex, setActiveImageIndex] = useState(0)

  useEffect(() => {
    const intervalId = window.setInterval(() => {
      setActiveImageIndex((currentIndex) => (currentIndex + 1) % HERO_IMAGES.length)
    }, HERO_IMAGE_DURATION_MS)

    return () => window.clearInterval(intervalId)
  }, [])

  return (
    <section className="guesthouse-hero" aria-label={t('homepage.hero.title')}>
      <div
        className="hero-slides"
        aria-hidden="true"
        style={{ backgroundImage: `url("${HERO_IMAGES[0]}")` }}
      >
        {HERO_IMAGES.map((image, index) => (
          <img
            className={`hero-slide${index === activeImageIndex ? ' hero-slide-active' : ''}`}
            src={image}
            alt=""
            loading="eager"
            decoding="async"
            fetchPriority={index === 0 ? 'high' : 'auto'}
            key={image}
          />
        ))}
      </div>
      <div className="hero-content">
        <div className="hero-logos">
          <img
            src="/images/logo/nisztor-logo-white-hd.png"
            alt={t('homepage.hero.nisztorLogoAlt')}
          />
          <span className="hero-logo-divider" aria-hidden="true" />
          <img src="/images/logo/bukovina-logo.png" alt={t('homepage.hero.bukovinaLogoAlt')} />
        </div>
      </div>
      <div className="hero-pagination" aria-label={t('homepage.hero.title')}>
        {HERO_IMAGES.map((image, index) => (
          <button
            className={`hero-pagination-dot${index === activeImageIndex ? ' hero-pagination-dot-active' : ''}`}
            type="button"
            aria-label={`${index + 1}. ${t('homepage.hero.title')}`}
            aria-current={index === activeImageIndex ? 'true' : undefined}
            onClick={() => setActiveImageIndex(index)}
            onFocus={() => setActiveImageIndex(index)}
            onMouseEnter={() => setActiveImageIndex(index)}
            key={image}
          />
        ))}
      </div>
    </section>
  )
}
