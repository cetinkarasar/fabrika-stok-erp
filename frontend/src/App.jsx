import AppLayout from "./components/layout/AppLayout";
import LoginPage from "./components/LoginPage";
import UrunListeleme from "./components/UrunListeleme";
import { useAuth } from "./context/AuthContext";

function AuthenticatedApp() {
  return (
    <AppLayout>
      <UrunListeleme />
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
