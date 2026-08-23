import { Plus } from 'lucide-react'
import { Button } from 'react-bootstrap'

interface CatalogueHeaderProps {
  title: string
  onAdd: () => void
}

export default function CatalogueHeader({ title, onAdd }: CatalogueHeaderProps) {
  return (
    <div className="admin-tourism-section-heading">
      <h2>{title}</h2>
      <Button onClick={onAdd}>
        <Plus size={17} /> Új létrehozása
      </Button>
    </div>
  )
}
