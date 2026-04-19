import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

const apiTarget = "http://localhost:8080";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5453,
    strictPort: true,
    host: true,
    proxy: {
      "/depolar": { target: apiTarget, changeOrigin: true },
      "/urunler": { target: apiTarget, changeOrigin: true },
      "/sorumlular": { target: apiTarget, changeOrigin: true },
      "/tedarikciler": { target: apiTarget, changeOrigin: true },
      "/tedarikler": { target: apiTarget, changeOrigin: true },
      "/stokhareketleri": { target: apiTarget, changeOrigin: true },
      "/audit-logs": { target: apiTarget, changeOrigin: true },
      "/api": { target: apiTarget, changeOrigin: true },
    },
  },
});
