import { Link } from 'react-router-dom'
import './ui.css'

/**
 * Ortak buton. "to" verilirse React Router bağlantısı, yoksa <button> olur.
 * variant: primary | secondary | ghost | light ; size: md | lg | sm
 */
export default function Button({ to, variant = 'primary', size = 'md', block = false, className = '', children, ...rest }) {
  const classes = ['btn', `btn--${variant}`, `btn--${size}`, block ? 'btn--block' : '', className].filter(Boolean).join(' ')

  if (to) {
    return (
      <Link to={to} className={classes} {...rest}>
        {children}
      </Link>
    )
  }

  return (
    <button type="button" className={classes} {...rest}>
      {children}
    </button>
  )
}
