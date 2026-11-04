import { HardHat, UserPlus, UserRound } from 'lucide-react'
import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import AuthShell from '../components/auth/AuthShell'
import Alert from '../components/form/Alert'
import FormField from '../components/form/FormField'
import PasswordInput from '../components/form/PasswordInput'
import Button from '../components/ui/Button'
import { useAuth } from '../context/AuthContext'
import { useToast } from '../context/ToastContext'
import { CITIES } from '../data/turkeyCities'
import { PATHS, homePathFor } from '../utils/paths'
import { collectErrors, validateEmail, validateName, validatePassword, validatePhone } from '../utils/validation'
import '../components/form/form.css'
import '../components/auth/auth.css'

const EMPTY_FORM = {
  role: 'CUSTOMER',
  firstName: '',
  lastName: '',
  email: '',
  phone: '',
  city: '',
  district: '',
  password: '',
  passwordConfirm: '',
}

// Kayıtta seçilebilen hesap türleri. ADMIN burada yoktur; backend de reddeder.
const ROLES = [
  { value: 'CUSTOMER', icon: UserRound, title: 'Hizmet almak istiyorum', text: 'Usta bul, randevu oluştur.' },
  { value: 'PROVIDER', icon: HardHat, title: 'Usta olarak katılmak istiyorum', text: 'Profilini oluştur, randevu al.' },
]

export default function RegisterPage() {
  const { register, isAuthenticated, user } = useAuth()
  const toast = useToast()
  const navigate = useNavigate()
  const [form, setForm] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})
  const [submitting, setSubmitting] = useState(false)
  const [serverError, setServerError] = useState(null)

  if (isAuthenticated && !submitting) {
    return <Navigate to={homePathFor(user)} replace />
  }

  const isProvider = form.role === 'PROVIDER'

  const update = (field) => (event) => {
    setForm((previous) => ({ ...previous, [field]: event.target.value }))
    setErrors((previous) => ({ ...previous, [field]: undefined }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    const found = collectErrors({
      firstName: validateName(form.firstName, 'Ad'),
      lastName: validateName(form.lastName, 'Soyad'),
      email: validateEmail(form.email),
      phone: validatePhone(form.phone),
      city: isProvider && !form.city && 'Hizmet verdiğiniz ili seçin.',
      password: validatePassword(form.password),
      passwordConfirm: form.password !== form.passwordConfirm && 'Şifreler eşleşmiyor.',
    })
    setErrors(found)
    setServerError(null)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      const created = await register({
        role: form.role,
        firstName: form.firstName.trim(),
        lastName: form.lastName.trim(),
        email: form.email.trim(),
        phone: form.phone.replace(/[\s()-]/g, ''),
        password: form.password,
        city: isProvider ? form.city : null,
        district: isProvider ? form.district.trim() : null,
      })
      toast.success(
        isProvider
          ? 'Usta hesabın oluşturuldu. Profilini tamamla; yönetici onayından sonra listede görüneceksin.'
          : 'Hesabın oluşturuldu. Hoş geldin!',
      )
      navigate(isProvider ? PATHS.providerPanel : homePathFor(created), { replace: true })
    } catch (error) {
      setServerError(error.message)
      setErrors(error.fieldErrors ?? {})
      setSubmitting(false)
    }
  }

  return (
    <AuthShell title="Ücretsiz üye ol" subtitle="Dakikalar içinde hesabını oluştur.">
      {serverError && <Alert type="error" title={serverError} />}

      <form className="form-grid" onSubmit={handleSubmit} noValidate>
        <fieldset className="field--full role-picker">
          <legend className="field__label">Hesap türü</legend>
          {ROLES.map(({ value, icon: Icon, title, text }) => (
            <label key={value} className={`role-option ${form.role === value ? 'is-selected' : ''}`}>
              <input type="radio" name="role" value={value} checked={form.role === value} onChange={update('role')} />
              <Icon size={22} aria-hidden="true" />
              <span>
                <strong>{title}</strong>
                <small>{text}</small>
              </span>
            </label>
          ))}
        </fieldset>

        <FormField label="Ad" autoComplete="given-name" value={form.firstName} onChange={update('firstName')} error={errors.firstName} maxLength={50} />
        <FormField label="Soyad" autoComplete="family-name" value={form.lastName} onChange={update('lastName')} error={errors.lastName} maxLength={50} />
        <div className="field--full">
          <FormField
            label="E-posta"
            type="email"
            autoComplete="email"
            placeholder="ornek@eposta.com"
            value={form.email}
            onChange={update('email')}
            error={errors.email}
            maxLength={120}
          />
        </div>
        <div className="field--full">
          <FormField
            label="Telefon"
            optional
            type="tel"
            autoComplete="tel"
            placeholder="05XX XXX XX XX"
            value={form.phone}
            onChange={update('phone')}
            error={errors.phone}
            maxLength={20}
            hint="Telefonun yalnızca onaylanan randevularda karşı tarafa gösterilir."
          />
        </div>

        {isProvider && (
          <>
            <FormField
              label="Hizmet verdiğin il"
              error={errors.city}
              render={(props) => (
                <select className="field__control" {...props} value={form.city} onChange={update('city')}>
                  <option value="">İl seçin</option>
                  {CITIES.map((name) => (
                    <option key={name} value={name}>
                      {name}
                    </option>
                  ))}
                </select>
              )}
            />
            <FormField label="İlçe" optional value={form.district} onChange={update('district')} error={errors.district} maxLength={60} />
          </>
        )}

        <FormField
          label="Şifre"
          error={errors.password}
          hint="En az 8 karakter, harf ve rakam"
          render={(props) => <PasswordInput {...props} autoComplete="new-password" value={form.password} onChange={update('password')} />}
        />
        <FormField
          label="Şifre tekrar"
          error={errors.passwordConfirm}
          render={(props) => (
            <PasswordInput {...props} autoComplete="new-password" value={form.passwordConfirm} onChange={update('passwordConfirm')} />
          )}
        />
        <div className="field--full">
          <Button type="submit" size="lg" block disabled={submitting}>
            <UserPlus size={18} aria-hidden="true" /> {submitting ? 'Kaydediliyor…' : 'Üye Ol'}
          </Button>
        </div>
      </form>

      <p className="auth__switch">
        Zaten hesabın var mı? <Link to={PATHS.login}>Giriş yap</Link>
      </p>
    </AuthShell>
  )
}
