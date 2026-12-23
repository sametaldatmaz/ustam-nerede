import './auth.css'

export default function AuthShell({ title, subtitle, children }) {
  return (
    <main className="page">
      <div className="container section">
        <section className="auth__panel">
          <h1>{title}</h1>
          {subtitle && <p className="auth__subtitle">{subtitle}</p>}
          {children}
        </section>
      </div>
    </main>
  )
}
