import { Navigate, Route, Routes } from "react-router-dom";
import AppLayout from "./components/layout/AppLayout";
import AdminHomePage from "./components/AdminHomePage";
import DepoListeleme from "./components/DepoListeleme";
import LoginPage from "./components/LoginPage";
import StokHareketleri from "./components/StokHareketleri";
import WarehouseTransferPage from "./components/WarehouseTransferPage";
import UrunListeleme from "./components/UrunListeleme";
import { useAuth } from "./context/AuthContext";

function AuthenticatedApp() {
  return (
    <AppLayout>
      <Routes>
        <Route path="/" element={<AdminHomePage />} />
        <Route path="/urunler" element={<UrunListeleme />} />
        <Route path="/stok-hareketleri" element={<StokHareketleri />} />
        <Route path="/depolar-arasi-transfer" element={<WarehouseTransferPage />} />
        <Route path="/depolar" element={<DepoListeleme />} />
        <Route path="/depolar/urun-tasima" element={<Navigate to="/stok-hareketleri" replace />} />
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
