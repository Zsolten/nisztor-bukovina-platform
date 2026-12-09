import { Castle, Church, Landmark, MapPin, Mountain } from 'lucide-react'
import type { AttractionCategory } from '../model/tourismCategories'

export default function AttractionCategoryIcon({
  category,
  size = 18,
}: {
  category: AttractionCategory | undefined
  size?: number
}) {
  if (category === 'castle') return <Castle aria-hidden="true" size={size} strokeWidth={2.2} />
  if (category === 'church') return <Church aria-hidden="true" size={size} strokeWidth={2.2} />
  if (category === 'nature') return <Mountain aria-hidden="true" size={size} strokeWidth={2.2} />
  if (category === 'museum') return <Landmark aria-hidden="true" size={size} strokeWidth={2.2} />
  return <MapPin aria-hidden="true" size={size} strokeWidth={2.2} />
}
