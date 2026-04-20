import React, { useState } from "react";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const { login } = useAuth();
  const [username, setUsername] = useState("admin");
  const [password, setPassword] = useState("admin123");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      await login(username, password);
    } catch (err) {
      const data = err?.response?.data;
      const fromBody =
        typeof data === "string"
          ? data
          : data && typeof data === "object"
            ? data.message || data.error || data.detail
            : null;
      let msg =
        (typeof fromBody === "string" && fromBody.trim() ? fromBody.trim() : null) ||
        (err?.response?.status === 401 ? "Kullanici adi veya sifre hatali." : null) ||
        (err?.response?.status === 503
          ? "Sunucu veritabanina baglanamiyor; Postgres (docker compose) ayakta mi kontrol edin."
          : null) ||
        err?.message ||
        "Giris yapilamadi.";
      if (typeof msg === "string" && msg.includes("No static resource")) {
        msg +=
          " Backend (8080) guncel Fabrika Spring Boot olmayabilir; calisan Java surecini durdurup fabrika klasorunde mvn spring-boot:run ile yeniden baslatin. Kontrol: tarayicida GET http://localhost:8080/api/auth/health JSON { auth: ok } donmeli.";
      }
      setError(msg);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-card__brand">FS</div>
        <h1 className="login-card__title">Fabrika Stok ERP</h1>
        <p className="login-card__subtitle">Devam etmek icin giris yapin</p>
        <form className="login-form" onSubmit={handleSubmit}>
          {error ? (
            <div className="login-form__error" role="alert">
              {error}
            </div>
          ) : null}
          <label className="login-form__label">
            Kullanici adi
            <input
              className="login-form__input"
              type="text"
              autoComplete="username"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </label>
          <label className="login-form__label">
            Sifre
            <input
              className="login-form__input"
              type="password"
              autoComplete="current-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </label>
          <button className="login-form__submit" type="submit" disabled={loading}>
            {loading ? "Giris yapiliyor..." : "Giris yap"}
          </button>
        </form>
        <p className="login-card__hint">Varsayilan hesap: admin / admin123</p>
      </div>
    </div>
  );
}
