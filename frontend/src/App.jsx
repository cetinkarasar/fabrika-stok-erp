import { useEffect, useState } from "react";
import axiosClient from "./api/axiosClient";
import { API_BASE_URL, endpoints } from "./api/endpoints";
import UrunTable from "./components/UrunTable";

export default function App() {
  const [urunler, setUrunler] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    async function fetchUrunler() {
      try {
        setLoading(true);
        const response = await axiosClient.get(endpoints.urunler);
        const rows = Array.isArray(response.data) ? response.data : [];
        setUrunler(rows);
      } catch (err) {
        setError(err?.message || "Urunler yuklenirken hata olustu.");
      } finally {
        setLoading(false);
      }
    }

    fetchUrunler();
  }, []);

  return (
    <main className="container">
      <h1>Urun Listesi</h1>
      <p className="meta">
        API: {API_BASE_URL}
        {endpoints.urunler}
      </p>

      {loading && <p>Yukleniyor...</p>}
      {!loading && error && <p className="error">{error}</p>}
      {!loading && !error && <UrunTable rows={urunler} />}
    </main>
  );
}
