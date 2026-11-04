import './ui.css'

export default function SectionHeading({ eyebrow, title, description, align = 'center', action }) {
  return (
    <div className={`section-heading section-heading--${align}`}>
      <div>
        {eyebrow && <span className="section-heading__eyebrow">{eyebrow}</span>}
        <h2>{title}</h2>
        {description && <p>{description}</p>}
      </div>
      {action && <div className="section-heading__action">{action}</div>}
    </div>
  )
}
