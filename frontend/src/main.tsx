import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import App from './app/App'
import TourismMap from './modules/tourism/components/TourismMap'
import i18n from './i18n/config'
import './shared/styles/index.scss'

const rootElement = document.getElementById('root')

if (!rootElement) {
  throw new Error('Root element was not found')
}

const root = createRoot(rootElement)
if (
  window.parent !== window &&
  location.pathname === '/hu/star-tours' &&
  location.hash === '#embedded-map'
) {
  document.documentElement.lang = 'hu'
  rootElement.style.height = '100dvh'
  void i18n.changeLanguage('hu')
  window.renderStarTourMap = (props) => root.render(<TourismMap {...props} language="hu" />)
} else {
  root.render(
    <StrictMode>
      <App />
    </StrictMode>,
  )
}
