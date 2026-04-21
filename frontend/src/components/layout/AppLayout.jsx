import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { NavLink, useLocation } from "react-router-dom";
import axiosClient from "../../api/axiosClient";
import { endpoints } from "../../api/endpoints";
import { useAuth } from "../../context/AuthContext";
import { useToast } from "../../context/ToastContext";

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

function IconTransfer({ active }) {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M7 7h11" opacity={active ? 0.95 : 0.7} />
      <path d="M14 4l4 3-4 3" />
      <path d="M17 17H6" opacity={active ? 0.95 : 0.7} />
      <path d="M10 14l-4 3 4 3" />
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

function IconBell() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M18 8a6 6 0 0 0-12 0c0 7-3 8-3 8h18s-3-1-3-8" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" />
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
  const { showToast } = useToast();
  const location = useLocation();
  const [notifications, setNotifications] = useState([]);
  const [notifOpen, setNotifOpen] = useState(false);
  const notifRef = useRef(null);
  const seenIdsRef = useRef(new Set());
  const initializedRef = useRef(false);

  const notificationCount = notifications.length;

  const loadNotifications = useCallback(async () => {
    try {
      const { data } = await axiosClient.get(endpoints.notificationsCriticalStocks);
      const list = Array.isArray(data) ? data : [];
      setNotifications(list);
      const currentIds = new Set(list.map((x) => x.id).filter(Boolean));
      if (!initializedRef.current) {
        currentIds.forEach((id) => seenIdsRef.current.add(id));
        initializedRef.current = true;
        return;
      }
      list.forEach((n) => {
        if (!n?.id || seenIdsRef.current.has(n.id)) {
          return;
        }
        showToast(`Kritik Stok Uyarisi! ${n.title}: ${n.message}`, "error");
      });
      currentIds.forEach((id) => seenIdsRef.current.add(id));
    } catch {
      // Bildirimler ekrani bozmasin.
    }
  }, [showToast]);

  useEffect(() => {
    loadNotifications();
    const timer = window.setInterval(loadNotifications, 30000);
    return () => window.clearInterval(timer);
  }, [loadNotifications]);

  useEffect(() => {
    loadNotifications();
  }, [location.pathname, loadNotifications]);

  useEffect(() => {
    function handleClickOutside(e) {
      if (!notifRef.current?.contains(e.target)) {
        setNotifOpen(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const latestNotifications = useMemo(() => notifications.slice(0, 8), [notifications]);

  const acknowledgeNotification = async (notificationId) => {
    if (!notificationId) return;
    try {
      await axiosClient.post(endpoints.notificationsAcknowledge, { notificationId });
      setNotifications((prev) => prev.filter((n) => n.id !== notificationId));
      seenIdsRef.current.add(notificationId);
    } catch {
      showToast("Bildirim temizlenemedi.", "error");
    }
  };

  const acknowledgeAllNotifications = async () => {
    try {
      await axiosClient.post(endpoints.notificationsAcknowledgeAll);
      notifications.forEach((n) => n?.id && seenIdsRef.current.add(n.id));
      setNotifications([]);
    } catch {
      showToast("Bildirimler temizlenemedi.", "error");
    }
  };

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
          <NavLink to="/stok-hareketleri" className={sidebarLinkClass} title="Stok hareketleri (giriş/çıkış)">
            {({ isActive }) => (
              <>
                <IconActivity />
                <span className="app-sidebar__label">Stok hareketleri</span>
              </>
            )}
          </NavLink>
          <NavLink to="/depolar-arasi-transfer" className={sidebarLinkClass} title="Depolar arası transfer">
            {({ isActive }) => (
              <>
                <IconTransfer active={isActive} />
                <span className="app-sidebar__label">Depolar arası transfer</span>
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
            <div className="notif" ref={notifRef}>
              <button type="button" className="notif__btn" aria-label="Bildirimler" onClick={() => setNotifOpen((v) => !v)}>
                <IconBell />
                {notificationCount > 0 && <span className="notif__badge">{notificationCount}</span>}
              </button>
              {notifOpen && (
                <div className="notif__menu">
                  <div className="notif__head">
                    <span>Kritik stok bildirimleri</span>
                    {latestNotifications.length > 0 && (
                      <button type="button" className="notif__clear" onClick={acknowledgeAllNotifications}>
                        Tumunu temizle
                      </button>
                    )}
                  </div>
                  {latestNotifications.length === 0 ? (
                    <div className="notif__empty">Bildirim yok.</div>
                  ) : (
                    latestNotifications.map((n) => (
                      <div key={n.id || `${n.title}-${n.createdAt}`} className="notif__item">
                        <div className="notif__item-title">{n.title || "Kritik Stok Uyarisi"}</div>
                        <div className="notif__item-msg">{n.message}</div>
                        <div className="notif__item-actions">
                          <button type="button" className="notif__ok" onClick={() => acknowledgeNotification(n.id)}>
                            Tamam, anladim
                          </button>
                        </div>
                      </div>
                    ))
                  )}
                </div>
              )}
            </div>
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
