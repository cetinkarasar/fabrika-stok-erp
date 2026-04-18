# React Frontend (Axios)

Bu klasor, backend `http://localhost:8080` uzerinden urun listesini ceker.

## Yapilandirma

- Gelistirme sunucusu: **http://localhost:5453** (`vite.config.js`)
- API tabani: `frontend/.env.development` icinde `VITE_API_BASE_URL=http://localhost:8080`
- Endpoint path sabitleri: `src/api/endpoints.js`

## Calistirma

1. Node.js 18+ ve `npm` kurulu olmali.
2. Backend ayakta olsun: `fabrika` icinde `.\mvnw.cmd spring-boot:run ...` (port 8080).
3. Bu klasorde:

```bash
npm install
npm run dev
```

4. Tarayici: [http://localhost:5453](http://localhost:5453)

Tarayici `5453` uzerinden `8080`e dogrudan istek atar; backend tarafinda `localhost:5453` icin CORS aciktir (`WebCorsConfig`).
