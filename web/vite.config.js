import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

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
