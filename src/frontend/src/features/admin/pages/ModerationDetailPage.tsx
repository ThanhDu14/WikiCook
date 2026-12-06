import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Banner } from '@/shared/ui/Banner';
import { adminApi } from '../api/adminApi';
import { RejectOrRevisionDialog, type RejectOrRevisionPayload } from '../components/RejectOrRevisionDialog';
import { emitBadgesRefresh, formatShortDate, getErrorMessage, isConflictError } from '../lib/adminFormat';
import { strings } from '../strings.vi';
import type { RecipeModerationDetailDto } from '../types';

export function ModerationDetailPage() {
  const { id } = useParams();
  const recipeId = Number(id);
  const navigate = useNavigate();

  const [detail, setDetail] = useState<RecipeModerationDetailDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [conflictBanner, setConflictBanner] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [dialogMode, setDialogMode] = useState<'REJECT' | 'REVISION' | null>(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!active) return undefined;
        if (!Number.isFinite(recipeId) || recipeId <= 0) {
          throw new Error(strings.common.loadError);
        }
        setLoading(true);
        setError(null);
        return adminApi.getRecipeModerationDetail(recipeId);
      })
      .then((response) => {
        if (active && response !== undefined) setDetail(response);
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
  }, [recipeId]);

  const refreshDetail = async () => {
    try {
      const response = await adminApi.getRecipeModerationDetail(recipeId);
      setDetail(response);
    } catch {
      // Keep conflict banner visible even if item is no longer pending.
    }
  };

  const handleApprove = async () => {
    if (!detail || detail.ownSubmission) return;
    setBusy(true);
    setError(null);
    setConflictBanner(null);
    try {
      await adminApi.approveRecipe(detail.id, {
        expectedVersion: detail.version,
        revisionId: detail.pendingRevisionId,
        expectedRevisionVersion: detail.pendingRevisionVersion,
      });
      emitBadgesRefresh();
      navigate('/admin/moderation');
    } catch (err) {
      if (isConflictError(err)) {
        setConflictBanner(getErrorMessage(err, strings.common.conflictFallback));
        emitBadgesRefresh();
        await refreshDetail();
      } else {
        setError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setBusy(false);
    }
  };

  const handleDialogSubmit = async (payload: RejectOrRevisionPayload) => {
    if (!detail || !dialogMode || detail.ownSubmission) return;
    setBusy(true);
    setError(null);
    setConflictBanner(null);
    try {
      if (dialogMode === 'REJECT') {
        await adminApi.rejectRecipe(detail.id, {
          expectedVersion: detail.version,
          revisionId: detail.pendingRevisionId,
          expectedRevisionVersion: detail.pendingRevisionVersion,
          reasonCategory: payload.reasonCategory,
          notes: payload.notes || undefined,
        });
      } else {
        await adminApi.requestRecipeRevision(detail.id, {
          expectedVersion: detail.version,
          revisionId: detail.pendingRevisionId,
          expectedRevisionVersion: detail.pendingRevisionVersion,
          message: payload.notes,
        });
      }
      setDialogMode(null);
      emitBadgesRefresh();
      navigate('/admin/moderation');
    } catch (err) {
      setDialogMode(null);
      if (isConflictError(err)) {
        setConflictBanner(getErrorMessage(err, strings.common.conflictFallback));
        emitBadgesRefresh();
        await refreshDetail();
      } else {
        setError(getErrorMessage(err, strings.common.actionError));
      }
    } finally {
      setBusy(false);
    }
  };

  if (loading) {
    return (
      <p role="status" className="wk-muted">
        {strings.common.loading}
      </p>
    );
  }

  if (error && !detail) {
    return (
      <section className="sx-stack">
        <Banner tone="danger" alert title={strings.common.loadError}>
          <p>{error}</p>
        </Banner>
        <Link className="wk-btn wk-btn--secondary" to="/admin/moderation" style={{ width: 'fit-content' }}>
          {strings.moderation.detail.backToQueue}
        </Link>
      </section>
    );
  }

  if (!detail) return null;

  const totalMinutes = (detail.prepTimeMinutes ?? 0) + (detail.cookTimeMinutes ?? 0);

  return (
    <section className="sx-stack">
      <div className="sx-between" style={{ flexWrap: 'wrap', gap: 'var(--space-3)' }}>
        <div className="sx-row">
          <Link
            to="/admin/moderation"
            className="wk-icon-btn wk-icon-btn--plain"
            aria-label={strings.moderation.detail.backToQueue}
          >
            <svg className="wk-icon" viewBox="0 0 24 24" aria-hidden="true">
              <path d="m15 18-6-6 6-6" />
            </svg>
          </Link>
          <div>
            <h1>{detail.title}</h1>
            <p className="wk-muted">
              {strings.moderation.detail.submittedMeta(
                detail.authorDisplayName,
                detail.submissionCount,
                formatShortDate(detail.submittedAt),
              )}
            </p>
          </div>
        </div>
        <div className="sx-row" style={{ flexWrap: 'wrap' }}>
          <button
            type="button"
            className="wk-btn wk-btn--secondary"
            disabled={detail.ownSubmission || busy}
            onClick={() => setDialogMode('REJECT')}
          >
            {strings.moderation.detail.reject}
          </button>
          <button
            type="button"
            className="wk-btn wk-btn--secondary"
            disabled={detail.ownSubmission || busy}
            onClick={() => setDialogMode('REVISION')}
          >
            {strings.moderation.detail.requestRevision}
          </button>
          <button
            type="button"
            className="wk-btn wk-btn--primary"
            disabled={detail.ownSubmission || busy}
            onClick={handleApprove}
          >
            {strings.moderation.detail.approveAndPublish}
          </button>
        </div>
      </div>

      {detail.ownSubmission ? (
        <Banner tone="warning" title={strings.moderation.badges.ownSubmission}>
          <p>{strings.moderation.detail.ownSubmissionNotice}</p>
        </Banner>
      ) : null}

      {conflictBanner ? (
        <Banner tone="warning" alert title={strings.common.conflictBannerTitle}>
          <p>{conflictBanner}</p>
          <Link className="wk-link" to="/admin/moderation">
            {strings.moderation.detail.backToQueue}
          </Link>
        </Banner>
      ) : null}

      {error ? (
        <Banner tone="danger" alert title={strings.common.actionError}>
          <p>{error}</p>
        </Banner>
      ) : null}

      <div style={{ display: 'grid', gridTemplateColumns: 'minmax(0, 1.4fr) minmax(0, 1fr)', gap: '24px' }}>
        <section className="sx-stack">
          {detail.coverImageUrl ? (
            <img
              src={detail.coverImageUrl}
              alt={detail.title}
              style={{ width: '100%', maxHeight: 340, objectFit: 'cover', borderRadius: 16 }}
            />
          ) : null}

          <div className="wk-meta">
            <span>
              {[detail.cuisineName, detail.categoryName].filter(Boolean).join(' · ') || strings.common.notAvailable}
            </span>
            {detail.difficulty ? (
              <span>{strings.moderation.detail.difficultyLabels[detail.difficulty] ?? detail.difficulty}</span>
            ) : null}
            {totalMinutes > 0 ? (
              <span>
                {totalMinutes} {strings.moderation.detail.minutesSuffix}
              </span>
            ) : null}
            {detail.servings ? (
              <span>
                {detail.servings} {strings.moderation.detail.servingsSuffix}
              </span>
            ) : null}
          </div>

          {detail.description ? (
            <div>
              <h2 className="wk-h3">{strings.moderation.detail.descriptionHeading}</h2>
              <p>{detail.description}</p>
            </div>
          ) : null}

          <div>
            <h2 className="wk-h3">{strings.moderation.detail.ingredientsHeading}</h2>
            <ul style={{ margin: '8px 0 0', paddingLeft: 18 }}>
              {detail.ingredients.map((ing, idx) => (
                <li key={`${ing.ingredientId}-${idx}`}>
                  {[ing.quantityText, ing.unitName, ing.ingredientName].filter(Boolean).join(' ')}
                  {ing.note ? ` (${ing.note})` : ''}
                  {ing.optional ? ` ${strings.moderation.detail.optionalTag}` : ''}
                  {ing.ingredientStatus === 'PROPOSED' ? (
                    <>
                      {' '}
                      <span className="wk-badge wk-badge--pending">{strings.moderation.detail.proposedIngredientTag}</span>
                    </>
                  ) : null}
                </li>
              ))}
            </ul>
          </div>

          <div>
            <h2 className="wk-h3">{strings.moderation.detail.stepsHeading}</h2>
            <ol className="sx-stack" style={{ margin: '8px 0 0', paddingLeft: 18 }}>
              {detail.steps.map((step) => (
                <li key={step.position} className="sx-card sx-stack" style={{ gap: 6 }}>
                  <strong>
                    {strings.moderation.detail.stepPrefix(step.position)}
                    {step.title ? `: ${step.title}` : ''}
                  </strong>
                  {step.content ? <p>{step.content}</p> : null}
                  {step.imageUrls.length > 0 ? (
                    <div className="sx-row" style={{ flexWrap: 'wrap' }}>
                      {step.imageUrls.map((url, idx) => (
                        <img
                          key={`${step.position}-${idx}`}
                          src={url}
                          alt={`${strings.moderation.detail.stepPrefix(step.position)} - ${idx + 1}`}
                          style={{ width: 96, height: 72, objectFit: 'cover', borderRadius: 8 }}
                        />
                      ))}
                    </div>
                  ) : null}
                </li>
              ))}
            </ol>
          </div>

          {detail.tags.length > 0 ? (
            <div>
              <h2 className="wk-h3">{strings.moderation.detail.tagsHeading}</h2>
              <div className="wk-chips" style={{ marginTop: 8 }}>
                {detail.tags.map((tag) => (
                  <span key={tag} className="wk-chip wk-chip--diet">
                    {tag}
                  </span>
                ))}
              </div>
            </div>
          ) : null}
        </section>

        <section className="sx-stack">
          <h2 className="wk-h3">{strings.moderation.detail.diffHeading}</h2>
          <div className="sx-card sx-stack" style={{ gap: 8, font: 'var(--text-small)' }}>
            {detail.revisionDiffs.length === 0 ? (
              <p className="wk-muted">{strings.moderation.detail.noDiff}</p>
            ) : (
              detail.revisionDiffs.map((diff, idx) => {
                const badgeClass =
                  diff.changeType === 'ADD'
                    ? 'wk-badge--published'
                    : diff.changeType === 'REMOVE'
                      ? 'wk-badge--rejected'
                      : 'wk-badge--revision';
                return (
                  <p key={`${diff.changeType}-${idx}`}>
                    <span className={`wk-badge ${badgeClass}`}>
                      {strings.moderation.detail.diffBadges[diff.changeType]}
                    </span>{' '}
                    {diff.summary}
                  </p>
                );
              })
            )}
          </div>

          {detail.previousModeratorMessage ? (
            <Banner tone="info" title={strings.moderation.detail.previousNoteTitle}>
              <p>{detail.previousModeratorMessage}</p>
            </Banner>
          ) : null}

          <Banner tone="warning" title={strings.moderation.detail.concurrencyHint} />
        </section>
      </div>

      {dialogMode ? (
        <RejectOrRevisionDialog
          mode={dialogMode}
          busy={busy}
          onCancel={() => setDialogMode(null)}
          onSubmit={handleDialogSubmit}
        />
      ) : null}
    </section>
  );
}
