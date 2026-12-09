import { useEffect, useRef, useState, type ComponentProps } from 'react'
import { useTranslation } from 'react-i18next'
import type TourismMap from './TourismMap'

type MapProps = ComponentProps<typeof TourismMap>

declare global {
  interface Window {
    renderStarTourMap?: (props: MapProps) => void
  }
}

export default function HungarianMapFrame(props: MapProps) {
  const frame = useRef<HTMLIFrameElement>(null)
  const [ready, setReady] = useState(false)
  const { t } = useTranslation()

  useEffect(() => {
    if (ready) frame.current?.contentWindow?.renderStarTourMap?.(props)
  }, [props, ready])

  return (
    <iframe
      ref={frame}
      src="/hu/star-tours#embedded-map"
      title={t('tourism.mapView')}
      className="tourism-google-map"
      onLoad={() => {
        if (frame.current?.contentWindow?.renderStarTourMap) setReady(true)
        else props.onUnavailable()
      }}
    />
  )
}
