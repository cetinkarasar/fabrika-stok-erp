import { Navigate, Route, Routes } from "react-router-dom";
import AppLayout from "./components/layout/AppLayout";
import DepoListeleme from "./components/DepoListeleme";
import DepoUrunTasima from "./components/DepoUrunTasima";
import UrunListeleme from "./components/UrunListeleme";

export default function App() {
  return (
    <AppLayout>
      <Routes>
        <Route path="/" element={<Navigate to="/urunler" replace />} />
        <Route path="/urunler" element={<UrunListeleme />} />
        <Route path="/depolar" element={<DepoListeleme />} />
        <Route path="/depolar/urun-tasima" element={<DepoUrunTasima />} />
      </Routes>
    </AppLayout>
  );
}
