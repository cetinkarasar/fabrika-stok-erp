import { Navigate, Route, Routes } from "react-router-dom";
import AdminHomePage from "./components/AdminHomePage";
import DashboardPage from "./components/DashboardPage";
import DepoListeleme from "./components/DepoListeleme";
import DepoSorumlusuListeleme from "./components/DepoSorumlusuListeleme";
import DepoUrunTasima from "./components/DepoUrunTasima";
import LoginPage from "./components/LoginPage";
import StokHareketleri from "./components/StokHareketleri";
import TedarikciListeleme from "./components/TedarikciListeleme";
import UrunListeleme from "./components/UrunListeleme";
import AppLayout from "./components/layout/AppLayout";
import { useAuth } from "./context/AuthContext";

function AuthenticatedApp() {
  return (
    <AppLayout>
      <Routes>
        <Route path="/" element={<AdminHomePage />} />
        <Route path="/dashboard" element={<DashboardPage />} />
        <Route path="/urunler" element={<UrunListeleme />} />
        <Route path="/stok-hareketleri" element={<StokHareketleri />} />
        <Route path="/depolar" element={<DepoListeleme />} />
        <Route path="/depolar/urun-tasima" element={<DepoUrunTasima />} />
        <Route path="/tedarikciler" element={<TedarikciListeleme />} />
        <Route path="/depo-sorumlulari" element={<DepoSorumlusuListeleme />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AppLayout>
  );
}

export default function App() {
  const { isAuthenticated } = useAuth();
  if (!isAuthenticated) {
    return <LoginPage />;
  }
  return <AuthenticatedApp />;
}
