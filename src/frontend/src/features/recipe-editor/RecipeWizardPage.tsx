import { useEffect, useRef, useState } from 'react';
import { Link, Navigate, useNavigate, useParams, useSearchParams } from 'react-router-dom';
import { UnsavedChangesDialog } from '@/features/auth/components/UnsavedChangesDialog';
import { useUnsavedChangesBlocker } from '@/features/auth/hooks/useUnsavedChangesBlocker';
import { useAuth } from '@/features/auth/useAuth';
import { GeneralFields, IngredientFields, Picks, StepFields, VideoFields } from './WizardFields';
import { draftInput as documentCopy, statusClass, statusNames, stepNames, validDraftKey, validateDraft } from './model';
import type { DraftInput, Issue } from './model';
import { RecipeReview } from './RecipeReview';
import { DraftVersion, WizardDialog } from './WizardDialog';
import { useRecipeDraft } from './useRecipeDraft';
import { checkpoint } from './recovery';
import './recipe-editor.css';

function Wizard({ owner, recipeId, draftKey, emailVerified, authenticated }: {
  owner: string; recipeId?: number; draftKey: string; emailVerified: boolean; authenticated: boolean;
}) {
  const navigate = useNavigate();
  const { draft, options, save, edit, selectCover, saving, offline, error, storageError, conflict, resolveConflict, cover, coverUploadFailed, paused, locked, refresh, withdraw,
    recovering, recovery, resolveRecovery, retryRecovery } =
    useRecipeDraft(owner, recipeId, draftKey, authenticated);
  const [validateStep, setValidateStep] = useState<number>();
  const [linkedIssue, setLinkedIssue] = useState<Issue>();
  const [confirmSubmit, setConfirmSubmit] = useState(false);
  const blocker = useUnsavedChangesBlocker(Boolean(draft?.dirty));
  const sectionTitle = useRef<HTMLHeadingElement>(null);
  const step = Math.max(1, Math.min(6, draft?.document.lastWizardStep ?? 1));
  const previousStep = useRef(step);
  const savedId = draft?.id;
  const readyToNavigate = Boolean(draft && !draft.dirty && !saving && savedId != null);
  useEffect(() => {
    if (readyToNavigate && recipeId == null) navigate(`/recipes/${savedId}/edit`, { replace: true });
  }, [navigate, readyToNavigate, recipeId, savedId]);

  useEffect(() => {
    if (step !== previousStep.current) sectionTitle.current?.focus();
    previousStep.current = step;
  }, [step]);

  if (!draft) return <div className="recipe-editor re-shell"><p role="status">{error || 'Đang mở bản nháp…'}</p><Link to="/me/recipes">Công thức của tôi</Link></div>;
  if (locked || !['DRAFT', 'REVISION_REQUESTED'].includes(draft.status)) {
    return <div className="recipe-editor re-shell re-stack">
      <Link to={`/me/recipes?status=${draft.status}`} className="wk-link">‹ Công thức của tôi</Link>
      <h1 className="wk-h2">{locked ? 'Công thức hiện không thể chỉnh sửa' : statusNames[draft.status]}</h1>
      <span className={statusClass(draft.status)}>{statusNames[draft.status]}</span>
      {error && <p className="wk-error" role="alert">{error}</p>}
      {draft.status === 'REJECTED' && <aside className="wk-banner wk-banner--danger" aria-label="Lý do từ chối">
        <strong>Lý do từ chối</strong><p>{draft.lastMessage || 'Chưa tải được ghi chú kiểm duyệt.'}</p>
        <p>Công thức bị từ chối chỉ có thể xem. Sao chép sang nháp mới để chỉnh sửa; ảnh bìa cần tải lại.</p>
        <button type="button" className="wk-btn wk-btn--secondary" onClick={() => {
          const key = crypto.randomUUID();
          checkpoint(owner, { key, id: null, status: 'DRAFT', dirty: true, issues: [],
            document: { ...documentCopy(draft.document), version: 0, lastWizardStep: 1 } });
          navigate(`/recipes/new?draft=${key}`);
        }}>Sao chép sang nháp mới</button>
      </aside>}
      {draft.status === 'PENDING' && <button type="button" className="wk-btn wk-btn--secondary" disabled={saving || offline || !authenticated}
        onClick={() => void withdraw()}>Rút lại để sửa</button>}
      {locked && <button type="button" className="wk-btn wk-btn--secondary" onClick={() => void refresh().catch(() => undefined)}>Tải lại trạng thái</button>}
      <p role="status">{draft.status === 'PENDING' ? 'Công thức đã được gửi duyệt.' : `Công thức đang ở trạng thái ${statusNames[draft.status].toLocaleLowerCase('vi')}.`}</p>
      <div className="wx-panel re-panel"><RecipeReview draft={draft.document} options={options} cover={cover} /></div>
    </div>;
  }

  const document = draft.document;
  const localIssues = validateDraft(document, draft.coverPending || draft.coverImageUrl, options);
  const codeIsWarning = (code: string) => code === 'DUPLICATE_INGREDIENT';
  const allIssues = [...localIssues.filter(local => !draft.issues.some(server => server.field === local.field && codeIsWarning(local.code) === codeIsWarning(server.code))), ...draft.issues];
  const errors = allIssues.filter(issue => !codeIsWarning(issue.code));
  const warnings = allIssues.filter(issue => codeIsWarning(issue.code));
  const submitDisabled = saving || recovering || offline || !authenticated || !emailVerified || Boolean(conflict) || errors.length > 0;
  const errorAt = (name: string) => (validateStep === step || paused)
    ? errors.find(issue => issue.field === name || issue.field.startsWith(name + '[')) ?? (linkedIssue?.field === name ? linkedIssue : undefined)
    : undefined;
  const change = (patch: Partial<DraftInput>) => {
    setLinkedIssue(undefined);
    edit(value => ({ ...value, ...patch }));
  };
  const jump = (next: number, validate = false, issue?: Issue) => {
    if (validate && errors.some(issue => issue.step === step)) {
      setValidateStep(step);
      return;
    }
    setValidateStep(issue ? next : undefined);
    change({ lastWizardStep: next });
    if (issue && !codeIsWarning(issue.code)) setLinkedIssue(issue);
    void save();
  };
  const saveStatus = recovering ? 'Chờ đối chiếu bản nháp · thay đổi được giữ trên máy này'
    : saving ? 'Đang lưu…' : storageError ? 'Không lưu được trên máy này' : offline
    ? 'Ngoại tuyến · thay đổi được giữ trên máy này'
    : draft.dirty ? 'Đã lưu trên máy · chờ đồng bộ'
      : draft.savedAt ? `Đã lưu lúc ${new Date(draft.savedAt).toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })}` : 'Bản nháp mới';

  return (
    <div className="recipe-editor re-shell">
      <Link to="/me/recipes" className="wk-link">‹ Công thức của tôi</Link>
      <header className="wx-head re-header">
        <div><h1>{document.general.title?.trim() || 'Viết công thức'}</h1></div>
        <span className="wk-caption wk-muted re-save-status" role="status">{saveStatus}</span>
      </header>
      {draft.status === 'REVISION_REQUESTED' && <aside className="wk-banner wk-banner--warning" aria-label="Ghi chú của kiểm duyệt viên">
        <strong>Ghi chú của kiểm duyệt viên</strong><p>{draft.lastMessage || 'Chưa tải được ghi chú kiểm duyệt.'}</p>
        <span className={statusClass(draft.status)}>Cần chỉnh sửa</span>
      </aside>}
      <div className="wx-split wx-split--left re-layout">
        <nav className="wx-aside re-progress" aria-label="Các bước soạn công thức">
          <ol>{stepNames.map((name, index) => <li key={name}>
            <button type="button" disabled={index + 1 > step || saving} aria-current={index + 1 === step ? 'step' : undefined}
              onClick={() => { if (index + 1 < step) jump(index + 1); }}><span>{index + 1}</span>{name}</button>
          </li>)}</ol>
        </nav>
        <section className="wx-panel re-panel" aria-labelledby="recipe-step-title">
          <h2 className="wk-h2" id="recipe-step-title" ref={sectionTitle} tabIndex={-1}>{stepNames[step - 1]}</h2>
          {error && <p className="wk-banner wk-banner--danger" role="alert">{error}</p>}
          {recovering && !recovery && error && <button type="button" className="wk-btn wk-btn--secondary"
            disabled={offline || !authenticated} onClick={retryRecovery}>Thử đối chiếu lại</button>}
          {coverUploadFailed && draft.coverPending && <div className="wk-banner wk-banner--info">
            <p>Ảnh bìa vẫn được giữ trên máy này. Bạn có thể tải lại mà không cần chọn lại ảnh.</p>
            <button type="button" className="wk-btn wk-btn--secondary" disabled={saving || offline || !authenticated || Boolean(conflict)}
              onClick={() => void save()}>Thử tải lại ảnh bìa</button>
          </div>}
          {step === 1 && <GeneralFields value={document.general} options={options} change={general => change({ general })}
            cover={cover} onCover={file => void selectCover(file)} errorAt={errorAt} saving={saving} />}
          {step === 2 && <IngredientFields rows={document.ingredients} options={options} change={ingredients => change({ ingredients })} errorAt={errorAt} warnings={warnings} offline={offline} />}
          {step === 3 && <Picks label="Dụng cụ (tùy chọn)" options={options.equipment} selected={document.equipmentIds} issue={errorAt('equipmentIds')}
            change={equipmentIds => change({ equipmentIds })} />}
          {step === 4 && <StepFields rows={document.steps} change={steps => change({ steps })} errorAt={errorAt} />}
          {step === 5 && <VideoFields url={document.video?.url ?? ''} change={url => change({ video: url.trim() ? { url } : null })} issue={errorAt('video.url')} />}
          {step === 6 && <RecipeReview draft={document} options={options} cover={cover} issues={allIssues} jump={issue => jump(issue.step, false, issue)} />}
          {step === 6 && !emailVerified && <div className="wk-banner wk-banner--info">
            <p>Xác minh email trước khi gửi duyệt. Bạn vẫn có thể lưu bản nháp.</p>
            {authenticated && <a className="wk-link" href="#email-verification">Đến mục xác minh email</a>}
          </div>}
          <footer className="re-actions">
            {step > 1 && <button type="button" className="wk-btn wk-btn--secondary" disabled={saving} onClick={() => jump(step - 1)}>Quay lại</button>}
            <button type="button" className="wk-btn wk-btn--secondary" disabled={saving || recovering || Boolean(conflict)} onClick={() => void save()}>Lưu nháp</button>
            {step < 6
              ? <button type="button" className="wk-btn wk-btn--primary" disabled={saving} onClick={() => jump(step + 1, true)}>Tiếp</button>
              : <button type="button" className="wk-btn wk-btn--primary"
                  disabled={submitDisabled} onClick={() => setConfirmSubmit(true)}>{draft.status === 'REVISION_REQUESTED' ? 'Gửi lại để duyệt' : 'Gửi duyệt'}</button>}
          </footer>
        </section>
      </div>
      {recovery && <WizardDialog title="Khôi phục bản nháp">
        <p>Có thay đổi chưa đồng bộ trên máy này. So sánh và chọn bản muốn giữ trước khi tiếp tục lưu.</p>
        <div className="re-grid">
          <DraftVersion label="Máy chủ" title={recovery.general.title} timestamp={recovery.updatedAt} />
          <DraftVersion label="Máy này" title={document.general.title} timestamp={draft.editedAt} />
        </div>
        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" onClick={() => resolveRecovery(false)}>Dùng bản trên máy chủ</button>
          <button type="button" className="wk-btn wk-btn--primary" onClick={() => resolveRecovery(true)}>Khôi phục bản trên máy này</button>
        </div>
      </WizardDialog>}
      {conflict && <WizardDialog title="Xung đột bản nháp">
        <p>Bản nháp đã thay đổi trên thiết bị khác. Chọn phiên bản bạn muốn giữ.</p>
        <div className="re-grid">
          <DraftVersion label="Máy chủ" title={conflict.general.title} timestamp={conflict.updatedAt} />
          <DraftVersion label="Máy này" title={document.general.title} timestamp={draft.editedAt} />
        </div>
        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" onClick={() => resolveConflict(false)}>Dùng bản trên máy chủ</button>
          {['DRAFT', 'REVISION_REQUESTED'].includes(conflict.status) && <button type="button" className="wk-btn wk-btn--primary"
            onClick={() => resolveConflict(true)}>Giữ bản trên máy này</button>}
        </div>
      </WizardDialog>}
      {confirmSubmit && !conflict && <WizardDialog title="Xác nhận gửi duyệt" onCancel={() => setConfirmSubmit(false)}>
        <p>Công thức sẽ ở chế độ chỉ đọc trong thời gian chờ duyệt.</p>
        <div className="wk-dialog__actions">
          <button type="button" className="wk-btn wk-btn--secondary" onClick={() => setConfirmSubmit(false)}>Tiếp tục chỉnh sửa</button>
          <button type="button" className="wk-btn wk-btn--primary" disabled={submitDisabled} onClick={() => {
            setConfirmSubmit(false);
            void save(true);
          }}>Xác nhận gửi duyệt</button>
        </div>
      </WizardDialog>}
      <UnsavedChangesDialog blocker={blocker} />
    </div>
  );
}

export function RecipeWizardPage() {
  const { account, status } = useAuth();
  const { id } = useParams();
  const [params] = useSearchParams();
  const [newKey] = useState(() => crypto.randomUUID());
  const localKey = params.get('draft');
  const recipeId = id === undefined ? undefined : Number(id);
  if (!account) return null;
  if (recipeId !== undefined && (!Number.isSafeInteger(recipeId) || recipeId <= 0)) return <Navigate to="/me/recipes" replace />;
  if (id === undefined && (!localKey || !validDraftKey(localKey))) return <Navigate to={`/recipes/new?draft=${newKey}`} replace />;
  const draftKey = localKey || newKey;
  const owner = `${account.id}:${account.email}`;
  return <Wizard key={JSON.stringify([owner, recipeId ?? draftKey])} owner={owner} recipeId={recipeId} draftKey={draftKey}
    emailVerified={account.emailVerified} authenticated={status === 'authenticated'} />;
}
