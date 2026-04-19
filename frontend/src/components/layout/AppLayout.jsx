import React from "react";
import { useAuth } from "../../context/AuthContext";

function IconHome() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 9.5L12 3l9 6.5V21H3V9.5z" />
      <path d="M9 21V12h6v9" />
    </svg>
  );
}

function IconPanel() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <rect x="3" y="3" width="7" height="18" rx="1" />
      <rect x="14" y="3" width="7" height="11" rx="1" />
    </svg>
  );
}

function IconPackage({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill={active ? "currentColor" : "none"} stroke="currentColor" strokeWidth="2">
      <path d="M21 8l-9-5-9 5 9 5 9-5z" />
      <path d="M3 8v8l9 5 9-5V8" />
      <path d="M12 13V3" />
    </svg>
  );
}

function IconFile() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8l-6-6z" />
      <path d="M14 2v6h6M16 13H8M16 17H8M10 9H8" />
    </svg>
  );
}

function IconUsers() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  );
}

function IconLogout() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9" />
    </svg>
  );
}

function initials(name) {
  if (!name || typeof name !== "string") return "?";
  const parts = name.trim().split(/\s+/);
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }
  return name.slice(0, 2).toUpperCase();
}

export default function AppLayout({ children }) {
  const { username, logout } = useAuth();

  return (
    <div className="app-shell">
      <aside className="app-sidebar" aria-label="Ana menü">
        <div className="app-sidebar__brand">FS</div>
        <nav className="app-sidebar__nav">
          <button type="button" className="app-sidebar__link" title="Ana sayfa">
            <IconHome />
          </button>
          <button type="button" className="app-sidebar__link" title="Panel">
            <IconPanel />
          </button>
          <button type="button" className="app-sidebar__link app-sidebar__link--active" title="Ürünler">
            <IconPackage active />
          </button>
          <button type="button" className="app-sidebar__link" title="Belgeler">
            <IconFile />
          </button>
          <button type="button" className="app-sidebar__link" title="Kullanıcılar">
            <IconUsers />
          </button>
          <button
            type="button"
            className="app-sidebar__link app-sidebar__link--danger"
            title="Çıkış"
            aria-label="Çıkış yap"
            onClick={() => logout()}
          >
            <IconLogout />
          </button>
        </nav>
      </aside>
      <div className="app-main-col">
        <header className="app-header">
          <span className="app-header__title">FABRİKA STOK ERP</span>
          <div className="app-header__user">
            <span className="app-header__role">{username || "Kullanici"}</span>
            <div className="app-header__avatar" aria-hidden>
              {initials(username)}
            </div>
          </div>
        </header>
        <div className="app-content">{children}</div>
      </div>
    </div>
  );
}
