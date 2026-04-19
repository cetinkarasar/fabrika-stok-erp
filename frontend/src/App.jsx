import { Route, Routes } from "react-router-dom";
import AppLayout from "./components/layout/AppLayout";
import DepoListeleme from "./components/DepoListeleme";
import AdminHomePage from "./components/AdminHomePage";
import DepoUrunTasima from "./components/DepoUrunTasima";
import LoginPage from "./components/LoginPage";
import UrunListeleme from "./components/UrunListeleme";
import { useAuth } from "./context/AuthContext";

function AuthenticatedApp() {
  return (
    <AppLayout>
      <Routes>
        <Route path="/" element={<AdminHomePage />} />
        <Route path="/urunler" element={<UrunListeleme />} />
        <Route path="/depolar" element={<DepoListeleme />} />
        <Route path="/depolar/urun-tasima" element={<DepoUrunTasima />} />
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
