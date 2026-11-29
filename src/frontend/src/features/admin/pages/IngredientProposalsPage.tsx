import { useEffect, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { emitBadgesRefresh, getErrorMessage, isConflictError } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type {
  IngredientProposalItemDto,
  IngredientProposalPageDto,
  IngredientSubKind,
  TaxonomyLookupsDto,
} from '../types';

const PAGE_SIZE = 20;
const INGREDIENT_KINDS: IngredientSubKind[] = ['PLANT', 'MEAT', 'SEAFOOD', 'EGG', 'DAIRY', 'HONEY', 'OTHER'];

type ModalState =
  | { type: 'APPROVE'; item: IngredientProposalItemDto }
  | { type: 'MERGE'; item: IngredientProposalItemDto }
  | { type: 'REJECT'; item: IngredientProposalItemDto }
  | null;

export function IngredientProposalsPage() {
  const [page, setPage] = useState(0);
  const [reloadTick, setReloadTick] = useState(0);
  const [data, setData] = useState<IngredientProposalPageDto | null>(null);
  const [lookups, setLookups] = useState<TaxonomyLookupsDto>({ allergens: [], aisleCategories: [] });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [conflictBanner, setConflictBanner] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [modal, setModal] = useState<ModalState>(null);

  // Approve form state
  const [canonicalName, setCanonicalName] = useState('');
  const [kind, setKind] = useState<IngredientSubKind>('PLANT');
  const [aisleCategoryId, setAisleCategoryId] = useState<string>('');
  const [selectedAllergens, setSelectedAllergens] = useState<Set<number>>(new Set());

  // Merge form state
  const [mergeQuery, setMergeQuery] = useState('');
  const [mergeCandidates, setMergeCandidates] = useState<Array<{ id: number; name: string }>>([]);
  const [targetIngredientId, setTargetIngredientId] = useState<number | null>(null);

  // Reject form state
  const [rejectReason, setRejectReason] = useState('');
  const [modalError, setModalError] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        setLoading(true);
        setError(null);
        return Promise.all([
          adminApi.listIngredientProposals(page, PAGE_SIZE),
          adminApi.getTaxonomyLookups(),
        ]);
      })
      .then((res) => {
        if (active && res !== undefined) {
          setData(res[0]);
          setLookups(res[1]);
        }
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
  }, [page, reloadTick]);

  const refreshProposals = async () => {
    const proposals = await adminApi.listIngredientProposals(page, PAGE_SIZE);
    setData(proposals);
  };

  useEffect(() => {
    if (modal?.type !== 'MERGE') return;
    const q = mergeQuery.trim();
    if (q.length < 2) return;
    const timer = window.setTimeout(() => {
      adminApi
        .suggestApprovedIngredients(q)
        .then((suggestions) => {
          setMergeCandidates((prev) => {
            const byId = new Map<number, string>();
            if (modal.item.nearestMatch) {
              byId.set(modal.item.nearestMatch.id, modal.item.nearestMatch.name);
            }
            for (const s of suggestions) {
              byId.set(s.id, s.name);
            }
            for (const existing of prev) {
              if (!byId.has(existing.id) && existing.id === targetIngredientId) {
                byId.set(existing.id, existing.name);
              }
            }
            return Array.from(byId.entries()).map(([id, name]) => ({ id, name }));
          });
        })
        .catch(() => {});
    }, 250);
    return () => window.clearTimeout(timer);
  }, [mergeQuery, modal, targetIngredientId]);

  const openApprove = (item: IngredientProposalItemDto) => {
    setCanonicalName(item.proposedName);
    setKind('PLANT');
    setAisleCategoryId('');
    setSelectedAllergens(new Set());
    setModalError(null);
    setModal({ type: 'APPROVE', item });
  };

  const openMerge = (item: IngredientProposalItemDto) => {
    setMergeQuery('');
    const initial = item.nearestMatch ? [{ id: item.nearestMatch.id, name: item.nearestMatch.name }] : [];
    setMergeCandidates(initial);
    setTargetIngredientId(item.nearestMatch ? item.nearestMatch.id : null);
    setModalError(null);
    setModal({ type: 'MERGE', item });
  };

  const openReject = (item: IngredientProposalItemDto) => {
    setRejectReason('');
    setModalError(null);
    setModal({ type: 'REJECT', item });
  };

  const toggleAllergen = (id: number) => {
    setSelectedAllergens((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleSubmitModal = async () => {
    if (!modal) return;
    setModalError(null);
    setConflictBanner(null);

    if (modal.type === 'REJECT' && rejectReason.trim().length < 5) {
      setModalError(strings.proposals.rejectModal.reasonMinError);
      return;
    }
    if (modal.type === 'MERGE' && !targetIngredientId) {
      setModalError(strings.proposals.mergeModal.targetLabel);
      return;
    }

    setBusy(true);
    try {
      if (modal.type === 'APPROVE') {
        await adminApi.approveIngredientProposal(modal.item.id, {
          canonicalName: canonicalName.trim() || undefined,
          kind,
          aisleCategoryId: aisleCategoryId ? Number(aisleCategoryId) : null,
          allergenIds: Array.from(selectedAllergens),
        });
      } else if (modal.type === 'MERGE' && targetIngredientId) {
        await adminApi.mergeIngredientProposal(modal.item.id, { targetIngredientId });
      } else if (modal.type === 'REJECT') {
        await adminApi.rejectIngredientProposal(modal.item.id, { reason: rejectReason.trim() });
      }
      setModal(null);
      emitBadgesRefresh();
      await refreshProposals();
    } catch (err) {
      if (isConflictError(err)) {
        setModal(null);
        setConflictBanner(getErrorMessage(err, strings.common.conflictFallback));
        emitBadgesRefresh();
        await refreshProposals().catch(() => {});
      } else {
        setModalError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="sx-stack">
      <div>
        <h1>{strings.proposals.title}</h1>
        <p className="wk-muted">{strings.proposals.subtitle}</p>
      </div>

      {conflictBanner ? (
        <Banner tone="warning" alert title={strings.common.conflictBannerTitle}>
          <p>{conflictBanner}</p>
        </Banner>
      ) : null}

      {error ? (
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
          <button type="button" className="wk-link" onClick={() => setReloadTick((t) => t + 1)}>
            {strings.common.retry}
          </button>
        </Banner>
      ) : null}

      {loading ? (
        <p role="status" className="wk-muted">
          {strings.common.loading}
        </p>
      ) : data && data.items.length === 0 ? (
        <div className="wk-state">
          <h2 className="wk-h3">{strings.proposals.emptyTitle}</h2>
          <p>{strings.proposals.empty}</p>
        </div>
      ) : data ? (
        <>
          <div style={{ overflowX: 'auto' }}>
            <table className="sx-table">
              <thead>
                <tr>
                  <th>{strings.proposals.columns.proposedName}</th>
                  <th>{strings.proposals.columns.nearestMatch}</th>
                  <th>{strings.proposals.columns.recipes}</th>
                  <th>{strings.proposals.columns.proposer}</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {data.items.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <strong>{item.proposedName}</strong>
                    </td>
                    <td>
                      {item.nearestMatch
                        ? `${item.nearestMatch.name} (${Math.round(item.nearestMatch.similarity * 100)}%)`
                        : strings.common.notAvailable}
                    </td>
                    <td>
                      {item.recipes.length > 0
                        ? item.recipes.map((r) => r.title).join(', ')
                        : strings.common.notAvailable}
                    </td>
                    <td>{item.proposerDisplayName}</td>
                    <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                      <div className="sx-row" style={{ justifyContent: 'flex-end' }}>
                        <button
                          type="button"
                          className="wk-btn wk-btn--secondary wk-btn--sm"
                          onClick={() => openMerge(item)}
                        >
                          {strings.proposals.actions.merge}
                        </button>
                        <button
                          type="button"
                          className="wk-btn wk-btn--primary wk-btn--sm"
                          onClick={() => openApprove(item)}
                        >
                          {strings.proposals.actions.approve}
                        </button>
                        <button
                          type="button"
                          className="wk-btn wk-btn--ghost wk-btn--sm"
                          onClick={() => openReject(item)}
                        >
                          {strings.proposals.actions.reject}
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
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

      <Banner tone="info" title={strings.proposals.infoBanner} />

      {modal?.type === 'APPROVE' ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="prop-approve-title">
            <h2 className="wk-h3" id="prop-approve-title">
              {strings.proposals.approveModal.title}
            </h2>
            <div className="wk-field">
              <label className="wk-label" htmlFor="prop-canonical-name">
                {strings.proposals.approveModal.canonicalNameLabel}
              </label>
              <input
                id="prop-canonical-name"
                className="wk-input"
                maxLength={100}
                value={canonicalName}
                onChange={(e) => setCanonicalName(e.target.value)}
              />
            </div>
            <div className="wk-field">
              <label className="wk-label" htmlFor="prop-kind">
                {strings.proposals.approveModal.kindLabel}
              </label>
              <select
                id="prop-kind"
                className="wk-select"
                value={kind}
                onChange={(e) => setKind(e.target.value as IngredientSubKind)}
              >
                {INGREDIENT_KINDS.map((k) => (
                  <option key={k} value={k}>
                    {strings.proposals.ingredientKinds[k]}
                  </option>
                ))}
              </select>
            </div>
            <div className="wk-field">
              <label className="wk-label" htmlFor="prop-aisle">
                {strings.proposals.approveModal.aisleLabel}
              </label>
              <select
                id="prop-aisle"
                className="wk-select"
                value={aisleCategoryId}
                onChange={(e) => setAisleCategoryId(e.target.value)}
              >
                <option value="">{strings.proposals.approveModal.noAisle}</option>
                {lookups.aisleCategories.map((a) => (
                  <option key={a.id} value={String(a.id)}>
                    {a.nameVi}
                  </option>
                ))}
              </select>
            </div>
            <fieldset className="wk-field" style={{ border: 0, padding: 0, margin: 0 }}>
              <legend className="wk-label">{strings.proposals.approveModal.allergensLabel}</legend>
              <div className="wk-chips" style={{ marginTop: 6 }}>
                {lookups.allergens.map((al) => (
                  <label key={al.id} className="wk-check" style={{ minHeight: 36 }}>
                    <input
                      type="checkbox"
                      checked={selectedAllergens.has(al.id)}
                      onChange={() => toggleAllergen(al.id)}
                    />
                    <span>{al.nameVi}</span>
                  </label>
                ))}
              </div>
            </fieldset>
            {modalError ? <p className="wk-error">{modalError}</p> : null}
            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setModal(null)}
              >
                {strings.common.cancel}
              </button>
              <button type="button" className="wk-btn wk-btn--primary" disabled={busy} onClick={handleSubmitModal}>
                {strings.proposals.approveModal.submit}
              </button>
            </div>
          </div>
        </div>
      ) : null}

      {modal?.type === 'MERGE' ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="prop-merge-title">
            <h2 className="wk-h3" id="prop-merge-title">
              {strings.proposals.mergeModal.title}
            </h2>
            <p className="wk-small wk-muted">{modal.item.proposedName}</p>
            <div className="wk-field">
              <label className="wk-label" htmlFor="prop-merge-search">
                {strings.proposals.mergeModal.searchLabel}
              </label>
              <input
                id="prop-merge-search"
                className="wk-input"
                placeholder={strings.proposals.mergeModal.searchPlaceholder}
                value={mergeQuery}
                onChange={(e) => setMergeQuery(e.target.value)}
              />
            </div>
            <div className="wk-field">
              <label className="wk-label" htmlFor="prop-merge-target">
                {strings.proposals.mergeModal.targetLabel}
              </label>
              <select
                id="prop-merge-target"
                className="wk-select"
                value={targetIngredientId ? String(targetIngredientId) : ''}
                onChange={(e) => setTargetIngredientId(e.target.value ? Number(e.target.value) : null)}
              >
                <option value="">{strings.proposals.mergeModal.targetLabel}</option>
                {mergeCandidates.map((c) => (
                  <option key={c.id} value={String(c.id)}>
                    {c.name}
                  </option>
                ))}
              </select>
            </div>
            {modalError ? <p className="wk-error">{modalError}</p> : null}
            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setModal(null)}
              >
                {strings.common.cancel}
              </button>
              <button type="button" className="wk-btn wk-btn--primary" disabled={busy} onClick={handleSubmitModal}>
                {strings.proposals.mergeModal.submit}
              </button>
            </div>
          </div>
        </div>
      ) : null}

      {modal?.type === 'REJECT' ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="prop-reject-title">
            <h2 className="wk-h3" id="prop-reject-title">
              {strings.proposals.rejectModal.title}
            </h2>
            <p className="wk-small wk-muted">{modal.item.proposedName}</p>
            <div className={modalError ? 'wk-field is-error' : 'wk-field'}>
              <label className="wk-label" htmlFor="prop-reject-reason">
                {strings.proposals.rejectModal.reasonLabel}
              </label>
              <textarea
                id="prop-reject-reason"
                className="wk-textarea"
                maxLength={500}
                placeholder={strings.proposals.rejectModal.reasonPlaceholder}
                value={rejectReason}
                onChange={(e) => setRejectReason(e.target.value)}
              />
              {modalError ? <p className="wk-error">{modalError}</p> : null}
            </div>
            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setModal(null)}
              >
                {strings.common.cancel}
              </button>
              <button type="button" className="wk-btn wk-btn--danger" disabled={busy} onClick={handleSubmitModal}>
                {strings.proposals.rejectModal.submit}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  );
}
