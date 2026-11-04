import { LogIn } from 'lucide-react'
import { useState } from 'react'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import AuthShell from '../components/auth/AuthShell'
import Alert from '../components/form/Alert'
import FormField from '../components/form/FormField'
import PasswordInput from '../components/form/PasswordInput'
import Button from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { PATHS, homePathFor, safeRedirect } from '../utils/paths'
import { collectErrors, validateEmail } from '../utils/validation'
import '../components/form/form.css'

export default function LoginPage() {
  const { login, isAuthenticated, user } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const redirect = safeRedirect(searchParams.get('yonlendir'))

  const [form, setForm] = useState({ email: '', password: '' })
  const [errors, setErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)
  const [serverError, setServerError] = useState(null)

  if (isAuthenticated && !submitting) {
    return <Navigate to={redirect ?? homePathFor(user)} replace />
  }

  const update = (field) => (event) => {
    setForm((previous) => ({ ...previous, [field]: event.target.value }))
    setErrors((previous) => ({ ...previous, [field]: undefined }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const found = collectErrors({
      email: validateEmail(form.email),
      password: !form.password && 'Şifre gerekli.',
    })
    setErrors(found)
    setServerError(null)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      const loggedIn = await login({ email: form.email.trim(), password: form.password })
      toast.success(`Hoş geldin, ${loggedIn.firstName}!`)
      navigate(redirect ?? homePathFor(loggedIn), { replace: true })
    } catch (error) {
      setServerError(error.message)
      setErrors(error.fieldErrors ?? {})
      setSubmitting(false)
    }
  }

  return (
    <AuthShell title="Tekrar hoş geldin" subtitle="Randevularını yönetmek için hesabına giriş yap.">
      {redirect && !serverError && <Alert type="info" title="Devam etmek için giriş yapman gerekiyor." />}
      {serverError && <Alert type="error" title={serverError} />}

      <form className="form-grid" onSubmit={handleSubmit} noValidate>
        <div className="field--full">
          <FormField
            label="E-posta"
            type="email"
            autoComplete="email"
            placeholder="ornek@eposta.com"
            value={form.email}
            onChange={update('email')}
            error={errors.email}
          />
        </div>
        <div className="field--full">
          <FormField
            label="Şifre"
            error={errors.password}
            render={(props) => (
              <PasswordInput {...props} autoComplete="current-password" value={form.password} onChange={update('password')} />
            )}
          />
        </div>
        <div className="field--full">
          <Button type="submit" size="lg" block disabled={submitting}>
            <LogIn size={18} aria-hidden="true" /> {submitting ? 'Giriş yapılıyor…' : 'Giriş Yap'}
          </Button>
        </div>
      </form>

      <p className="auth__switch">
        Hesabın yok mu? <Link to={PATHS.register}>Ücretsiz üye ol</Link>
      </p>
    </AuthShell>
  )
}
