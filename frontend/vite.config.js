import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  const apiTarget = (env.VITE_API_TARGET || "http://localhost:8080").replace(/\/$/, "");

/**
 * React Router ile aynı path'te API proxy'si var; tarayici sayfa (text/html) isteyince
 * istegi Spring'e yollamak yerine SPA index'ini dondurur. Axios JSON istekleri proxy'den gecer.
 */
function spaHtmlBypass(req) {
  const accept = req.headers?.accept;
  if (typeof accept === "string" && accept.includes("text/html")) {
    return "/index.html";
  }
}

function apiProxy() {
  return {
    target: apiTarget,
    changeOrigin: true,
    bypass: spaHtmlBypass,
  };
}

  const proxy = {
    "/stock-movements": apiProxy(),
    "/products": apiProxy(),
    "/warehouses": apiProxy(),
    "/depolar": apiProxy(),
    "/urunler": apiProxy(),
    "/sorumlular": apiProxy(),
    "/tedarikciler": apiProxy(),
    "/depo-sorumlulari": apiProxy(),
    "/tedarikler": apiProxy(),
    "/stokhareketleri": apiProxy(),
    "/audit-logs": apiProxy(),
    "/api": apiProxy(),
  };

  return {
    plugins: [react()],
    server: {
      port: 5453,
      strictPort: true,
      host: true,
      proxy,
    },
    preview: {
      port: 5453,
      proxy,
    },
  };
});
