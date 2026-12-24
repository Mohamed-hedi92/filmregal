import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Gleiche Herkunft wie im Betrieb: So funktioniert das Besucher-Cookie ohne CORS.
    proxy: { '/movies': 'http://localhost:8081' },
  },
})
