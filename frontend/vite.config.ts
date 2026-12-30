import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    // Mirrors the routes in web/nginx.conf.
    proxy: {
      '/api': {
        target: process.env.VITE_API_BASE || 'http://localhost:8080',
        changeOrigin: true
      },
      '/file-manager/backend': {
        target: 'http://localhost:8081',
        ws: true,
        rewrite: (path) => path.replace(/^\/file-manager\/backend\/?/, '/')
      },
      '/file-manager/': {
        target: 'http://localhost:9000',
        rewrite: (path) => path.replace(/^\/file-manager/, '')
      }
    }
  }
});
