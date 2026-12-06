import { useCallback, useEffect, useState } from 'react';
import { hasRole } from '@/features/auth/lib/roles';
import type { Role } from '@/features/auth/types';
import { useAuth } from '@/features/auth/useAuth';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import {
  formatShortDate,
  getErrorMessage,
  isReauthRequiredError,
} from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { AdminAccountStatus, AdminUserDossierDto, AdminUserPageDto } from '../types';

const PAGE_SIZE = 20;
const ROLES: Role[] = ['MEMBER', 'CONTRIBUTOR', 'MODERATOR', 'ADMINISTRATOR'];
const STATUSES: AdminAccountStatus[] = ['ACTIVE', 'SUSPENDED', 'BANNED'];
const SUSPEND_DAY_PRESETS = [1, 7, 14, 30] as const;

type ActionModal =
  | { type: 'SUSPEND' }
  | { type: 'BAN' }
  | { type: 'REINSTATE' }
  | null;

type PendingReauthAction = () => Promise<void>;

export function AdminUsersPage() {
  const { account } = useAuth();
  const isAdministrator = hasRole(account, 'ADMINISTRATOR');

  const [rawQuery, setRawQuery] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [roleFilter, setRoleFilter] = useState<Role | ''>('');
  const [statusFilter, setStatusFilter] = useState<AdminAccountStatus | ''>('');
  const [page, setPage] = useState(0);

  const [data, setData] = useState<AdminUserPageDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [selectedUserId, setSelectedUserId] = useState<number | null>(null);
  const [dossier, setDossier] = useState<AdminUserDossierDto | null>(null);
  const [dossierLoading, setDossierLoading] = useState(false);

  const [selectedRole, setSelectedRole] = useState<Role>('MEMBER');
  const [modal, setModal] = useState<ActionModal>(null);
  const [suspendDays, setSuspendDays] = useState<number>(7);
  const [reason, setReason] = useState('');
  const [banConfirmed, setBanConfirmed] = useState(false);
  const [actionError, setActionError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  // Re-authentication modal state for 403 REAUTH_REQUIRED
  const [pendingReauth, setPendingReauth] = useState<PendingReauthAction | null>(null);
  const [reauthPassword, setReauthPassword] = useState('');
  const [reauthError, setReauthError] = useState<string | null>(null);

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setDebouncedQuery(rawQuery.trim());
      setPage(0);
    }, 300);
    return () => window.clearTimeout(timer);
  }, [rawQuery]);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        setLoading(true);
        setError(null);
        return adminApi.searchUsers({
          query: debouncedQuery,
          role: roleFilter,
          status: statusFilter,
          page,
          size: PAGE_SIZE,
        });
      })
      .then((response) => {
        if (active && response !== undefined) setData(response);
      })
      .catch((err) => {
        if (active) setError(getErrorMessage(err, strings.common.loadError));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [debouncedQuery, roleFilter, statusFilter, page]);

  const loadUsers = useCallback(async () => {
    const response = await adminApi.searchUsers({
      query: debouncedQuery,
      role: roleFilter,
      status: statusFilter,
      page,
      size: PAGE_SIZE,
    });
    setData(response);
  }, [debouncedQuery, roleFilter, statusFilter, page]);

  const loadDossier = useCallback(async (userId: number) => {
    setDossierLoading(true);
    try {
      const response = await adminApi.getUserDossier(userId);
      setDossier(response);
      setSelectedRole(response.role);
    } catch (err) {
      setError(getErrorMessage(err, strings.common.loadError));
    } finally {
      setDossierLoading(false);
    }
  }, []);

  const selectUser = (userId: number) => {
    setSelectedUserId(userId);
    setActionError(null);
    void loadDossier(userId);
  };

  const runPrivilegedAction = async (operation: PendingReauthAction) => {
    setBusy(true);
    setActionError(null);
    try {
      await operation();
      setModal(null);
      setReason('');
      setBanConfirmed(false);
      await loadUsers();
      if (selectedUserId) {
        await loadDossier(selectedUserId);
      }
    } catch (err) {
      if (isReauthRequiredError(err)) {
        setPendingReauth(() => operation);
        setReauthPassword('');
        setReauthError(null);
      } else {
        setActionError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setBusy(false);
    }
  };

  const handleSaveRole = () => {
    if (!dossier) return;
    const targetId = dossier.id;
    const roleToSet = selectedRole;
    void runPrivilegedAction(async () => {
      await adminApi.changeUserRole(targetId, roleToSet);
    });
  };

  const handleModalSubmit = () => {
    if (!dossier || !modal) return;
    const targetId = dossier.id;
    const trimmedReason = reason.trim();

    if (modal.type === 'SUSPEND') {
      if (!trimmedReason) {
        setActionError(strings.users.suspendModal.reasonLabel);
        return;
      }
      const endsAt = new Date(Date.now() + suspendDays * 86_400_000).toISOString();
      void runPrivilegedAction(async () => {
        await adminApi.suspendUser(targetId, { reason: trimmedReason, endsAt });
      });
    } else if (modal.type === 'BAN') {
      if (!trimmedReason || !banConfirmed) {
        setActionError(strings.users.banModal.reasonLabel);
        return;
      }
      void runPrivilegedAction(async () => {
        await adminApi.banUser(targetId, { reason: trimmedReason });
      });
    } else if (modal.type === 'REINSTATE') {
      void runPrivilegedAction(async () => {
        await adminApi.reinstateUser(targetId, trimmedReason ? { reason: trimmedReason } : {});
      });
    }
  };

  const handleReauthSubmit = async () => {
    if (!pendingReauth || !reauthPassword) return;
    setBusy(true);
    setReauthError(null);
    try {
      await adminApi.reauthenticate(reauthPassword);
      const op = pendingReauth;
      setPendingReauth(null);
      setReauthPassword('');
      await op();
      setModal(null);
      setReason('');
      setBanConfirmed(false);
      await loadUsers();
      if (selectedUserId) {
        await loadDossier(selectedUserId);
      }
    } catch (err) {
      setReauthError(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  const isSelf = dossier !== null && account !== null && dossier.id === account.id;

  return (
    <section className="sx-stack">
      <div className="sx-between" style={{ flexWrap: 'wrap', gap: 'var(--space-3)' }}>
        <h1>{strings.users.title}</h1>
        <div className="sx-row" style={{ flexWrap: 'wrap' }}>
          <div className="wk-search" style={{ width: 260 }}>
            <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
              <circle cx="11" cy="11" r="8" />
              <path d="m21 21-4.3-4.3" />
            </svg>
            <input
              className="wk-input"
              placeholder={strings.users.searchPlaceholder}
              aria-label={strings.users.searchAria}
              value={rawQuery}
              onChange={(e) => setRawQuery(e.target.value)}
            />
          </div>
          <select
            className="wk-select"
            style={{ width: 170 }}
            aria-label={strings.users.columns.role}
            value={roleFilter}
            onChange={(e) => {
              setRoleFilter(e.target.value as Role | '');
              setPage(0);
            }}
          >
            <option value="">{strings.users.allRoles}</option>
            {ROLES.map((r) => (
              <option key={r} value={r}>
                {strings.users.roles[r]}
              </option>
            ))}
          </select>
          <select
            className="wk-select"
            style={{ width: 170 }}
            aria-label={strings.users.columns.status}
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value as AdminAccountStatus | '');
              setPage(0);
            }}
          >
            <option value="">{strings.users.allStatuses}</option>
            {STATUSES.map((s) => (
              <option key={s} value={s}>
                {strings.users.statuses[s]}
              </option>
            ))}
          </select>
        </div>
      </div>

      {error ? (
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
        </Banner>
      ) : null}

      <div style={{ display: 'grid', gridTemplateColumns: 'minmax(0, 1.5fr) minmax(0, 1fr)', gap: '24px' }}>
        <div className="sx-stack">
          {loading ? (
            <p role="status" className="wk-muted">
              {strings.common.loading}
            </p>
          ) : data && data.items.length === 0 ? (
            <div className="wk-state">
              <p>{strings.users.empty}</p>
            </div>
          ) : data ? (
            <>
              <div style={{ overflowX: 'auto' }}>
                <table className="sx-table">
                  <thead>
                    <tr>
                      <th>{strings.users.columns.name}</th>
                      <th>{strings.users.columns.email}</th>
                      <th>{strings.users.columns.role}</th>
                      <th>{strings.users.columns.status}</th>
                      <th>{strings.users.columns.recipes}</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.items.map((u) => {
                      const badgeClass =
                        u.status === 'ACTIVE'
                          ? 'wk-badge--published'
                          : u.status === 'SUSPENDED'
                            ? 'wk-badge--pending'
                            : 'wk-badge--rejected';
                      const statusText =
                        u.status === 'SUSPENDED' && u.activeSanctionEndsAt
                          ? strings.users.suspendedUntil(formatShortDate(u.activeSanctionEndsAt))
                          : strings.users.statuses[u.status];
                      return (
                        <tr key={u.id}>
                          <td>
                            <button type="button" className="wk-link" onClick={() => selectUser(u.id)}>
                              {u.displayName}
                            </button>
                          </td>
                          <td>{u.maskedEmail}</td>
                          <td>{strings.users.roles[u.role] ?? u.role}</td>
                          <td>
                            <span className={`wk-badge ${badgeClass} wk-badge--status`}>{statusText}</span>
                          </td>
                          <td>{u.publishedRecipeCount}</td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </div>

              {data.totalPages > 1 ? (
                <nav className="wk-pagination" aria-label={strings.common.paginationLabel}>
                  <button
                    type="button"
                    className="wk-btn wk-btn--ghost wk-btn--sm"
                    disabled={page <= 0}
                    onClick={() => setPage((p) => Math.max(0, p - 1))}
                  >
                    {strings.common.prevPage}
                  </button>
                  <span aria-current="page">{strings.common.pageSummary(page, data.totalPages)}</span>
                  <button
                    type="button"
                    className="wk-btn wk-btn--ghost wk-btn--sm"
                    disabled={page + 1 >= data.totalPages}
                    onClick={() => setPage((p) => p + 1)}
                  >
                    {strings.common.nextPage}
                  </button>
                </nav>
              ) : null}
            </>
          ) : null}
        </div>

        <aside className="sx-card sx-stack" style={{ alignSelf: 'start' }}>
          {dossierLoading ? (
            <p role="status" className="wk-muted">
              {strings.common.loading}
            </p>
          ) : !dossier ? (
            <p className="wk-muted">{strings.users.dossier.selectPrompt}</p>
          ) : (
            <>
              <div className="sx-row">
                <span className="wk-avatar">{dossier.displayName.slice(0, 2).toUpperCase()}</span>
                <div>
                  <strong>{dossier.displayName}</strong>
                  <p className="wk-caption wk-muted">{dossier.maskedEmail}</p>
                  <p className="wk-small wk-muted">
                    {strings.users.dossier.summaryLine(
                      formatShortDate(dossier.createdAt),
                      dossier.publishedRecipeCount,
                      dossier.reviewCount,
                    )}
                  </p>
                </div>
              </div>

              <p className="wk-small">{strings.users.dossier.statsLine(dossier.warningCount, dossier.openReportCount)}</p>

              <div>
                <p className="wk-eyebrow">{strings.users.dossier.historyHeading}</p>
                {dossier.history.length === 0 ? (
                  <p className="wk-small wk-muted">{strings.users.dossier.historyEmpty}</p>
                ) : (
                  <ul style={{ margin: '6px 0 0', paddingLeft: 18, fontSize: 13 }}>
                    {dossier.history.map((h, i) => (
                      <li key={`${h.occurredAt}-${i}`}>
                        {h.kindOrAction} · {formatShortDate(h.occurredAt)}
                        {h.reason ? ` — ${h.reason}` : ''}
                      </li>
                    ))}
                  </ul>
                )}
              </div>

              {actionError && !modal ? <p className="wk-error">{actionError}</p> : null}

              {isAdministrator && !isSelf ? (
                <div className="wk-field">
                  <label className="wk-label" htmlFor="dossier-role-select">
                    {strings.users.dossier.roleLabel}
                  </label>
                  <div className="sx-row">
                    <select
                      id="dossier-role-select"
                      className="wk-select"
                      disabled={busy}
                      value={selectedRole}
                      onChange={(e) => setSelectedRole(e.target.value as Role)}
                    >
                      {ROLES.map((r) => (
                        <option key={r} value={r}>
                          {strings.users.roles[r]}
                        </option>
                      ))}
                    </select>
                    <button
                      type="button"
                      className="wk-btn wk-btn--secondary wk-btn--sm"
                      disabled={busy || selectedRole === dossier.role}
                      onClick={handleSaveRole}
                    >
                      {strings.users.dossier.roleConfirm}
                    </button>
                  </div>
                </div>
              ) : null}

              {!isSelf ? (
                <div className="sx-row" style={{ flexWrap: 'wrap' }}>
                  {dossier.status === 'ACTIVE' ? (
                    <button
                      type="button"
                      className="wk-btn wk-btn--secondary wk-btn--sm"
                      disabled={busy}
                      onClick={() => {
                        setReason('');
                        setActionError(null);
                        setModal({ type: 'SUSPEND' });
                      }}
                    >
                      {strings.users.dossier.suspendButton}
                    </button>
                  ) : null}

                  {isAdministrator && dossier.status !== 'ACTIVE' ? (
                    <button
                      type="button"
                      className="wk-btn wk-btn--secondary wk-btn--sm"
                      disabled={busy}
                      onClick={() => {
                        setReason('');
                        setActionError(null);
                        setModal({ type: 'REINSTATE' });
                      }}
                    >
                      {strings.users.dossier.liftButton}
                    </button>
                  ) : null}

                  {isAdministrator && dossier.status !== 'BANNED' ? (
                    <button
                      type="button"
                      className="wk-btn wk-btn--danger wk-btn--sm"
                      disabled={busy}
                      onClick={() => {
                        setReason('');
                        setBanConfirmed(false);
                        setActionError(null);
                        setModal({ type: 'BAN' });
                      }}
                    >
                      {strings.users.dossier.banButton}
                    </button>
                  ) : null}
                </div>
              ) : null}

              {!isAdministrator ? (
                <p className="wk-caption wk-muted">{strings.users.dossier.moderatorNotice}</p>
              ) : null}
            </>
          )}
        </aside>
      </div>

      {modal && dossier ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="user-action-modal-title">
            <h2 className="wk-h3" id="user-action-modal-title">
              {modal.type === 'SUSPEND'
                ? strings.users.suspendModal.title(dossier.displayName)
                : modal.type === 'BAN'
                  ? strings.users.banModal.title(dossier.displayName)
                  : strings.users.liftModal.title(dossier.displayName)}
            </h2>

            {modal.type === 'SUSPEND' ? (
              <div className="wk-field">
                <span className="wk-label">{strings.users.suspendModal.durationLabel}</span>
                <div className="wk-segmented" role="group" aria-label={strings.users.suspendModal.durationLabel}>
                  {SUSPEND_DAY_PRESETS.map((d) => (
                    <button
                      key={d}
                      type="button"
                      aria-pressed={suspendDays === d}
                      disabled={busy}
                      onClick={() => setSuspendDays(d)}
                    >
                      {strings.reports.detail.dayOption(d)}
                    </button>
                  ))}
                </div>
              </div>
            ) : null}

            {modal.type === 'BAN' ? (
              <Banner tone="danger" title={strings.users.dossier.banButton}>
                <p>{strings.users.banModal.warningText}</p>
              </Banner>
            ) : null}

            <div className="wk-field">
              <label className="wk-label" htmlFor="user-sanction-reason">
                {modal.type === 'SUSPEND'
                  ? strings.users.suspendModal.reasonLabel
                  : modal.type === 'BAN'
                    ? strings.users.banModal.reasonLabel
                    : strings.users.liftModal.reasonLabel}
              </label>
              <textarea
                id="user-sanction-reason"
                className="wk-textarea"
                maxLength={500}
                placeholder={modal.type === 'SUSPEND' ? strings.users.suspendModal.reasonPlaceholder : undefined}
                value={reason}
                onChange={(e) => setReason(e.target.value)}
              />
            </div>

            {modal.type === 'BAN' ? (
              <label className="wk-check">
                <input
                  type="checkbox"
                  checked={banConfirmed}
                  onChange={(e) => setBanConfirmed(e.target.checked)}
                />
                <span>{strings.users.banModal.confirmCheckboxLabel}</span>
              </label>
            ) : null}

            {actionError ? <p className="wk-error">{actionError}</p> : null}

            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setModal(null)}
              >
                {strings.common.cancel}
              </button>
              <button
                type="button"
                className={modal.type === 'BAN' ? 'wk-btn wk-btn--danger' : 'wk-btn wk-btn--primary'}
                disabled={busy || (modal.type === 'BAN' && (!banConfirmed || !reason.trim()))}
                onClick={handleModalSubmit}
              >
                {modal.type === 'SUSPEND'
                  ? strings.users.suspendModal.submit
                  : modal.type === 'BAN'
                    ? strings.users.banModal.submit
                    : strings.users.liftModal.submit}
              </button>
            </div>
          </div>
        </div>
      ) : null}

      {pendingReauth ? (
        <div className="wx-overlay" role="presentation" style={{ zIndex: 35 }}>
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="reauth-modal-title">
            <h2 className="wk-h3" id="reauth-modal-title">
              {strings.users.reauthModal.title}
            </h2>
            <p className="wk-muted">{strings.users.reauthModal.description}</p>
            <div className="wk-field">
              <label className="wk-label" htmlFor="reauth-password">
                {strings.users.reauthModal.passwordLabel}
              </label>
              <input
                id="reauth-password"
                type="password"
                className="wk-input"
                value={reauthPassword}
                onChange={(e) => setReauthPassword(e.target.value)}
              />
            </div>
            {reauthError ? <p className="wk-error">{reauthError}</p> : null}
            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setPendingReauth(null)}
              >
                {strings.common.cancel}
              </button>
              <button
                type="button"
                className="wk-btn wk-btn--primary"
                disabled={busy || !reauthPassword}
                onClick={() => void handleReauthSubmit()}
              >
                {strings.users.reauthModal.submit}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  );
}
