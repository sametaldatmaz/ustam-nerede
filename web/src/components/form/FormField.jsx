import { useId } from 'react'
import './form.css'

/**
 * Etiket + giriş alanı + hata/ipucu metni. children verilirse (select, textarea, şifre alanı)
 * o öğe kullanılır; id ve aria bağlantıları otomatik eklenir.
 */
export default function FormField({ label, error, hint, optional = false, children, render, ...inputProps }) {
  const id = useId()
  const describedBy = error ? `${id}-error` : hint ? `${id}-hint` : undefined
  const fieldProps = { id, 'aria-invalid': Boolean(error), 'aria-describedby': describedBy }

  return (
    <div className={`field ${error ? 'field--error' : ''}`}>
      <label htmlFor={id} className="field__label">
        {label}
        {optional && <span className="field__optional"> (isteğe bağlı)</span>}
      </label>
      {render ? render(fieldProps) : <input className="field__control" {...fieldProps} {...inputProps} />}
      {error ? (
        <p id={`${id}-error`} className="field__error">
          {error}
        </p>
      ) : (
        hint && (
          <p id={`${id}-hint`} className="field__hint">
            {hint}
          </p>
        )
      )}
      {children}
    </div>
  )
}
