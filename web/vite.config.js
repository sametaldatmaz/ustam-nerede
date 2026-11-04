import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// Site iki şekilde çalışır; ikisinde de /api istekleri Spring Boot backend'e
// (varsayılan localhost:8081) aktarılır:
//   npm run dev   -> geliştirme sunucusu, localhost:5173 (anında yenilenir)
//   npm run serve -> derlenmiş site, localhost:8080
// Tarayıcı yalnızca sitenin adresiyle konuştuğu için backend'de CORS ayarı gerekmez.
// strictPort: port doluysa başka porta kaçmaz, hata verir (o portu kullanan uygulama ezilmez).
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const apiProxy = {
    '/api': { target: env.VITE_BACKEND_URL || 'http://localhost:8081', changeOrigin: true },
  }

  return {
    plugins: [react()],
    server: { port: 5173, strictPort: true, proxy: apiProxy },
    preview: { port: 8080, strictPort: true, proxy: apiProxy },
  }
})
