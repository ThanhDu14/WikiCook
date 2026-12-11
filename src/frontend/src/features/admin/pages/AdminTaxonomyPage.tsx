import { useEffect, useState } from 'react';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { getErrorMessage } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type {
  IngredientSubKind,
  TagSubKind,
  TaxonomyItemDto,
  TaxonomyLookupsDto,
  TaxonomyPageDto,
  TaxonomyPathType,
} from '../types';

const PAGE_SIZE = 20;
const TABS: TaxonomyPathType[] = ['categories', 'cuisines', 'tags', 'ingredients'];
const TAG_SUBKINDS: TagSubKind[] = ['TAG', 'EQUIPMENT', 'METHOD'];
const INGREDIENT_SUBKINDS: IngredientSubKind[] = ['PLANT', 'MEAT', 'SEAFOOD', 'EGG', 'DAIRY', 'HONEY', 'OTHER'];

export function AdminTaxonomyPage() {
  const [activeTab, setActiveTab] = useState<TaxonomyPathType>('categories');
  const [query, setQuery] = useState('');
  const [activeFilter, setActiveFilter] = useState<string>('ALL');
  const [page, setPage] = useState(0);

  const [data, setData] = useState<TaxonomyPageDto | null>(null);
  const [lookups, setLookups] = useState<TaxonomyLookupsDto>({ allergens: [], aisleCategories: [] });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [actionWarning, setActionWarning] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  // Create/edit modal
  const [modalOpen, setModalOpen] = useState(false);
  const [editingItem, setEditingItem] = useState<TaxonomyItemDto | null>(null);
  const [formName, setFormName] = useState('');
  const [formPosition, setFormPosition] = useState('0');
  const [formTagKind, setFormTagKind] = useState<TagSubKind>('TAG');
  const [formIngKind, setFormIngKind] = useState<IngredientSubKind>('PLANT');
  const [formAisleId, setFormAisleId] = useState('');
  const [formAllergens, setFormAllergens] = useState<Set<number>>(new Set());
  const [formActive, setFormActive] = useState(true);
  const [modalError, setModalError] = useState<string | null>(null);

  useEffect(() => {
    adminApi
      .getTaxonomyLookups()
      .then(setLookups)
      .catch(() => {});
  }, []);

  useEffect(() => {
    let active = true;
    const activeParam = activeFilter === 'ALL' ? null : activeFilter === 'ACTIVE';
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        setLoading(true);
        setError(null);
        return adminApi.listTaxonomyItems(activeTab, {
          query,
          active: activeParam,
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
  }, [activeTab, query, activeFilter, page]);

  const refreshList = async () => {
    const activeParam = activeFilter === 'ALL' ? null : activeFilter === 'ACTIVE';
    const response = await adminApi.listTaxonomyItems(activeTab, {
      query,
      active: activeParam,
      page,
      size: PAGE_SIZE,
    });
    setData(response);
  };

  const openCreateModal = () => {
    setEditingItem(null);
    setFormName('');
    setFormPosition('0');
    setFormTagKind('TAG');
    setFormIngKind('PLANT');
    setFormAisleId('');
    setFormAllergens(new Set());
    setFormActive(true);
    setModalError(null);
    setModalOpen(true);
  };

  const openEditModal = (item: TaxonomyItemDto) => {
    setEditingItem(item);
    setFormName(item.name);
    setFormPosition(String(item.position ?? 0));
    setFormTagKind((item.subKind as TagSubKind) || 'TAG');
    setFormIngKind((item.subKind as IngredientSubKind) || 'PLANT');
    setFormAisleId(item.aisleCategoryId ? String(item.aisleCategoryId) : '');
    setFormAllergens(new Set(item.allergens.map((a) => a.id)));
    setFormActive(item.active);
    setModalError(null);
    setModalOpen(true);
  };

  const toggleAllergen = (id: number) => {
    setFormAllergens((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const handleSaveModal = async () => {
    const cleanName = formName.trim();
    if (!cleanName) {
      setModalError(strings.taxonomy.modal.nameLabel);
      return;
    }
    setBusy(true);
    setModalError(null);
    const pos = Math.max(0, Number.parseInt(formPosition, 10) || 0);

    try {
      if (activeTab === 'categories') {
        const body = { name: cleanName, position: pos, active: formActive };
        if (editingItem) await adminApi.updateCategory(editingItem.id, body);
        else await adminApi.createCategory(body);
      } else if (activeTab === 'cuisines') {
        const body = { name: cleanName, position: pos, active: formActive };
        if (editingItem) await adminApi.updateCuisine(editingItem.id, body);
        else await adminApi.createCuisine(body);
      } else if (activeTab === 'tags') {
        const body = { name: cleanName, kind: formTagKind, position: pos, active: formActive };
        if (editingItem) await adminApi.updateTag(editingItem.id, body);
        else await adminApi.createTag(body);
      } else {
        const body = {
          name: cleanName,
          kind: formIngKind,
          aisleCategoryId: formAisleId ? Number(formAisleId) : null,
          allergenIds: Array.from(formAllergens),
          active: formActive,
        };
        if (editingItem) await adminApi.updateIngredient(editingItem.id, body);
        else await adminApi.createIngredient(body);
      }
      setModalOpen(false);
      await refreshList();
    } catch (err) {
      setModalError(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  const handleToggleStatus = async (item: TaxonomyItemDto) => {
    setBusy(true);
    setActionWarning(null);
    try {
      await adminApi.changeTaxonomyStatus(activeTab, item.id, { active: !item.active });
      await refreshList();
    } catch (err) {
      setActionWarning(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  const handleDelete = async (item: TaxonomyItemDto) => {
    setBusy(true);
    setActionWarning(null);
    try {
      await adminApi.deleteUnusedTaxonomyItem(activeTab, item.id);
      await refreshList();
    } catch (err) {
      setActionWarning(getErrorMessage(err, strings.common.actionError));
    } finally {
      setBusy(false);
    }
  };

  return (
    <section className="sx-stack">
      <div className="sx-between" style={{ flexWrap: 'wrap', gap: 'var(--space-3)' }}>
        <h1>{strings.taxonomy.title}</h1>
        <button type="button" className="wk-btn wk-btn--primary" onClick={openCreateModal}>
          + {strings.taxonomy.createNew}
        </button>
      </div>

      <div className="wk-tabs" role="tablist" aria-label={strings.taxonomy.title}>
        {TABS.map((tab) => {
          const selected = activeTab === tab;
          return (
            <button
              key={tab}
              type="button"
              role="tab"
              aria-selected={selected}
              className="wk-tab"
              onClick={() => {
                setActiveTab(tab);
                setPage(0);
                setActionWarning(null);
              }}
            >
              {strings.taxonomy.tabs[tab]}
            </button>
          );
        })}
      </div>

      <div className="sx-row" style={{ flexWrap: 'wrap' }}>
        <input
          className="wk-input"
          style={{ maxWidth: 280 }}
          placeholder={strings.taxonomy.searchPlaceholder}
          aria-label={strings.taxonomy.searchPlaceholder}
          value={query}
          onChange={(e) => {
            setQuery(e.target.value);
            setPage(0);
          }}
        />
        <select
          className="wk-select"
          style={{ width: 200 }}
          aria-label={strings.taxonomy.columns.status}
          value={activeFilter}
          onChange={(e) => {
            setActiveFilter(e.target.value);
            setPage(0);
          }}
        >
          <option value="ALL">{strings.taxonomy.allStates}</option>
          <option value="ACTIVE">{strings.taxonomy.activeOnly}</option>
          <option value="INACTIVE">{strings.taxonomy.inactiveOnly}</option>
        </select>
      </div>

      {actionWarning ? <Banner tone="warning" alert title={actionWarning} /> : null}

      {error ? (
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
        </Banner>
      ) : null}

      {loading ? (
        <p role="status" className="wk-muted">
          {strings.common.loading}
        </p>
      ) : data && data.items.length === 0 ? (
        <div className="wk-state">
          <p>{strings.taxonomy.empty}</p>
        </div>
      ) : data ? (
        <>
          {/* eslint-disable-next-line jsx-a11y/no-noninteractive-tabindex -- named scroll region must accept focus for keyboard horizontal scrolling */}
          <div className="admin-taxonomy-table-scroll" role="region" aria-label={strings.taxonomy.title} tabIndex={0}>
            <table className="sx-table">
              <thead>
                <tr>
                  <th>{strings.taxonomy.columns.name}</th>
                  {activeTab === 'ingredients' ? (
                    <>
                      <th>{strings.taxonomy.columns.allergens}</th>
                      <th>{strings.taxonomy.columns.aisle}</th>
                    </>
                  ) : (
                    <th>{strings.taxonomy.columns.slugOrKind}</th>
                  )}
                  <th>{strings.taxonomy.columns.usage}</th>
                  <th>{strings.taxonomy.columns.status}</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {data.items.map((item) => (
                  <tr key={item.id}>
                    <td>
                      <strong>{item.name}</strong>
                    </td>
                    {activeTab === 'ingredients' ? (
                      <>
                        <td>
                          {item.allergens.length === 0 ? (
                            strings.common.notAvailable
                          ) : (
                            <div className="wk-chips">
                              {item.allergens.map((a) => (
                                <span key={a.id} className="wk-chip wk-chip--allergen">
                                  {a.nameVi}
                                </span>
                              ))}
                            </div>
                          )}
                        </td>
                        <td>{item.aisleCategoryName ?? strings.common.notAvailable}</td>
                      </>
                    ) : (
                      <td>
                        {[item.subKind ? strings.taxonomy.tagSubKinds[item.subKind] ?? item.subKind : null, item.slug]
                          .filter(Boolean)
                          .join(' · ') || strings.common.notAvailable}
                      </td>
                    )}
                    <td>{strings.taxonomy.usedInCount(item.publishedRecipeCount)}</td>
                    <td>
                      <span
                        className={`wk-badge wk-badge--status ${
                          item.active ? 'wk-badge--published' : 'wk-badge--archived'
                        }`}
                      >
                        {item.active ? strings.taxonomy.activeBadge : strings.taxonomy.inactiveBadge}
                      </span>
                    </td>
                    <td style={{ textAlign: 'right', whiteSpace: 'nowrap' }}>
                      <div className="sx-row" style={{ justifyContent: 'flex-end' }}>
                        <button
                          type="button"
                          className="wk-btn wk-btn--ghost wk-btn--sm"
                          disabled={busy}
                          onClick={() => openEditModal(item)}
                        >
                          {strings.taxonomy.editButton}
                        </button>
                        <button
                          type="button"
                          className="wk-btn wk-btn--secondary wk-btn--sm"
                          disabled={busy}
                          onClick={() => void handleToggleStatus(item)}
                        >
                          {item.active ? strings.taxonomy.deactivateButton : strings.taxonomy.reactivateButton}
                        </button>
                        <button
                          type="button"
                          className="wk-btn wk-btn--ghost wk-btn--sm"
                          disabled={busy}
                          onClick={() => void handleDelete(item)}
                        >
                          {strings.taxonomy.deleteButton}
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

      <Banner tone="warning" title={strings.taxonomy.inUseBanner} />

      {modalOpen ? (
        <div className="wx-overlay" role="presentation">
          <div className="wk-dialog" role="dialog" aria-modal="true" aria-labelledby="taxonomy-modal-title">
            <h2 className="wk-h3" id="taxonomy-modal-title">
              {editingItem
                ? strings.taxonomy.modal.editTitle(strings.taxonomy.tabs[activeTab])
                : strings.taxonomy.modal.createTitle(strings.taxonomy.tabs[activeTab])}
            </h2>

            <div className="wk-field">
              <label className="wk-label" htmlFor="tax-form-name">
                {strings.taxonomy.modal.nameLabel}
              </label>
              <input
                id="tax-form-name"
                className="wk-input"
                maxLength={activeTab === 'ingredients' ? 100 : 60}
                value={formName}
                onChange={(e) => setFormName(e.target.value)}
              />
            </div>

            {activeTab !== 'ingredients' ? (
              <div className="wk-field">
                <label className="wk-label" htmlFor="tax-form-position">
                  {strings.taxonomy.modal.positionLabel}
                </label>
                <input
                  id="tax-form-position"
                  type="number"
                  min={0}
                  max={32767}
                  className="wk-input"
                  value={formPosition}
                  onChange={(e) => setFormPosition(e.target.value)}
                />
              </div>
            ) : null}

            {activeTab === 'tags' ? (
              <div className="wk-field">
                <label className="wk-label" htmlFor="tax-form-tag-kind">
                  {strings.taxonomy.modal.tagKindLabel}
                </label>
                <select
                  id="tax-form-tag-kind"
                  className="wk-select"
                  value={formTagKind}
                  onChange={(e) => setFormTagKind(e.target.value as TagSubKind)}
                >
                  {TAG_SUBKINDS.map((tk) => (
                    <option key={tk} value={tk}>
                      {strings.taxonomy.tagSubKinds[tk]}
                    </option>
                  ))}
                </select>
              </div>
            ) : null}

            {activeTab === 'ingredients' ? (
              <>
                <div className="wk-field">
                  <label className="wk-label" htmlFor="tax-form-ing-kind">
                    {strings.taxonomy.modal.ingredientKindLabel}
                  </label>
                  <select
                    id="tax-form-ing-kind"
                    className="wk-select"
                    value={formIngKind}
                    onChange={(e) => setFormIngKind(e.target.value as IngredientSubKind)}
                  >
                    {INGREDIENT_SUBKINDS.map((ik) => (
                      <option key={ik} value={ik}>
                        {strings.proposals.ingredientKinds[ik]}
                      </option>
                    ))}
                  </select>
                </div>
                <div className="wk-field">
                  <label className="wk-label" htmlFor="tax-form-aisle">
                    {strings.taxonomy.modal.aisleLabel}
                  </label>
                  <select
                    id="tax-form-aisle"
                    className="wk-select"
                    value={formAisleId}
                    onChange={(e) => setFormAisleId(e.target.value)}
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
                  <legend className="wk-label">{strings.taxonomy.modal.allergensLabel}</legend>
                  <div className="wk-chips" style={{ marginTop: 6 }}>
                    {lookups.allergens.map((al) => (
                      <label key={al.id} className="wk-check" style={{ minHeight: 36 }}>
                        <input
                          type="checkbox"
                          checked={formAllergens.has(al.id)}
                          onChange={() => toggleAllergen(al.id)}
                        />
                        <span>{al.nameVi}</span>
                      </label>
                    ))}
                  </div>
                </fieldset>
              </>
            ) : null}

            <label className="wk-check">
              <input
                type="checkbox"
                checked={formActive}
                onChange={(e) => setFormActive(e.target.checked)}
              />
              <span>{strings.taxonomy.modal.activeLabel}</span>
            </label>

            {modalError ? <p className="wk-error">{modalError}</p> : null}

            <div className="wk-dialog__actions">
              <button
                type="button"
                className="wk-btn wk-btn--secondary"
                disabled={busy}
                onClick={() => setModalOpen(false)}
              >
                {strings.common.cancel}
              </button>
              <button
                type="button"
                className="wk-btn wk-btn--primary"
                disabled={busy}
                onClick={() => void handleSaveModal()}
              >
                {strings.common.save}
              </button>
            </div>
          </div>
        </div>
      ) : null}
    </section>
  );
}
