import { Eye, EyeOff } from 'lucide-react'
import { useState } from 'react'
import './form.css'

export default function PasswordInput(props) {
  const [visible, setVisible] = useState(false)

  return (
    <div className="password-control">
      <input className="field__control" type={visible ? 'text' : 'password'} {...props} />
      <button
        type="button"
        className="password-control__toggle"
        onClick={() => setVisible((value) => !value)}
        aria-label={visible ? 'Şifreyi gizle' : 'Şifreyi göster'}
      >
        {visible ? <EyeOff size={18} /> : <Eye size={18} />}
      </button>
    </div>
  )
}
