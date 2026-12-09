import type { PublicAttraction } from '@/modules/tourism/model/tourism'

export type AttractionCategory = 'castle' | 'nature' | 'church' | 'museum'

const categoriesBySlug = new Map<string, AttractionCategory>([
  ['gyulafehervar', 'castle'],
  ['deva-vara', 'castle'],
  ['vajdahunyadi-kastely', 'castle'],
  ['paring-hegyseg', 'nature'],
  ['veka-szurdok', 'nature'],
  ['boli-barlang', 'nature'],
  ['algyogyfurdo', 'nature'],
  ['oraljaboldogfalvi-reformatus-templom', 'church'],
  ['demsusi-kotemplom', 'church'],
  ['csernakereszturi-tajhaz', 'museum'],
])

export function categoryForAttraction(attraction: Pick<PublicAttraction, 'slug'>) {
  return categoriesBySlug.get(attraction.slug)
}
