import { editorText } from './strings.vi';
import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Icon } from '@/shared/ui/Icon';
import { useAuth } from '@/features/auth/useAuth';
import { recipeEditorApi } from './api';
import { statusClass, statusNames } from './model';
import type { RecipeList, RecipeStatus } from './model';
import { recoverDrafts, removeDraft } from './recovery';
import './recipe-editor.css';

const statuses: RecipeStatus[] = ['DRAFT', 'PENDING', 'PUBLISHED', 'REVISION_REQUESTED', 'REJECTED', 'ARCHIVED'];

export function MyRecipesPage() {
  const { account } = useAuth();
  const [revision, setRevision] = useState(0);
  const [actionError, setActionError] = useState('');
  const [withdrawing, setWithdrawing] = useState<number>();
  const [params, setParams] = useSearchParams();
  const selected = params.get('status');
  const status = statuses.find(value => value === selected) ?? 'DRAFT';
  const page = Math.max(1, Number(params.get('page')) || 1);
  const [response, setResponse] = useState<{ query: string; list?: RecipeList }>();
  const query = `${status}:${page}`;
  useEffect(() => {
    let ignore = false;
    void recipeEditorApi.list(status, page).then(list => {
      if (!ignore) setResponse({ query, list });
    }).catch(() => { if (!ignore) setResponse({ query }); });
    return () => { ignore = true; };
  }, [status, page, query, revision]);
  const current = response?.query === query ? response : undefined;
  const pendingDrafts = account && ['DRAFT', 'REVISION_REQUESTED'].includes(status)
    ? recoverDrafts(`${account.id}:${account.email}`).filter(draft => draft.status === status && (draft.id == null || draft.dirty)) : [];
  const localDrafts = page === 1 ? pendingDrafts.filter(draft => draft.id == null || !current?.list) : [];
  const unsyncedById = new Map(pendingDrafts.filter(draft => draft.id != null).map(draft => [draft.id, draft]));
  const recipes = current?.list?.items ?? [];
  const withdraw = async (id: number) => {
    if (withdrawing != null || !account) return;
    setWithdrawing(id); setActionError('');
    try {
      await recipeEditorApi.withdraw(id);
      await removeDraft(`${account.id}:${account.email}`, '', id);
      setRevision(value => value + 1);
      setParams({ status: 'DRAFT' });
    } catch { setActionError(editorText.withdrawListError); }
    finally { setWithdrawing(undefined); }
  };
  return <div className="recipe-editor re-shell">
    <header className="wx-head re-header">
      <h1>{editorText.myRecipes}</h1>
      <Link className="wk-btn wk-btn--primary" to="/recipes/new"><Icon name="pen" />{editorText.writeRecipe}</Link>
    </header>
    <div className="wk-tabs" role="tablist" aria-label={editorText.status}>
      {statuses.map(value => <button key={value} type="button" className="wk-tab" role="tab" id={`recipe-tab-${value}`} aria-controls="recipe-list-panel" aria-selected={status === value} tabIndex={status === value ? 0 : -1}
        onClick={() => setParams({ status: value })}
        onKeyDown={event => {
          if (!['ArrowLeft', 'ArrowRight', 'Home', 'End'].includes(event.key)) return;
          event.preventDefault();
          const index = statuses.indexOf(value);
          const next = event.key === 'Home' ? 0 : event.key === 'End' ? statuses.length - 1
            : (index + (event.key === 'ArrowRight' ? 1 : -1) + statuses.length) % statuses.length;
          setParams({ status: statuses[next] });
          document.getElementById(`recipe-tab-${statuses[next]}`)?.focus();
        }}>
        {statusNames[value]}{current?.list?.counts[value] != null && ` (${current.list.counts[value]})`}
      </button>)}
    </div>
    <section id="recipe-list-panel" role="tabpanel" aria-labelledby={`recipe-tab-${status}`}>
    {!current ? <>
      <p role="status" className="sr-only">{editorText.loading}</p>
      <div className="re-recipes" aria-hidden="true">{[0, 1, 2].map(i => <div key={i} className="wk-skel re-recipes__skel" />)}</div>
    </> : !current.list && <p role="status">{editorText.listError}</p>}
    {actionError && <p className="wk-error" role="alert">{actionError}</p>}
    {current && !current.list && <button className="wk-btn wk-btn--secondary" type="button" onClick={() => setRevision(value => value + 1)}>{editorText.retry}</button>}
    <ul className="re-recipes">
      {localDrafts.map(draft => <li className="wk-card" key={draft.key}>
        <span className="re-recipes__photo"><Icon name="bowl" size={32} /></span>
        <div className="wk-card__body">
        <strong className="wk-card__title">{draft.document.general.title || editorText.untitled}</strong>
        <span className="wk-muted">{draft.id == null ? editorText.savedLocally : editorText.unsynced}</span>
        <Link to={draft.id == null ? `/recipes/new?draft=${encodeURIComponent(draft.key)}` : `/recipes/${draft.id}/edit`}>{editorText.edit}</Link>
        </div>
      </li>)}
      {recipes.map(recipe => {
        const local = unsyncedById.get(recipe.id);
        const title = local ? local.document.general.title : recipe.title;
        return <li className="wk-card" key={recipe.id}>
          <span className="re-recipes__photo">{recipe.coverImageUrl ? <img src={recipe.coverImageUrl} alt="" loading="lazy" /> : <Icon name="bowl" size={32} />}</span>
          <div className="wk-card__body">
          <strong className="wk-card__title">{title?.trim() || editorText.untitled}</strong>
          <span className={statusClass(recipe.status)}>{statusNames[recipe.status]}</span>
          <time className="wk-muted" dateTime={recipe.updatedAt}>{new Date(recipe.updatedAt).toLocaleDateString('vi-VN')}</time>
          {local && <span className="wk-banner wk-banner--warning">{editorText.unsynced}</span>}
          {recipe.lastMessage && <p>{recipe.lastMessage}</p>}
          {['DRAFT', 'REVISION_REQUESTED'].includes(recipe.status) && <Link to={`/recipes/${recipe.id}/edit`}>{editorText.edit}</Link>}
          {['PENDING', 'REJECTED', 'ARCHIVED'].includes(recipe.status) && <Link to={`/recipes/${recipe.id}/edit`}>{editorText.view}</Link>}
          {recipe.status === 'PUBLISHED' && <Link to={`/recipes/${recipe.id}`}>{editorText.view}</Link>}
          {recipe.status === 'PENDING' && <button className="wk-btn wk-btn--secondary" type="button" disabled={withdrawing != null}
            onClick={() => void withdraw(recipe.id)}>{editorText.withdraw}</button>}
          </div>
        </li>;
      })}
    </ul>
    {current?.list && !recipes.length && !localDrafts.length && <div className="wk-state"><div className="wk-state__art"><Icon name="chef" size={32} /></div><p>{editorText.empty}</p></div>}
    {current?.list && current.list.totalPages > 1 && <nav className="bm-pages" aria-label={editorText.pagination}>
      <button type="button" className="wk-icon-btn" aria-label={editorText.previousPage} disabled={page <= 1}
        onClick={() => setParams({ status, page: String(page - 1) })}><Icon name="chevronLeft" /></button>
      <span>{editorText.page} {page} / {current.list.totalPages}</span>
      <button type="button" className="wk-icon-btn" aria-label={editorText.nextPage} disabled={page >= current.list.totalPages}
        onClick={() => setParams({ status, page: String(page + 1) })}><Icon name="chevronRight" /></button>
    </nav>}
    </section>
  </div>;
}
