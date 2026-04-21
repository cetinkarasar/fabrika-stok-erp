import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  const apiTarget = (env.VITE_API_TARGET || "http://localhost:8080").replace(/\/$/, "");

  const proxy = {
    "/stock-movements": { target: apiTarget, changeOrigin: true },
    "/warehouse-transfers": { target: apiTarget, changeOrigin: true },
    "/products": { target: apiTarget, changeOrigin: true },
    "/warehouses": { target: apiTarget, changeOrigin: true },
    "/depolar": { target: apiTarget, changeOrigin: true },
    "/urunler": { target: apiTarget, changeOrigin: true },
    "/sorumlular": { target: apiTarget, changeOrigin: true },
    "/tedarikciler": { target: apiTarget, changeOrigin: true },
    "/tedarikler": { target: apiTarget, changeOrigin: true },
    "/stokhareketleri": { target: apiTarget, changeOrigin: true },
    "/audit-logs": { target: apiTarget, changeOrigin: true },
    "/api": { target: apiTarget, changeOrigin: true },
  };

  return {
    appType: "spa",
    base: "/",
    plugins: [react()],
    server: {
      port: 5453,
      strictPort: true,
      host: true,
      proxy,
    },
    preview: {
      port: 5453,
      strictPort: true,
      host: true,
      proxy,
    },
  };
});
