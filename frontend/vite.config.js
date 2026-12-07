import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  const { CAMPUS_BACKEND_URL } = loadEnv(mode, process.cwd(), 'CAMPUS_')
  const target = CAMPUS_BACKEND_URL || 'http://127.0.0.1:8080/campus-loop'
  const proxyOptions = {
    target,
    changeOrigin: true,
    cookiePathRewrite: '/',
    configure(proxy) {
      proxy.on('proxyReq', (request, req) => {
        const origin = req.headers.origin
        const referer = req.headers.referer
        const isAllowedLocal = (value) => {
          if (!value) return true
          try {
            const url = new URL(value)
            return ['localhost', '127.0.0.1'].includes(url.hostname) && url.port === '5173'
          } catch {
            return false
          }
        }
        if (isAllowedLocal(origin) && isAllowedLocal(referer)) {
          request.setHeader('Origin', new URL(target).origin)
          request.setHeader('Referer', target.replace(/\/$/, '') + '/')
        }
      })
    },
  }
  return {
    base: './',
    plugins: [vue()],
    server: {
      port: 5173,
      proxy: {
        '/api': proxyOptions,
        '/upload': proxyOptions,
        '/static': proxyOptions,
      },
    },
  }
})
