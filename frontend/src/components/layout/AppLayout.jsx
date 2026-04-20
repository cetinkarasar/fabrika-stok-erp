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

function IconActivity() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <polyline points="22 12 18 12 15 21 9 3 6 12 2 12" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

function IconSupplier({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 21h18M4 21V10l2-6h12l2 6v11" />
      <path d="M7 4V3a2 2 0 0 1 2-2h6a2 2 0 0 1 2 2v1" />
      <path d="M7 14h4M7 18h10" opacity={active ? 1 : 0.85} />
      <path d="M12 10v4" strokeLinecap="round" />
    </svg>
  );
}

function IconDepoSorumlusu({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M4 22V10l8-5 8 5v12" opacity={active ? 1 : 0.9} />
      <path d="M9 22v-8h6v8" />
      <circle cx="12" cy="7" r="2.5" fill={active ? "currentColor" : "none"} />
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
          <NavLink to="/dashboard" end className={sidebarLinkClass} title="Ana sayfa">
            {({ isActive }) => (
              <>
                <IconHome active={isActive} />
                <span className="app-sidebar__label">Ana sayfa</span>
              </>
            )}
          </NavLink>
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
          <NavLink to="/stok-hareketleri" className={sidebarLinkClass} title="Stok hareketleri (giriş/çıkış)">
            {({ isActive }) => (
              <>
                <IconActivity />
                <span className="app-sidebar__label">Stok hareketleri</span>
              </>
            )}
          </NavLink>
          <NavLink to="/tedarikciler" end className={sidebarLinkClass} title="Tedarikçiler">
            {({ isActive }) => (
              <>
                <IconSupplier active={isActive} />
                <span className="app-sidebar__label">Tedarikçiler</span>
              </>
            )}
          </NavLink>
          <NavLink to="/depo-sorumlulari" end className={sidebarLinkClass} title="Depo sorumluları">
            {({ isActive }) => (
              <>
                <IconDepoSorumlusu active={isActive} />
                <span className="app-sidebar__label">Depo sorumluları</span>
              </>
            )}
          </NavLink>
          <span className="app-sidebar__sep" aria-hidden />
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
