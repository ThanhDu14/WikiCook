import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '@/features/auth/useAuth';
import { recipeEditorApi } from './api';
import { statusNames } from './model';
import type { RecipeList, RecipeStatus } from './model';
import { recoverDrafts } from './recovery';
import './recipe-editor.css';

const statuses: RecipeStatus[] = ['DRAFT', 'PENDING', 'PUBLISHED', 'REJECTED'];

export function MyRecipesPage() {
  const { account } = useAuth();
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
  }, [status, page, query]);
  const current = response?.query === query ? response : undefined;
  const pendingDrafts = account && status === 'DRAFT'
    ? recoverDrafts(`${account.id}:${account.email}`).filter(draft => draft.status === 'DRAFT' && (draft.id == null || draft.dirty)) : [];
  const localDrafts = page === 1 ? pendingDrafts.filter(draft => draft.id == null || !current?.list) : [];
  const unsyncedById = new Map(pendingDrafts.filter(draft => draft.id != null).map(draft => [draft.id, draft]));
  const recipes = current?.list?.items ?? [];
  return <div className="re-shell">
    <header className="re-header">
      <h1>Công thức của tôi</h1>
      <Link className="wk-btn wk-btn--primary" to="/recipes/new">Viết công thức</Link>
    </header>
    <nav className="re-tabs" aria-label="Trạng thái công thức">
      {statuses.map(value => <button key={value} type="button" aria-pressed={status === value}
        onClick={() => setParams({ status: value })}>
        {statusNames[value]}{current?.list?.counts[value] != null && ` (${current.list.counts[value]})`}
      </button>)}
    </nav>
    {!current ? <p role="status">Đang tải công thức…</p> : !current.list && <p role="status">Không tải được công thức từ máy chủ. Bạn vẫn có thể mở bản nháp lưu trên máy.</p>}
    <ul className="re-recipes">
      {localDrafts.map(draft => <li key={draft.key}>
        <strong>{draft.document.general.title || 'Công thức chưa đặt tên'}</strong>
        <span className="wk-muted">{draft.id == null ? 'Đã lưu trên máy' : 'Có thay đổi chưa đồng bộ'}</span>
        <Link to={draft.id == null ? `/recipes/new?draft=${encodeURIComponent(draft.key)}` : `/recipes/${draft.id}/edit`}>Tiếp tục chỉnh sửa</Link>
      </li>)}
      {recipes.map(recipe => {
        const local = unsyncedById.get(recipe.id);
        const title = local ? local.document.general.title : recipe.title;
        return <li key={recipe.id}>
          {recipe.coverImageUrl && <img src={recipe.coverImageUrl} alt="" />}
          <strong>{title?.trim() || 'Công thức chưa đặt tên'}</strong>
          <span className="wk-muted">{statusNames[recipe.status]} · {new Date(recipe.updatedAt).toLocaleDateString('vi-VN')}</span>
          {local && <span className="re-warning re-notice">Có thay đổi chưa đồng bộ</span>}
          {recipe.lastMessage && <p>{recipe.lastMessage}</p>}
          {recipe.status === 'DRAFT' && <Link to={`/recipes/${recipe.id}/edit`}>Tiếp tục chỉnh sửa</Link>}
          {recipe.status === 'PENDING' && <Link to={`/recipes/${recipe.id}/edit`}>Xem công thức</Link>}
        </li>;
      })}
    </ul>
    {current?.list && !recipes.length && !localDrafts.length && <p className="re-notice">Chưa có công thức ở trạng thái này.</p>}
    {current?.list && current.list.totalPages > 1 && <div className="re-actions" aria-label="Phân trang công thức">
      <button type="button" className="wk-btn wk-btn--secondary" disabled={page <= 1}
        onClick={() => setParams({ status, page: String(page - 1) })}>Trang trước</button>
      <span>Trang {page} / {current.list.totalPages}</span>
      <button type="button" className="wk-btn wk-btn--secondary" disabled={page >= current.list.totalPages}
        onClick={() => setParams({ status, page: String(page + 1) })}>Trang sau</button>
    </div>}
  </div>;
}
