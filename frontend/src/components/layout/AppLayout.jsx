import React from "react";
import { NavLink } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

function IconHome({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill={active ? "currentColor" : "none"} stroke="currentColor" strokeWidth="2">
      <path d="M3 9.5L12 3l9 6.5V21H3V9.5z" opacity={active ? 0.95 : 1} />
      <path d="M9 21V12h6v9" />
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

function IconWarehouse({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M2 22V20l10-8 10 8v2" />
      <path d="M6 22V11.5" />
      <path d="M18 22V11.5" />
      <path d="M10 22v-6h4v6" />
      <path d="M2 20h20" opacity={active ? 0.9 : 0.6} />
    </svg>
  );
}

function IconTruck({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M14 18V6a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2v11a1 1 0 0 0 1 1h2" />
      <path d="M15 18h2" />
      <path d="M19 18h2a1 1 0 0 0 1-1v-3.18a1 1 0 0 0-.52-.87l-3.12-1.8a1 1 0 0 0-.5-.15H15" />
      <circle cx="7.5" cy="18.5" r="2.5" fill={active ? "currentColor" : "none"} />
      <circle cx="17.5" cy="18.5" r="2.5" fill={active ? "currentColor" : "none"} />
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

function sidebarLinkClass({ isActive }) {
  return `app-sidebar__link${isActive ? " app-sidebar__link--active" : ""}`;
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
        <div className="app-sidebar__brand-row">
          <div className="app-sidebar__brand-icon" aria-hidden>
            FS
          </div>
          <div className="app-sidebar__brand-text">
            <span className="app-sidebar__brand-title">Factory Stock</span>
            <span className="app-sidebar__brand-sub">ERP</span>
          </div>
        </div>
        <nav className="app-sidebar__nav">
          <NavLink to="/urunler" end className={sidebarLinkClass} title="Ürünler">
            {({ isActive }) => (
              <>
                <IconPackage active={isActive} />
                <span className="app-sidebar__label">Ürünler</span>
              </>
            )}
          </NavLink>
          <NavLink to="/depolar" end className={sidebarLinkClass} title="Depolar">
            {({ isActive }) => (
              <>
                <IconWarehouse active={isActive} />
                <span className="app-sidebar__label">Depolar</span>
              </>
            )}
          </NavLink>
          <NavLink to="/depolar/urun-tasima" className={sidebarLinkClass} title="Depoya ürün taşı">
            {({ isActive }) => (
              <>
                <IconTruck active={isActive} />
                <span className="app-sidebar__label">Depoya taşı</span>
              </>
            )}
          </NavLink>
          <span className="app-sidebar__sep" aria-hidden />
          <NavLink to="/" end className={sidebarLinkClass} title="Ana sayfa">
            {({ isActive }) => (
              <>
                <IconHome active={isActive} />
                <span className="app-sidebar__label">Ana sayfa</span>
              </>
            )}
          </NavLink>
          <button type="button" className="app-sidebar__link app-sidebar__link--muted" title="Kullanıcılar (yakında)" disabled>
            <IconUsers />
            <span className="app-sidebar__label">Kullanıcılar</span>
          </button>
          <button
            type="button"
            className="app-sidebar__link app-sidebar__link--danger"
            title="Çıkış"
            aria-label="Çıkış yap"
            onClick={() => logout()}
          >
            <IconLogout />
            <span className="app-sidebar__label">Çıkış</span>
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
        <main className="app-content">{children}</main>
      </div>
    </div>
  );
}
