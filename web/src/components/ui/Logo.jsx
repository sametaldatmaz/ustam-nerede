import { Link } from 'react-router-dom'
import { PATHS } from '../../utils/paths'
import './ui.css'

export default function Logo() {
  return (
    <Link to={PATHS.home} className="logo">
      Ustam Nerede?
    </Link>
  )
}
