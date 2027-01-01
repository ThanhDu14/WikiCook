import { useCallback, useEffect, useState, type ReactNode } from 'react';
import { Link, NavLink, Outlet, useLocation } from 'react-router-dom';
import { SessionExpiredDialog } from '@/features/auth/components/SessionExpiredDialog';
import { useSignOut } from '@/features/auth/hooks/useSignOut';
import { hasRole } from '@/features/auth/lib/roles';
import { useAuth } from '@/features/auth/useAuth';
import { Icon } from '@/shared/ui/Icon';
import { adminApi } from '../api/adminApi';
import { strings } from '../strings.vi';
import type { DashboardMetricsDto } from '../types';

export const ADMIN_BADGES_EVENT = 'admin:badges-refresh';

function NavIcon({ children }: { children: ReactNode }) {
  return (
    <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
      {children}
    </svg>
  );
}

const icons = {
  dashboard: (
    <NavIcon>
      <rect width="7" height="7" x="3" y="3" rx="1" />
      <rect width="7" height="7" x="14" y="3" rx="1" />
      <rect width="7" height="7" x="14" y="14" rx="1" />
      <rect width="7" height="7" x="3" y="14" rx="1" />
    </NavIcon>
  ),
  moderation: (
    <NavIcon>
      <path d="m3 17 2 2 4-4" />
      <path d="m3 7 2 2 4-4" />
      <path d="M13 6h8" />
      <path d="M13 12h8" />
      <path d="M13 18h8" />
    </NavIcon>
  ),
  reports: (
    <NavIcon>
      <path d="M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z" />
      <path d="M4 22v-7" />
    </NavIcon>
  ),
  proposals: (
    <NavIcon>
      <path d="M7 21h10" />
      <path d="M12 21a9 9 0 0 0 9-9H3a9 9 0 0 0 9 9Z" />
      <path d="M11.38 12a2.4 2.4 0 0 1-.4-4.77 2.4 2.4 0 0 1 3.2-2.77 2.4 2.4 0 0 1 3.47-.63 2.4 2.4 0 0 1 3.37 3.37 2.4 2.4 0 0 1-1.1 3.7 2.51 2.51 0 0 1 .03 1.1" />
      <path d="m13 12 4-4" />
    </NavIcon>
  ),
  users: (
    <NavIcon>
      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
      <path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </NavIcon>
  ),
  taxonomy: (
    <NavIcon>
      <path d="M12.586 2.586A2 2 0 0 0 11.172 2H4a2 2 0 0 0-2 2v7.172a2 2 0 0 0 .586 1.414l8.704 8.704a2.426 2.426 0 0 0 3.42 0l6.58-6.58a2.426 2.426 0 0 0 0-3.42z" />
      <circle cx="7.5" cy="7.5" r="1" />
    </NavIcon>
  ),
  featured: (
    <NavIcon>
      <path d="M12 17v5" />
      <path d="M9 10.76a2 2 0 0 1-1.11 1.79l-1.78.9A2 2 0 0 0 5 15.24V16a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1v-.76a2 2 0 0 0-1.11-1.79l-1.78-.9A2 2 0 0 1 15 10.76V7a1 1 0 0 1 1-1 2 2 0 0 0 0-4H8a2 2 0 0 0 0 4 1 1 0 0 1 1 1z" />
    </NavIcon>
  ),
  nutrition: (
    <NavIcon>
      <path d="M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.072-2.143-.224-4.054 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.153.433-2.294 1-3a2.5 2.5 0 0 0 2.5 2.5z" />
    </NavIcon>
  ),
  auditLogs: (
    <NavIcon>
      <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8" />
      <path d="M3 3v5h5" />
      <path d="M12 7v5l4 2" />
    </NavIcon>
  ),
};

interface SidebarItem {
  to: string;
  label: string;
  icon: ReactNode;
  end?: boolean;
  adminOnly?: boolean;
  badgeKey?: 'pendingRecipes' | 'openReports' | 'proposedIngredients';
}

const SIDEBAR_ITEMS: readonly SidebarItem[] = [
  { to: '/admin', label: strings.sidebar.dashboard, icon: icons.dashboard, end: true },
  { to: '/admin/moderation', label: strings.sidebar.moderation, icon: icons.moderation, badgeKey: 'pendingRecipes' },
  { to: '/admin/reports', label: strings.sidebar.reports, icon: icons.reports, badgeKey: 'openReports' },
  { to: '/admin/ingredient-proposals', label: strings.sidebar.proposals, icon: icons.proposals, badgeKey: 'proposedIngredients' },
  { to: '/admin/users', label: strings.sidebar.users, icon: icons.users },
  { to: '/admin/taxonomy', label: strings.sidebar.taxonomy, icon: icons.taxonomy, adminOnly: true },
  { to: '/admin/featured', label: strings.sidebar.featured, icon: icons.featured, adminOnly: true },
  { to: '/admin/nutrition', label: strings.sidebar.nutrition, icon: icons.nutrition, adminOnly: true },
  { to: '/admin/audit-logs', label: strings.sidebar.auditLogs, icon: icons.auditLogs, adminOnly: true },
];

export function AdminLayout() {
  const { account } = useAuth();
  const location = useLocation();
  const [metrics, setMetrics] = useState<DashboardMetricsDto | null>(null);
  const isAdministrator = hasRole(account, 'ADMINISTRATOR');
  const handleSignOut = useSignOut(isAdministrator ? '/login' : '/');

  const refreshBadges = useCallback(() => {
    let active = true;
    adminApi
      .getDashboardMetrics()
      .then((data) => {
        if (active) setMetrics(data);
      })
      .catch(() => {
        // Sidebar badges fail soft; individual pages surface API errors directly.
      });
    return () => {
      active = false;
    };
  }, []);

  useEffect(() => {
    const cancel = refreshBadges();
    const handler = () => {
      refreshBadges();
    };
    window.addEventListener(ADMIN_BADGES_EVENT, handler);
    return () => {
      cancel();
      window.removeEventListener(ADMIN_BADGES_EVENT, handler);
    };
  }, [location.pathname, refreshBadges]);

  const visibleItems = SIDEBAR_ITEMS.filter((item) => !item.adminOnly || isAdministrator);

  return (
    <div className="admin-layout min-h-screen flex flex-col">
      <div className="wk-desktop sx-desk flex-1">
        <aside className="sx-side" aria-label={strings.sidebar.ariaLabel}>
          <Link className="wk-logo" to={isAdministrator ? '/admin' : '/'} style={{ padding: '0 12px 16px' }}>
            Wiki<span>Cook</span>
          </Link>
          <p className="wk-eyebrow" style={{ padding: '0 12px 8px' }}>
            {strings.sidebar.eyebrow}
          </p>
          <nav className="wx-side" aria-label={strings.sidebar.ariaLabel}>
            {visibleItems.map((item) => {
              const count = item.badgeKey && metrics ? metrics[item.badgeKey] : null;
              return (
                <NavLink key={item.to} to={item.to} end={item.end} className="wk-navlink">
                  {item.icon}
                  <span>{item.label}</span>
                  {count !== null && count > 0 ? (
                    <span className="wk-badge wk-badge--pending" style={{ marginLeft: 'auto' }}>
                      {count}
                    </span>
                  ) : null}
                </NavLink>
              );
            })}
          </nav>
          <div className="admin-layout__account" style={{ marginTop: 'auto', paddingTop: 'var(--space-4)' }}>
            <hr className="wk-rule" style={{ margin: '8px 0' }} />
            {account ? (
              <p className="wk-caption wk-muted" style={{ padding: '0 12px 8px' }}>
                {account.displayName} · {account.role}
              </p>
            ) : null}
            {!isAdministrator ? (
              <Link to="/" className="wk-navlink">
                {strings.sidebar.backToSite}
              </Link>
            ) : null}
            <button type="button" className="wk-navlink admin-layout__logout" onClick={handleSignOut}>
              <Icon name="logout" />
              {strings.sidebar.signOut}
            </button>
          </div>
        </aside>
        <main id="main-content" className="sx-main">
          <Outlet />
        </main>
      </div>
      <SessionExpiredDialog />
    </div>
  );
}
