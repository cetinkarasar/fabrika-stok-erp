import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import axiosClient from "../api/axiosClient";
import {
  clearToken,
  getStoredUsername,
  getToken,
  setStoredUsername,
  setToken as persistToken,
} from "../auth/tokenStorage";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setTokenState] = useState(() => getToken());
  const [username, setUsername] = useState(() => getStoredUsername());

  const logout = useCallback(() => {
    clearToken();
    setTokenState(null);
    setUsername("");
  }, []);

  const login = useCallback(async (user, password) => {
    const { data } = await axiosClient.post("/api/auth/login", {
      username: user.trim(),
      password,
    });
    persistToken(data.accessToken);
    const label = user.trim();
    setStoredUsername(label);
    setTokenState(data.accessToken);
    setUsername(label);
  }, []);

  useEffect(() => {
    const onExpired = () => {
      clearToken();
      setTokenState(null);
      setUsername("");
    };
    window.addEventListener("fabrika:auth-expired", onExpired);
    return () => window.removeEventListener("fabrika:auth-expired", onExpired);
  }, []);

  const value = useMemo(
    () => ({
      token,
      username,
      isAuthenticated: Boolean(token),
      login,
      logout,
    }),
    [token, username, login, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth AuthProvider icinde kullanilmalidir.");
  }
  return ctx;
}
